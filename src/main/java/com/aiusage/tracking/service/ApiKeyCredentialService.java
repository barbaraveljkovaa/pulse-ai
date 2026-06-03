package com.aiusage.tracking.service;

import com.aiusage.tracking.domain.entity.ApiKeyEntity;
import com.aiusage.tracking.repository.ApiKeyRepository;
import com.aiusage.tracking.security.ApiClientPrincipal;
import com.aiusage.tracking.util.KeyHashing;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApiKeyCredentialService {

    private final ApiKeyRepository apiKeyRepository;

    public ApiKeyCredentialService(ApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    @Transactional(readOnly = true)
    public Optional<ApiClientPrincipal> resolveActiveKey(String plainKey) {
        String hash = KeyHashing.sha256Hex(plainKey);
        Optional<ApiKeyEntity> entity = apiKeyRepository.findByKeyHashAndActiveIsTrue(hash);
        return entity.map(key -> new ApiClientPrincipal(key.getApplication().getId(), key.getId()));
    }
}
