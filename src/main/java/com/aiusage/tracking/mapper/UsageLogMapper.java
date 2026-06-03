package com.aiusage.tracking.mapper;

import com.aiusage.tracking.domain.entity.UsageLogEntity;
import com.aiusage.tracking.dto.response.UsageLogResponse;
import com.aiusage.tracking.service.TokenCostEstimator;
import org.springframework.stereotype.Component;

@Component
public class UsageLogMapper {

    public UsageLogResponse toResponse(UsageLogEntity entity) {
        return toResponse(entity, 0);
    }

    public UsageLogResponse toResponse(UsageLogEntity entity, int overageCentsPerMillionTokens) {
        double costUsd = TokenCostEstimator.estimateCostUsd(entity.getTotalTokens(), overageCentsPerMillionTokens);
        return new UsageLogResponse(
                entity.getId(),
                entity.getModel(),
                entity.getOperation(),
                entity.getPromptTokens(),
                entity.getCompletionTokens(),
                entity.getTotalTokens(),
                costUsd,
                entity.getExternalRequestId(),
                entity.getMetadataJson(),
                entity.getRecordedAt());
    }
}
