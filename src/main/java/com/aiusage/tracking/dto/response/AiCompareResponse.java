package com.aiusage.tracking.dto.response;

import java.util.List;

public record AiCompareResponse(
        String prompt,
        String planCode,
        int overageCentsPerMillionTokens,
        List<ModelCompareResult> results,
        String cheapestModel) {}
