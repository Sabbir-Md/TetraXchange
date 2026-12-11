package com.tetraxchange.ai.controller;

import com.tetraxchange.ai.dto.request.AiRequest;
import com.tetraxchange.ai.dto.request.AiChatRequest;
import com.tetraxchange.ai.dto.response.AiResponse;
import com.tetraxchange.ai.dto.response.AiChatResponse;
import com.tetraxchange.ai.service.IAiService;
import com.tetraxchange.ai.service.AuthenticatedUserService;
import com.tetraxchange.common.Result;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.function.Supplier;

@Slf4j
@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private IAiService aiService;

    @Resource
    private AuthenticatedUserService authenticatedUserService;


    // ==========================================
    // PRODUCT LISTING ASSISTANCE
    // ==========================================

    @PostMapping("/GenerateTitle")
    public Result<AiResponse> generateTitle(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.generateTitle(request));
    }


    @PostMapping("/GenerateDescription")
    public Result<AiResponse> generateDescription(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.generateDescription(request));
    }


    @PostMapping("/GenerateTags")
    public Result<AiResponse> generateTags(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.generateTags(request));
    }


    @PostMapping("/SuggestCategory")
    public Result<AiResponse> suggestCategory(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.suggestCategory(request));
    }


    @PostMapping("/SuggestPrice")
    public Result<AiResponse> suggestPrice(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.suggestPrice(request));
    }


    // ==========================================
    // PRODUCT DISCOVERY
    // ==========================================

    @PostMapping("/SmartSearch")
    public Result<AiResponse> smartSearch(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.smartSearch(request));
    }


    @PostMapping("/CompareProducts")
    public Result<AiResponse> compareProducts(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.compareProducts(request));
    }


    @PostMapping("/Recommend")
    public Result<AiResponse> recommendProducts(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.recommendProducts(request));
    }


    // ==========================================
    // AI CHATBOT
    // ==========================================

    @PostMapping("/Chat")
    public Result<AiChatResponse> chat(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiChatRequest request) {

        Long userId = authenticatedUserService.verifyUserId(
                jwt,
                request.getUserId()
        );

        request.setUserId(userId);

        return execute(() ->
                aiService.chat(request));
    }


    // ==========================================
    // IMAGE ANALYSIS
    // ==========================================

    @PostMapping("/AnalyzeImage")
    public Result<AiResponse> analyzeImage(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.analyzeImage(request));
    }


    // ==========================================
    // COMMUNICATION ASSISTANCE
    // ==========================================

    @PostMapping("/Translate")
    public Result<AiResponse> translate(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.translate(request));
    }


    @PostMapping("/SmartReply")
    public Result<AiResponse> smartReply(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.smartReply(request));
    }


    // ==========================================
    // MARKETPLACE INTELLIGENCE
    // ==========================================

    @PostMapping("/SummarizeReviews")
    public Result<AiResponse> summarizeReviews(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.summarizeReviews(request));
    }


    @PostMapping("/MatchTrade")
    public Result<AiResponse> matchTrade(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.matchTrade(request));
    }


    // ==========================================
    // SAFETY ASSISTANCE
    // ==========================================

    @PostMapping("/DetectScam")
    public Result<AiResponse> detectScam(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.detectScam(request));
    }


    @PostMapping("/ModerateContent")
    public Result<AiResponse> moderateContent(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody AiRequest request) {

        authorizeRequest(jwt, request);

        return execute(() ->
                aiService.moderateContent(request));
    }


    // ==========================================
    // AI HISTORY MANAGEMENT
    // ==========================================

    @GetMapping("/history/Find/{id}")
    public Result<AiResponse> findHistory(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("id") Long id,
            @RequestParam(
                    value = "userId",
                    required = false
            ) Long userId) {

        Long verifiedUserId =
                authenticatedUserService.verifyUserId(
                        jwt,
                        userId
                );

        return execute(() ->
                aiService.findHistory(id, verifiedUserId));
    }


    @GetMapping("/history/FindAll")
    public Result<List<AiResponse>> findAllHistory(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(
                    value = "userId",
                    required = false
            ) Long userId) {

        Long verifiedUserId =
                authenticatedUserService.verifyUserId(
                        jwt,
                        userId
                );

        return execute(() ->
                aiService.findAllHistory(verifiedUserId));
    }


    @DeleteMapping("/history/Delete/{id}")
    public Result<Boolean> deleteHistory(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("id") Long id,
            @RequestParam(
                    value = "userId",
                    required = false
            ) Long userId) {

        Long verifiedUserId =
                authenticatedUserService.verifyUserId(
                        jwt,
                        userId
                );

        return execute(() -> {

            boolean deleted =
                    aiService.deleteHistory(
                            id,
                            verifiedUserId
                    );

            if (!deleted) {

                throw new IllegalArgumentException(
                        "AI record not found"
                );
            }

            return true;
        });
    }


    // ==========================================
    // AUTHENTICATED REQUEST OWNERSHIP
    // ==========================================

    private void authorizeRequest(
            Jwt jwt,
            AiRequest request
    ) {

        Long verifiedUserId =
                authenticatedUserService.verifyUserId(
                        jwt,
                        request.getUserId()
                );

        request.setUserId(verifiedUserId);
    }


    // ==========================================
    // COMMON RESPONSE AND ERROR HANDLING
    // ==========================================

    private <T> Result<T> execute(Supplier<T> action) {

        try {

            return Result.success(action.get());

        } catch (ResponseStatusException exception) {

            throw exception;

        } catch (IllegalArgumentException exception) {

            return Result.fail(exception.getMessage());

        } catch (IllegalStateException exception) {

            log.warn(
                    "AI operation failed: {}",
                    exception.getClass().getSimpleName()
            );

            return Result.fail(
                    "AI operation could not be completed"
            );

        } catch (Exception exception) {

            log.error(
                    "Unexpected AI service error: {}",
                    exception.getClass().getSimpleName()
            );

            return Result.fail(
                    "An internal server error occurred"
            );
        }
    }
}
