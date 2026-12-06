
package com.tetraxchange.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tetraxchange.ai.dto.request.AiRequest;
import com.tetraxchange.ai.dto.request.AiChatRequest;
import com.tetraxchange.ai.dto.response.AiResponse;
import com.tetraxchange.ai.dto.response.AiChatResponse;
import com.tetraxchange.common.AiRecord;

import java.util.List;

public interface IAiService extends IService<AiRecord> {

    // Product listing assistance
    AiResponse generateTitle(AiRequest request);

    AiResponse generateDescription(AiRequest request);

    AiResponse generateTags(AiRequest request);

    AiResponse suggestCategory(AiRequest request);

    AiResponse suggestPrice(AiRequest request);

    // Product discovery
    AiResponse smartSearch(AiRequest request);

    AiResponse compareProducts(AiRequest request);

    AiResponse recommendProducts(AiRequest request);

    // AI chatbot
    AiChatResponse chat(AiChatRequest request);

    // Image analysis
    AiResponse analyzeImage(AiRequest request);

    // Communication assistance
    AiResponse translate(AiRequest request);

    AiResponse smartReply(AiRequest request);

    // Marketplace intelligence
    AiResponse summarizeReviews(AiRequest request);

    AiResponse matchTrade(AiRequest request);

    // Safety assistance
    AiResponse detectScam(AiRequest request);

    AiResponse moderateContent(AiRequest request);

    // AI history management
    AiResponse findHistory(Long id, Long userId);

    List<AiResponse> findAllHistory(Long userId);

    boolean deleteHistory(Long id, Long userId);
}
