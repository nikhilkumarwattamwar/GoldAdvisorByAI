package com.goldadvisor.service;

import com.goldadvisor.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class GoldRateService {

    private final GeminiService geminiService;
    private final WebSearchService webSearchService;

    public GoldRateService(GeminiService geminiService, WebSearchService webSearchService) {
        this.geminiService = geminiService;
        this.webSearchService = webSearchService;
    }

    /**
     * Get current gold rates from live web search
     */
    public GoldRate getCurrentGoldRate() {
        log.info("Fetching current gold rates from web...");

        try {
            Map<String, Double> rates = webSearchService.getCurrentGoldRatesFromWeb();

            return GoldRate.builder()
                    .rate24K(rates.getOrDefault("24K", 6500.0))
                    .rate22K(rates.getOrDefault("22K", 5950.0))
                    .rate18K(rates.getOrDefault("18K", 4875.0))
                    .currency("INR")
                    .lastUpdated(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .source("Live Market Data via Web Search")
                    .build();
        } catch (Exception e) {
            log.error("Error fetching live gold rates, using fallback: {}", e.getMessage());
            return getFallbackGoldRate();
        }
    }

    /**
     * Feature 1: Calculate gold price based on weight with live market analysis
     */
    public GoldPriceResponse calculateGoldPrice(GoldPriceRequest request) {
        log.info("Calculating gold price for weight: {} grams, purity: {}",
                request.getWeightInGrams(), request.getPurity());

        GoldRate currentRate = getCurrentGoldRate();
        String purity = request.getPurity() != null ? request.getPurity() : "22K";

        double ratePerGram = getRateByPurity(currentRate, purity);
        double totalPrice = ratePerGram * request.getWeightInGrams();

        // Get live market analysis
        String marketAnalysis = webSearchService.getMarketAnalysisFromWeb();

        // Get AI-powered personalized analysis
        String aiAnalysis = geminiService.analyzeGoldPrice(
                ratePerGram,
                request.getWeightInGrams(),
                purity,
                marketAnalysis
        );

        return GoldPriceResponse.builder()
                .currentRatePerGram(ratePerGram)
                .purity(purity)
                .weightInGrams(request.getWeightInGrams())
                .totalPrice(totalPrice)
                .currency("INR")
                .lastUpdated(currentRate.getLastUpdated())
                .aiAnalysis(aiAnalysis)
                .build();
    }

    /**
     * Feature 2: Calculate jewelry cost with LIVE making charges from web
     */
    public List<JewelryRecommendation> calculateJewelryCost(JewelryPurchaseRequest request) {
        log.info("Calculating jewelry cost for type: {}", request.getJewelryType());

        GoldRate currentRate = getCurrentGoldRate();
        String purity = request.getPurity() != null ? request.getPurity() : "22K";
        double ratePerGram = getRateByPurity(currentRate, purity);

        // Estimate weight if not provided
        double weight = request.getEstimatedWeightGrams() != null
                ? request.getEstimatedWeightGrams()
                : estimateJewelryWeight(request.getJewelryType());

        double goldCost = ratePerGram * weight;

        List<JewelryRecommendation> recommendations = new ArrayList<>();

        // Fetch LIVE making charges for different jewelers
        String[] jewelers = {"PNG", "Kalyan Jewellers", "Malabar Gold"};

        for (String jeweler : jewelers) {
            try {
                // Get live making charges from web
                Map<String, Object> liveCharges = webSearchService.getMakingChargesFromWeb(jeweler);

                MakingCharges makingCharges = buildMakingCharges(
                        jeweler,
                        weight,
                        goldCost,
                        request.getDesignComplexity(),
                        liveCharges
                );

                double totalCost = goldCost + makingCharges.getTotalMakingCharges();

                String aiSuggestion = geminiService.recommendJewelry(
                        request.getJewelryType(),
                        goldCost,
                        makingCharges.getTotalMakingCharges(),
                        jeweler,
                        liveCharges.get("notes").toString()
                );

                recommendations.add(JewelryRecommendation.builder()
                        .jewelryType(request.getJewelryType())
                        .goldWeight(weight)
                        .goldCost(goldCost)
                        .makingCharges(makingCharges)
                        .totalCost(totalCost)
                        .recommendation(String.format("Total cost at %s: ₹%,.2f (Live rates)",
                                jeweler, totalCost))
                        .aiSuggestion(aiSuggestion)
                        .build());

            } catch (Exception e) {
                log.error("Error fetching charges for {}: {}", jeweler, e.getMessage());
                // Continue with next jeweler
            }
        }

        return recommendations;
    }

    /**
     * Feature 3: Budget-based jewelry suggestions with current market data
     */
    public BudgetBasedRecommendation suggestJewelryByBudget(BudgetBasedRequest request) {
        log.info("Suggesting jewelry for budget: ₹{}", request.getBudgetAmount());

        GoldRate currentRate = getCurrentGoldRate();
        String purity = request.getPurity() != null ? request.getPurity() : "22K";
        double ratePerGram = getRateByPurity(currentRate, purity);

        // Get average making charges from web
        double avgMakingCharges = getAverageMakingCharges();

        // Calculate affordable gold weight
        double availableForGold = request.getBudgetAmount() / (1 + (avgMakingCharges / ratePerGram));
        double maxGoldWeight = availableForGold / ratePerGram;

        List<JewelryOption> options = generateJewelryOptionsWithLiveData(
                request.getBudgetAmount(),
                ratePerGram,
                avgMakingCharges,
                maxGoldWeight,
                request.getPreferredJewelryType()
        );

        String marketAnalysis = webSearchService.getMarketAnalysisFromWeb();

        String aiAdvice = geminiService.suggestBudgetBasedOptions(
                request.getBudgetAmount(),
                ratePerGram,
                maxGoldWeight,
                purity,
                marketAnalysis
        );

        return BudgetBasedRecommendation.builder()
                .availableBudget(request.getBudgetAmount())
                .currentGoldRate(ratePerGram)
                .maxGoldWeight(maxGoldWeight)
                .recommendedOptions(options)
                .aiAdvice(aiAdvice)
                .build();
    }

    /**
     * Feature 4: Investment advice with LIVE market research
     */
    public InvestmentAdviceResponse provideInvestmentAdvice(InvestmentAdviceRequest request) {
        log.info("Providing investment advice for amount: ₹{}", request.getInvestmentAmount());

        String horizon = request.getInvestmentHorizon() != null
                ? request.getInvestmentHorizon() : "Medium-term";
        String riskTolerance = request.getRiskTolerance() != null
                ? request.getRiskTolerance() : "Medium";

        // Get LIVE investment advice from web search
        String liveAdvice = webSearchService.getInvestmentAdviceFromWeb(
                request.getInvestmentAmount(),
                horizon
        );

        List<InvestmentOption> options = generateInvestmentOptions();

        // Get comprehensive AI analysis combining live data
        String aiAdvice = geminiService.provideInvestmentAdvice(
                request.getInvestmentAmount(),
                horizon,
                riskTolerance,
                liveAdvice
        );

        // Get current market analysis
        String marketAnalysis = webSearchService.getMarketAnalysisFromWeb();

        return InvestmentAdviceResponse.builder()
                .investmentAmount(request.getInvestmentAmount())
                .currentMarketAnalysis(marketAnalysis)
                .investmentOptions(options)
                .recommendation(liveAdvice)
                .riskAnalysis("Based on current market conditions and your risk profile")
                .aiAdvice(aiAdvice)
                .build();
    }

    // ============= HELPER METHODS =============

    private double getRateByPurity(GoldRate rate, String purity) {
        return switch (purity.toUpperCase()) {
            case "24K" -> rate.getRate24K();
            case "22K" -> rate.getRate22K();
            case "18K" -> rate.getRate18K();
            default -> rate.getRate22K();
        };
    }

    private double estimateJewelryWeight(String jewelryType) {
        return switch (jewelryType.toLowerCase()) {
            case "ring" -> 3.0;
            case "earrings" -> 4.0;
            case "bracelet" -> 15.0;
            case "necklace", "chain" -> 20.0;
            case "pendant" -> 5.0;
            case "bangle" -> 25.0;
            case "mangalsutra" -> 30.0;
            default -> 10.0;
        };
    }

    private MakingCharges buildMakingCharges(String jeweler, double weight,
                                             double goldCost, String complexity,
                                             Map<String, Object> liveCharges) {
        double chargesPerGram = ((Number) liveCharges.get("chargesPerGram")).doubleValue();

        // Adjust based on complexity
        if (complexity != null && complexity.equalsIgnoreCase("Complex")) {
            chargesPerGram *= 1.5;
        } else if (complexity != null && complexity.equalsIgnoreCase("Medium")) {
            chargesPerGram *= 1.2;
        }

        double totalCharges = chargesPerGram * weight;

        return MakingCharges.builder()
                .jeweler(jeweler)
                .chargesPerGram(chargesPerGram)
                .totalMakingCharges(totalCharges)
                .chargeType(liveCharges.get("type").toString())
                .build();
    }

    private double getAverageMakingCharges() {
        try {
            // Fetch average from multiple jewelers
            Map<String, Object> charges1 = webSearchService.getMakingChargesFromWeb("PNG");
            Map<String, Object> charges2 = webSearchService.getMakingChargesFromWeb("Kalyan Jewellers");
            Map<String, Object> charges3 = webSearchService.getMakingChargesFromWeb("Malabar Gold");

            double avg = (
                    ((Number) charges1.get("chargesPerGram")).doubleValue() +
                            ((Number) charges2.get("chargesPerGram")).doubleValue() +
                            ((Number) charges3.get("chargesPerGram")).doubleValue()
            ) / 3.0;

            return avg;
        } catch (Exception e) {
            log.warn("Could not fetch average making charges, using default");
            return 400.0;
        }
    }

    private List<JewelryOption> generateJewelryOptionsWithLiveData(
            double budget, double goldRate, double avgMakingCharges,
            double maxWeight, String preferred) {

        List<JewelryOption> options = new ArrayList<>();
        String[] types = preferred != null
                ? new String[]{preferred}
                : new String[]{"Ring", "Earrings", "Pendant", "Bracelet", "Chain"};

        for (String type : types) {
            double weight = Math.min(estimateJewelryWeight(type), maxWeight);
            double goldCost = goldRate * weight;
            double makingCharges = avgMakingCharges * weight;
            double totalCost = goldCost + makingCharges;

            if (totalCost <= budget) {
                options.add(JewelryOption.builder()
                        .jewelryType(type)
                        .goldWeight(weight)
                        .jeweler("Multiple options (PNG, Kalyan, Malabar)")
                        .goldCost(goldCost)
                        .makingCharges(makingCharges)
                        .totalCost(totalCost)
                        .description(String.format("%.2fg %s - Current market rates: ₹%,.2f",
                                weight, type, totalCost))
                        .build());
            }
        }

        return options;
    }

    private List<InvestmentOption> generateInvestmentOptions() {
        return Arrays.asList(
                InvestmentOption.builder()
                        .optionType("Physical Gold (Coins/Bars)")
                        .description("Buy 24K gold coins or bars from banks or certified dealers")
                        .pros(Arrays.asList("Tangible asset", "No expiry", "Cultural value", "Easy to liquidate"))
                        .cons(Arrays.asList("Storage cost", "Making charges 6-10%", "Risk of theft"))
                        .expectedReturns(8.0)
                        .liquidity("Medium")
                        .build(),

                InvestmentOption.builder()
                        .optionType("Gold ETF (Exchange Traded Fund)")
                        .description("Invest in gold through stock exchange - tracks gold price")
                        .pros(Arrays.asList("High liquidity", "No storage", "Lower costs 0.5-1%", "Transparent pricing"))
                        .cons(Arrays.asList("Demat account needed", "Annual charges", "No physical gold"))
                        .expectedReturns(9.0)
                        .liquidity("High")
                        .build(),

                InvestmentOption.builder()
                        .optionType("Sovereign Gold Bonds (SGB)")
                        .description("Government of India bonds - best for long-term investment")
                        .pros(Arrays.asList("2.5% p.a. interest", "Tax-free on maturity", "Safe", "Better returns than physical"))
                        .cons(Arrays.asList("8-year lock-in", "Trading restrictions", "Issued periodically"))
                        .expectedReturns(10.5)
                        .liquidity("Low to Medium")
                        .build(),

                InvestmentOption.builder()
                        .optionType("Digital Gold")
                        .description("Buy gold online via apps (Paytm, PhonePe, Google Pay)")
                        .pros(Arrays.asList("Start from ₹1", "100% digital", "Easy redemption", "No storage"))
                        .cons(Arrays.asList("Accumulation charges 3-6%", "Limited regulatory oversight", "Platform risk"))
                        .expectedReturns(7.5)
                        .liquidity("High")
                        .build(),

                InvestmentOption.builder()
                        .optionType("Gold Mutual Funds")
                        .description("Invest in funds that invest in Gold ETFs")
                        .pros(Arrays.asList("Systematic investment", "Professional management", "Tax efficient after 3 years"))
                        .cons(Arrays.asList("Expense ratio 0.5-1.5%", "Indirect exposure", "Market timing risk"))
                        .expectedReturns(8.5)
                        .liquidity("High")
                        .build()
        );
    }

    private GoldRate getFallbackGoldRate() {
        return GoldRate.builder()
                .rate24K(6500.0)
                .rate22K(5950.0)
                .rate18K(4875.0)
                .currency("INR")
                .lastUpdated(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .source("Fallback Rates (Web search unavailable)")
                .build();
    }
}