package com.digitaltolk.service.impl;

import com.digitaltolk.dto.TranslationExport;
import com.digitaltolk.dto.TranslationRequest;
import com.digitaltolk.dto.TranslationResponse;
import com.digitaltolk.entity.Locale;
import com.digitaltolk.entity.Tag;
import com.digitaltolk.entity.Translation;
import com.digitaltolk.repository.LocaleRepository;
import com.digitaltolk.repository.TagRepository;
import com.digitaltolk.repository.TranslationRepository;
import com.digitaltolk.service.TranslationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TranslationServiceImpl implements TranslationService {

    private final TranslationRepository translationRepository;
    private final LocaleRepository localeRepository;
    private final TagRepository tagRepository;

    @Override
    @CacheEvict(value = "translations", allEntries = true)
    public TranslationResponse createTranslation(TranslationRequest request) {
        log.debug("Creating translation with key: {} and locale: {}", request.getKey(), request.getLocaleCode());
        
        Locale locale = localeRepository.findByCode(request.getLocaleCode())
                .orElseThrow(() -> new RuntimeException("Locale not found: " + request.getLocaleCode()));

        Optional<Translation> existing = translationRepository.findByKeyAndLocaleCode(
                request.getKey(), request.getLocaleCode());
        
        if (existing.isPresent()) {
            throw new RuntimeException("Translation already exists for key: " + request.getKey() + 
                    " and locale: " + request.getLocaleCode());
        }

        Translation translation = Translation.builder()
                .key(request.getKey())
                .content(request.getContent())
                .locale(locale)
                .build();

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            Set<Tag> tags = getOrCreateTags(request.getTags());
            translation.setTags(tags);
        }

        Translation saved = translationRepository.save(translation);
        return mapToResponse(saved);
    }

    @Override
    @CacheEvict(value = "translations", allEntries = true)
    public TranslationResponse updateTranslation(Long id, TranslationRequest request) {
        log.debug("Updating translation with id: {}", id);
        
        Translation translation = translationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Translation not found with id: " + id));

        Locale locale = localeRepository.findByCode(request.getLocaleCode())
                .orElseThrow(() -> new RuntimeException("Locale not found: " + request.getLocaleCode()));

        translation.setKey(request.getKey());
        translation.setContent(request.getContent());
        translation.setLocale(locale);

        if (request.getTags() != null) {
            translation.getTags().clear();
            if (!request.getTags().isEmpty()) {
                Set<Tag> tags = getOrCreateTags(request.getTags());
                translation.setTags(tags);
            }
        }

        Translation updated = translationRepository.save(translation);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public TranslationResponse getTranslationById(Long id) {
        Translation translation = translationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Translation not found with id: " + id));
        return mapToResponse(translation);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "translations", key = "#searchTerm + '_' + #tags + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<TranslationResponse> searchTranslations(String searchTerm, List<String> tags, Pageable pageable) {
        log.debug("Searching translations with term: {} and tags: {}", searchTerm, tags);
        
        Page<Translation> translations;
        
        if (tags != null && !tags.isEmpty() && searchTerm != null && !searchTerm.trim().isEmpty()) {
            translations = translationRepository.searchByTagsAndKeyOrContent(tags, searchTerm, pageable);
        } else if (tags != null && !tags.isEmpty()) {
            translations = translationRepository.findByTagNames(tags, pageable);
        } else if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            translations = translationRepository.searchByKeyOrContent(searchTerm, pageable);
        } else {
            translations = translationRepository.findAll(pageable);
        }

        return translations.map(this::mapToResponse);
    }

    @Override
    @CacheEvict(value = "translations", allEntries = true)
    public void deleteTranslation(Long id) {
        log.debug("Deleting translation with id: {}", id);
        if (!translationRepository.existsById(id)) {
            throw new RuntimeException("Translation not found with id: " + id);
        }
        translationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "translations", key = "'export_' + #localeCode")
    public Map<String, String> exportTranslationsByLocale(String localeCode) {
        log.debug("Exporting translations for locale: {}", localeCode);
        
        List<Translation> translations = translationRepository.findAllByLocaleCodeOrderByUpdatedAtDesc(localeCode);
        
        return translations.stream()
                .collect(Collectors.toMap(
                        Translation::getKey,
                        Translation::getContent,
                        (existing, replacement) -> existing
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TranslationExport> exportAllTranslations() {
        log.debug("Exporting all translations");
        
        List<Locale> locales = localeRepository.findAll();
        List<TranslationExport> exports = new ArrayList<>();
        
        for (Locale locale : locales) {
            Map<String, String> translations = exportTranslationsByLocale(locale.getCode());
            if (!translations.isEmpty()) {
                exports.add(TranslationExport.builder()
                        .locale(locale.getCode())
                        .translations(translations)
                        .timestamp(System.currentTimeMillis())
                        .build());
            }
        }
        
        return exports;
    }

    private Set<Tag> getOrCreateTags(List<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        List<Tag> existingTags = tagRepository.findByNameIn(tagNames);
        Set<String> existingTagNames = existingTags.stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());

        tags.addAll(existingTags);

        for (String tagName : tagNames) {
            if (!existingTagNames.contains(tagName)) {
                Tag newTag = Tag.builder().name(tagName).build();
                Tag saved = tagRepository.save(newTag);
                tags.add(saved);
            }
        }

        return tags;
    }

    private TranslationResponse mapToResponse(Translation translation) {
        List<String> tagNames = translation.getTags().stream()
                .map(Tag::getName)
                .sorted()
                .collect(Collectors.toList());

        return TranslationResponse.builder()
                .id(translation.getId())
                .key(translation.getKey())
                .content(translation.getContent())
                .localeCode(translation.getLocale().getCode())
                .tags(tagNames)
                .createdAt(translation.getCreatedAt())
                .updatedAt(translation.getUpdatedAt())
                .build();
    }
}

