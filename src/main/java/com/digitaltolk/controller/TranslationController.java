package com.digitaltolk.controller;

import com.digitaltolk.dto.TranslationExport;
import com.digitaltolk.dto.TranslationRequest;
import com.digitaltolk.dto.TranslationResponse;
import com.digitaltolk.service.TranslationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/translations")
@RequiredArgsConstructor
public class TranslationController {

    private final TranslationService translationService;

    @PostMapping
    public ResponseEntity<TranslationResponse> createTranslation(@Valid @RequestBody TranslationRequest request) {
        TranslationResponse response = translationService.createTranslation(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TranslationResponse> updateTranslation(
            @PathVariable Long id,
            @Valid @RequestBody TranslationRequest request) {
        TranslationResponse response = translationService.updateTranslation(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TranslationResponse> getTranslation(@PathVariable Long id) {
        TranslationResponse response = translationService.getTranslationById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<TranslationResponse>> searchTranslations(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TranslationResponse> responses = translationService.searchTranslations(search, tags, pageable);
        return ResponseEntity.ok(responses);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTranslation(@PathVariable Long id) {
        translationService.deleteTranslation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export/{localeCode}")
    public ResponseEntity<Map<String, String>> exportTranslationsByLocale(@PathVariable String localeCode) {
        Map<String, String> translations = translationService.exportTranslationsByLocale(localeCode);
        return ResponseEntity.ok(translations);
    }

    @GetMapping("/export")
    public ResponseEntity<List<TranslationExport>> exportAllTranslations() {
        List<TranslationExport> exports = translationService.exportAllTranslations();
        return ResponseEntity.ok(exports);
    }
}

