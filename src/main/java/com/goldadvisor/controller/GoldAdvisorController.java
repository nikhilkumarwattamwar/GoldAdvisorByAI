package com.goldadvisor.controller;

import com.goldadvisor.model.*;
import com.goldadvisor.service.GoldRateService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/gold")
@CrossOrigin(origins = "*")
public class GoldAdvisorController {

    private final GoldRateService goldRateService;

    public GoldAdvisorController(GoldRateService goldRateService) {
        this.goldRateService = goldRateService;
    }

    /**
     * Welcome endpoint
     */
    @GetMapping("/")
    public ResponseEntity<String> welcome() {
        return ResponseEntity.ok("Welcome to Gold Advisor AI! 🏆 Your smart gold investment companion.");
    }

    /**
     * Get current gold rates
     */
    @GetMapping("/rates")
    public ResponseEntity<GoldRate> getCurrentRates() {
        log.info("Fetching current gold rates");
        return ResponseEntity.ok(goldRateService.getCurrentGoldRate());
    }

    /**
     * Feature 1: Calculate price based on weight
     * POST /api/gold/calculate-price
     * Body: {"weightInGrams": 10, "purity": "22K"}
     */
    @PostMapping("/calculate-price")
    public ResponseEntity<GoldPriceResponse> calculatePrice(
            @Valid @RequestBody GoldPriceRequest request) {
        log.info("Calculate price request received: {}", request);
        return ResponseEntity.ok(goldRateService.calculateGoldPrice(request));
    }

    /**
     * Feature 2: Get jewelry purchase recommendations
     * POST /api/gold/jewelry-recommendation
     * Body: {"jewelryType": "Necklace", "estimatedWeightGrams": 20, "purity": "22K", "designComplexity": "Medium"}
     */
    @PostMapping("/jewelry-recommendation")
    public ResponseEntity<List<JewelryRecommendation>> getJewelryRecommendation(
            @Valid @RequestBody JewelryPurchaseRequest request) {
        log.info("Jewelry recommendation request: {}", request);
        return ResponseEntity.ok(goldRateService.calculateJewelryCost(request));
    }

    /**
     * Feature 3: Budget-based jewelry suggestions
     * POST /api/gold/budget-suggestion
     * Body: {"budgetAmount": 50000, "currency": "INR", "purity": "22K"}
     */
    @PostMapping("/budget-suggestion")
    public ResponseEntity<BudgetBasedRecommendation> getBudgetBasedSuggestion(
            @Valid @RequestBody BudgetBasedRequest request) {
        log.info("Budget-based suggestion request: {}", request);
        return ResponseEntity.ok(goldRateService.suggestJewelryByBudget(request));
    }

    /**
     * Feature 4: Investment advice
     * POST /api/gold/investment-advice
     * Body: {"investmentAmount": 100000, "investmentHorizon": "Long-term", "riskTolerance": "Medium"}
     */
    @PostMapping("/investment-advice")
    public ResponseEntity<InvestmentAdviceResponse> getInvestmentAdvice(
            @Valid @RequestBody InvestmentAdviceRequest request) {
        log.info("Investment advice request: {}", request);
        return ResponseEntity.ok(goldRateService.provideInvestmentAdvice(request));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Gold Advisor AI is running perfectly! ✨");
    }
}