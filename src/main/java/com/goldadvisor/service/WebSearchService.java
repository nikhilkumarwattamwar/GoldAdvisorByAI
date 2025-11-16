package com.goldadvisor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.goldadvisor.config.GeminiConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class WebSearchService {

    private final WebClient webClient;
    private final GeminiConfig geminiConfig;
    private final ObjectMapper objectMapper;

    public WebSearchService(WebClient geminiWebClient, GeminiConfig geminiConfig) {
        this.webClient = geminiWebClient;
        this.geminiConfig = geminiConfig;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Search and extract current gold rates in India using Gemini with web search
     * Cached for 30 minutes to avoid excessive API calls
     */
    @Cacheable(value = "goldRates", unless = "#result == null")
    public Map<String, Double> getCurrentGoldRatesFromWeb() {
        log.info("Fetching current gold rates from web...");

        String prompt = """
            Search the web for current gold rates in India today. 
            I need ONLY the numeric values in INR per gram for:
            - 24K gold rate per gram
            - 22K gold rate per gram  
            - 18K gold rate per gram
            
            Return ONLY in this exact format (numbers only, no text):
            24K: [number]
            22K: [number]
            18K: [number]
            
            Example format:
            24K: 6500
            22K: 5950
            18K: 4875
            """;

        try {
            String response = callGeminiWithSearch(prompt);
            return parseGoldRates(response);
        } catch (Exception e) {
            log.error("Error fetching gold rates from web: {}", e.getMessage());
            return getDefaultGoldRates();
        }
    }

    /**
     * Search and extract making charges for specific jewelers
     */
    @Cacheable(value = "makingCharges", key = "#jeweler", unless = "#result == null")
    public Map<String, Object> getMakingChargesFromWeb(String jeweler) {
        log.info("Fetching making charges for: {}", jeweler);

        String prompt = String.format("""
            Search the web for current making charges at %s jewelry stores in India.
            
            I need:
            1. Average making charges per gram (in INR)
            2. Whether they charge per gram or as percentage
            3. Any special offers or rates
            
            Return in this format:
            CHARGES: [number] per gram
            TYPE: [Per gram/Percentage]
            NOTES: [Any special information]
            """, jeweler);

        try {
            String response = callGeminiWithSearch(prompt);
            return parseMakingCharges(response, jeweler);
        } catch (Exception e) {
            log.error("Error fetching making charges: {}", e.getMessage());
            return getDefaultMakingCharges(jeweler);
        }
    }

    /**
     * Get current gold market analysis and trends
     */
    public String getMarketAnalysisFromWeb() {
        log.info("Fetching gold market analysis...");

        String prompt = """
            Search for the latest gold market news and trends in India.
            Provide a brief analysis (3-4 sentences) covering:
            1. Current market trend (rising/falling/stable)
            2. Recent price changes
            3. Expert recommendations for buyers/investors
            4. Any upcoming events affecting prices (festivals, economic factors)
            
            Keep it concise and actionable for someone planning to buy or invest in gold.
            """;

        try {
            return callGeminiWithSearch(prompt);
        } catch (Exception e) {
            log.error("Error fetching market analysis: {}", e.getMessage());
            return "Market data temporarily unavailable. Please try again later.";
        }
    }

    /**
     * Get investment advice based on current market conditions
     */
    public String getInvestmentAdviceFromWeb(double amount, String horizon) {
        log.info("Fetching investment advice for amount: {} with horizon: {}", amount, horizon);

        String prompt = String.format("""
            Search for current gold investment advice in India for someone wanting to invest ₹%,.0f 
            with a %s investment horizon.
            
            Provide advice covering:
            1. Best investment options right now (Physical gold, ETF, SGB, Digital gold)
            2. Current market timing - good time to invest or wait?
            3. Expected returns and risks
            4. Tax implications
            5. Diversification recommendations
            
            Make it practical and specific to the current market situation.
            Keep it detailed but easy to understand (5-6 sentences).
            """, amount, horizon);

        try {
            return callGeminiWithSearch(prompt);
        } catch (Exception e) {
            log.error("Error fetching investment advice: {}", e.getMessage());
            return "Investment advice temporarily unavailable. Please consult with a financial advisor.";
        }
    }

    /**
     * Call Gemini API with web search capability enabled
     */
    private String callGeminiWithSearch(String prompt) {
        try {
            Map<String, Object> requestBody = buildGeminiSearchRequest(prompt);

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
            log.error("Error calling Gemini with search: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch data from web", e);
        }
    }

    private Map<String, Object> buildGeminiSearchRequest(String prompt) {
        Map<String, Object> request = new HashMap<>();

        Map<String, Object> content = new HashMap<>();
        content.put("role", "user");

        Map<String, String> part = new HashMap<>();
        part.put("text", prompt);

        content.put("parts", List.of(part));
        request.put("contents", List.of(content));

        // Enable web search (grounding)
        Map<String, Object> tools = new HashMap<>();
        Map<String, Object> googleSearch = new HashMap<>();
        googleSearch.put("googleSearch", new HashMap<>());
        request.put("tools", List.of(googleSearch));

        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.4); // Lower temperature for factual data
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
            log.error("Error parsing response: {}", e.getMessage());
            return "Error parsing response";
        }
    }

    /**
     * Parse gold rates from AI response
     */
    private Map<String, Double> parseGoldRates(String response) {
        Map<String, Double> rates = new HashMap<>();

        try {
            // Extract rates using regex
            Pattern pattern24K = Pattern.compile("24K[:\\s]+(\\d+(?:\\.\\d+)?)");
            Pattern pattern22K = Pattern.compile("22K[:\\s]+(\\d+(?:\\.\\d+)?)");
            Pattern pattern18K = Pattern.compile("18K[:\\s]+(\\d+(?:\\.\\d+)?)");

            Matcher matcher24K = pattern24K.matcher(response);
            Matcher matcher22K = pattern22K.matcher(response);
            Matcher matcher18K = pattern18K.matcher(response);

            if (matcher24K.find()) {
                rates.put("24K", Double.parseDouble(matcher24K.group(1)));
            }
            if (matcher22K.find()) {
                rates.put("22K", Double.parseDouble(matcher22K.group(1)));
            }
            if (matcher18K.find()) {
                rates.put("18K", Double.parseDouble(matcher18K.group(1)));
            }

            // If parsing failed, return defaults
            if (rates.isEmpty()) {
                log.warn("Could not parse gold rates from response, using defaults");
                return getDefaultGoldRates();
            }

            log.info("Successfully parsed gold rates: {}", rates);
            return rates;

        } catch (Exception e) {
            log.error("Error parsing gold rates: {}", e.getMessage());
            return getDefaultGoldRates();
        }
    }

    /**
     * Parse making charges from AI response
     */
    private Map<String, Object> parseMakingCharges(String response, String jeweler) {
        Map<String, Object> charges = new HashMap<>();

        try {
            // Extract charges using regex
            Pattern chargesPattern = Pattern.compile("CHARGES[:\\s]+(\\d+(?:\\.\\d+)?)");
            Pattern typePattern = Pattern.compile("TYPE[:\\s]+([^\\n]+)");
            Pattern notesPattern = Pattern.compile("NOTES[:\\s]+([^\\n]+)");

            Matcher chargesMatcher = chargesPattern.matcher(response);
            Matcher typeMatcher = typePattern.matcher(response);
            Matcher notesMatcher = notesPattern.matcher(response);

            if (chargesMatcher.find()) {
                charges.put("chargesPerGram", Double.parseDouble(chargesMatcher.group(1)));
            } else {
                charges.put("chargesPerGram", getDefaultMakingCharges(jeweler).get("chargesPerGram"));
            }

            if (typeMatcher.find()) {
                charges.put("type", typeMatcher.group(1).trim());
            } else {
                charges.put("type", "Per gram");
            }

            if (notesMatcher.find()) {
                charges.put("notes", notesMatcher.group(1).trim());
            } else {
                charges.put("notes", "Standard making charges apply");
            }

            charges.put("jeweler", jeweler);
            log.info("Successfully parsed making charges for {}: {}", jeweler, charges);
            return charges;

        } catch (Exception e) {
            log.error("Error parsing making charges: {}", e.getMessage());
            return getDefaultMakingCharges(jeweler);
        }
    }

    /**
     * Fallback default gold rates
     */
    private Map<String, Double> getDefaultGoldRates() {
        Map<String, Double> rates = new HashMap<>();
        rates.put("24K", 6500.0);
        rates.put("22K", 5950.0);
        rates.put("18K", 4875.0);
        log.info("Using default gold rates");
        return rates;
    }

    /**
     * Fallback default making charges
     */
    private Map<String, Object> getDefaultMakingCharges(String jeweler) {
        Map<String, Object> charges = new HashMap<>();

        double defaultCharge = switch (jeweler.toLowerCase()) {
            case "png", "pc jeweller" -> 450.0;
            case "kalyan", "kalyan jewellers" -> 380.0;
            case "malabar", "malabar gold" -> 350.0;
            default -> 400.0;
        };

        charges.put("chargesPerGram", defaultCharge);
        charges.put("type", "Per gram");
        charges.put("notes", "Approximate charges - may vary by design");
        charges.put("jeweler", jeweler);

        log.info("Using default making charges for {}", jeweler);
        return charges;
    }
}