package com.aiusage.tracking.repository;

import com.aiusage.tracking.domain.entity.BillingInvoiceEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingInvoiceRepository extends JpaRepository<BillingInvoiceEntity, UUID> {

    List<BillingInvoiceEntity> findByApplicationIdOrderByCreatedAtDesc(UUID applicationId);
}
