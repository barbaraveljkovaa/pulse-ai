package com.aiusage.tracking.service;

import com.aiusage.tracking.domain.entity.ApplicationEntity;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import org.springframework.stereotype.Component;

@Component
public class BillingPeriodService {

    public void alignToCurrentUtcMonth(ApplicationEntity application, Instant now) {
        YearMonth current = YearMonth.now(ZoneOffset.UTC);
        YearMonth stored = YearMonth.from(application.getPeriodStart().atZone(ZoneOffset.UTC));
        if (!current.equals(stored)) {
            application.setTokensConsumedInPeriod(0);
            application.setPeriodStart(
                    current.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant());
            application.setPeriodEnd(
                    current.plusMonths(1).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant());
            application.setUpdatedAt(now);
        }
    }

    public void initializePeriod(ApplicationEntity application, Instant now) {
        YearMonth current = YearMonth.now(ZoneOffset.UTC);
        application.setPeriodStart(current.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant());
        application.setPeriodEnd(
                current.plusMonths(1).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant());
        application.setUpdatedAt(now);
    }
}
