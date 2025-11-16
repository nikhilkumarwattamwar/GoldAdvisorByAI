package com.goldadvisor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.goldadvisor.config.GeminiConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class GeminiService {

    private final WebClient webClient;
    private final GeminiConfig geminiConfig;
    private final ObjectMapper objectMapper;

    public GeminiService(WebClient geminiWebClient, GeminiConfig geminiConfig) {
        this.webClient = geminiWebClient;
        this.geminiConfig = geminiConfig;
        this.objectMapper = new ObjectMapper();
    }

    public String getAIResponse(String prompt) {
        try {
            log.debug("Sending prompt to Gemini AI: {}", prompt);

            Map<String, Object> requestBody = buildGeminiRequest(prompt);

            String response = webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("key", geminiConfig.getApiKey())
                            .build())
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return extractTextFromResponse(response);

        } catch (Exception e) {
            log.error("Error calling Gemini API: {}", e.getMessage(), e);
            return "Unable to get AI analysis at the moment. Please try again later.";
        }
    }

    private Map<String, Object> buildGeminiRequest(String prompt) {
        Map<String, Object> request = new HashMap<>();

        Map<String, Object> content = new HashMap<>();
        content.put("role", "user");

        Map<String, String> part = new HashMap<>();
        part.put("text", prompt);

        content.put("parts", List.of(part));
        request.put("contents", List.of(content));

        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.7);
        generationConfig.put("maxOutputTokens", 2048);
        request.put("generationConfig", generationConfig);

        return request;
    }

    private String extractTextFromResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode candidates = root.path("candidates");

            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode content = candidates.get(0).path("content");
                JsonNode parts = content.path("parts");

                if (parts.isArray() && parts.size() > 0) {
                    return parts.get(0).path("text").asText();
                }
            }

            return "No response generated";

        } catch (Exception e) {
            log.error("Error parsing Gemini response: {}", e.getMessage());
            return "Error parsing AI response";
        }
    }

    public String analyzeGoldPrice(double currentRate, double weight, String purity, String marketContext) {
        String prompt = String.format(
                "As a gold market expert, provide personalized analysis:\n\n" +
                        "CURRENT DETAILS:\n" +
                        "- Gold Rate: ₹%,.2f per gram (%s purity)\n" +
                        "- Weight: %.2f grams\n" +
                        "- Total Value: ₹%,.2f\n\n" +
                        "MARKET CONTEXT:\n%s\n\n" +
                        "Provide brief, actionable advice (3-4 sentences):\n" +
                        "1. Is this a good time to buy at this rate?\n" +
                        "2. Price trend observation based on market context\n" +
                        "3. Practical tip for the buyer\n" +
                        "Keep it conversational and helpful.",
                currentRate, purity, weight, currentRate * weight, marketContext
        );

        return getAIResponse(prompt);
    }

    public String recommendJewelry(String jewelryType, double goldCost,
                                   double makingCharges, String jeweler, String notes) {
        String prompt = String.format(
                "As a jewelry consultant, provide practical advice:\n\n" +
                        "PURCHASE DETAILS:\n" +
                        "- Jewelry: %s\n" +
                        "- Gold Cost: ₹%,.2f\n" +
                        "- Making Charges: ₹%,.2f at %s\n" +
                        "- Total: ₹%,.2f\n" +
                        "- Additional Info: %s\n\n" +
                        "Provide brief insights (2-3 sentences):\n" +
                        "1. Are these making charges reasonable compared to market?\n" +
                        "2. Value for money assessment\n" +
                        "3. One practical tip for the buyer\n" +
                        "Be honest and customer-focused.",
                jewelryType, goldCost, makingCharges, jeweler,
                goldCost + makingCharges, notes
        );

        return getAIResponse(prompt);
    }

    public String suggestBudgetBasedOptions(double budget, double goldRate,
                                            double maxWeight, String purity, String marketContext) {
        String prompt = String.format(
                "As a jewelry shopping advisor:\n\n" +
                        "CUSTOMER BUDGET:\n" +
                        "- Available Budget: ₹%,.2f\n" +
                        "- Current Gold Rate: ₹%,.2f per gram (%s)\n" +
                        "- Max Gold Weight Affordable: %.2f grams\n\n" +
                        "MARKET SITUATION:\n%s\n\n" +
                        "Provide practical shopping advice (4-5 sentences):\n" +
                        "1. What jewelry items are realistic within this budget?\n" +
                        "2. Should they buy now or wait based on market conditions?\n" +
                        "3. How to split budget between gold and making charges?\n" +
                        "4. Any money-saving tips?\n" +
                        "Make it actionable and budget-conscious.",
                budget, goldRate, purity, maxWeight, marketContext
        );

        return getAIResponse(prompt);
    }

    public String provideInvestmentAdvice(double amount, String horizon,
                                          String riskTolerance, String liveMarketAdvice) {
        String prompt = String.format(
                "As a gold investment advisor:\n\n" +
                        "INVESTMENT PROFILE:\n" +
                        "- Amount: ₹%,.2f\n" +
                        "- Horizon: %s\n" +
                        "- Risk Tolerance: %s\n\n" +
                        "CURRENT MARKET RESEARCH:\n%s\n\n" +
                        "Provide comprehensive, personalized advice (6-7 sentences covering):\n" +
                        "1. Should they invest in gold NOW based on current market? Why?\n" +
                        "2. Best investment vehicle for their profile (Physical/ETF/SGB/Digital)\n" +
                        "3. Expected returns and risk factors\n" +
                        "4. Diversification strategy (how much in gold vs other assets)\n" +
                        "5. Specific action steps they should take\n\n" +
                        "Be specific, practical, and align with their investment profile. " +
                        "Consider the live market data provided.",
                amount, horizon, riskTolerance, liveMarketAdvice
        );

        return getAIResponse(prompt);
    }
}