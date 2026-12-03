package com.tetraxchange.ai.controller;

import com.tetraxchange.ai.dto.request.AiRequest;
import com.tetraxchange.ai.dto.request.AiChatRequest;
import com.tetraxchange.ai.dto.response.AiResponse;
import com.tetraxchange.ai.dto.response.AiChatResponse;
import com.tetraxchange.ai.service.IAiService;
import com.tetraxchange.common.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.function.Supplier;

@Slf4j
@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private IAiService aiService;


    // ==========================================
    // PRODUCT LISTING ASSISTANCE
    // ==========================================

    @PostMapping("/GenerateTitle")
    public Result<AiResponse> generateTitle(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.generateTitle(request));
    }


    @PostMapping("/GenerateDescription")
    public Result<AiResponse> generateDescription(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.generateDescription(request));
    }


    @PostMapping("/GenerateTags")
    public Result<AiResponse> generateTags(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.generateTags(request));
    }


    @PostMapping("/SuggestCategory")
    public Result<AiResponse> suggestCategory(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.suggestCategory(request));
    }


    @PostMapping("/SuggestPrice")
    public Result<AiResponse> suggestPrice(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.suggestPrice(request));
    }


    // ==========================================
    // PRODUCT DISCOVERY
    // ==========================================

    @PostMapping("/SmartSearch")
    public Result<AiResponse> smartSearch(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.smartSearch(request));
    }


    @PostMapping("/CompareProducts")
    public Result<AiResponse> compareProducts(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.compareProducts(request));
    }


    @PostMapping("/Recommend")
    public Result<AiResponse> recommendProducts(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.recommendProducts(request));
    }


    // ==========================================
    // AI CHATBOT
    // ==========================================

    @PostMapping("/Chat")
    public Result<AiChatResponse> chat(
            @RequestBody AiChatRequest request) {

        return execute(() ->
                aiService.chat(request));
    }


    // ==========================================
    // IMAGE ANALYSIS
    // ==========================================

    @PostMapping("/AnalyzeImage")
    public Result<AiResponse> analyzeImage(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.analyzeImage(request));
    }


    // ==========================================
    // COMMUNICATION ASSISTANCE
    // ==========================================

    @PostMapping("/Translate")
    public Result<AiResponse> translate(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.translate(request));
    }


    @PostMapping("/SmartReply")
    public Result<AiResponse> smartReply(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.smartReply(request));
    }


    // ==========================================
    // MARKETPLACE INTELLIGENCE
    // ==========================================

    @PostMapping("/SummarizeReviews")
    public Result<AiResponse> summarizeReviews(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.summarizeReviews(request));
    }


    @PostMapping("/MatchTrade")
    public Result<AiResponse> matchTrade(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.matchTrade(request));
    }


    // ==========================================
    // SAFETY ASSISTANCE
    // ==========================================

    @PostMapping("/DetectScam")
    public Result<AiResponse> detectScam(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.detectScam(request));
    }


    @PostMapping("/ModerateContent")
    public Result<AiResponse> moderateContent(
            @RequestBody AiRequest request) {

        return execute(() ->
                aiService.moderateContent(request));
    }


    // ==========================================
    // AI HISTORY MANAGEMENT
    // ==========================================

    @GetMapping("/history/Find/{id}")
    public Result<AiResponse> findHistory(
            @PathVariable("id") Long id,
            @RequestParam("userId") Long userId) {

        return execute(() ->
                aiService.findHistory(id, userId));
    }


    @GetMapping("/history/FindAll")
    public Result<List<AiResponse>> findAllHistory(
            @RequestParam("userId") Long userId) {

        return execute(() ->
                aiService.findAllHistory(userId));
    }


    @DeleteMapping("/history/Delete/{id}")
    public Result<Boolean> deleteHistory(
            @PathVariable("id") Long id,
            @RequestParam("userId") Long userId) {

        return execute(() -> {

            boolean deleted =
                    aiService.deleteHistory(id, userId);

            if (!deleted) {
                throw new IllegalArgumentException(
                        "AI record not found");
            }

            return true;
        });
    }


    // ==========================================
    // COMMON RESPONSE AND ERROR HANDLING
    // ==========================================

    private <T> Result<T> execute(Supplier<T> action) {

        try {

            return Result.success(action.get());

        } catch (IllegalArgumentException exception) {

            return Result.fail(exception.getMessage());

        } catch (IllegalStateException exception) {

            log.warn("AI operation failed: {}",
                    exception.getClass().getSimpleName());

            return Result.fail(
                    "AI operation could not be completed");

        } catch (Exception exception) {

            log.error("Unexpected AI service error: {}",
                    exception.getClass().getSimpleName());

            return Result.fail(
                    "An internal server error occurred");
        }
    }
}
