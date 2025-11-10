package com.digitaltolk.service;

import com.digitaltolk.dto.TranslationExport;
import com.digitaltolk.dto.TranslationRequest;
import com.digitaltolk.dto.TranslationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface TranslationService {
    TranslationResponse createTranslation(TranslationRequest request);
    TranslationResponse updateTranslation(Long id, TranslationRequest request);
    TranslationResponse getTranslationById(Long id);
    Page<TranslationResponse> searchTranslations(String searchTerm, List<String> tags, Pageable pageable);
    void deleteTranslation(Long id);
    Map<String, String> exportTranslationsByLocale(String localeCode);
    List<TranslationExport> exportAllTranslations();
}

