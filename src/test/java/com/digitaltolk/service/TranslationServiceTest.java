package com.digitaltolk.service;

import com.digitaltolk.dto.TranslationRequest;
import com.digitaltolk.dto.TranslationResponse;
import com.digitaltolk.entity.Locale;
import com.digitaltolk.entity.Tag;
import com.digitaltolk.entity.Translation;
import com.digitaltolk.repository.LocaleRepository;
import com.digitaltolk.repository.TagRepository;
import com.digitaltolk.repository.TranslationRepository;
import com.digitaltolk.service.impl.TranslationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TranslationServiceTest {

    @Mock
    private TranslationRepository translationRepository;

    @Mock
    private LocaleRepository localeRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TranslationServiceImpl translationService;

    private Locale locale;
    private Translation translation;
    private Tag tag;

    @BeforeEach
    void setUp() {
        locale = Locale.builder()
                .code("en")
                .name("English")
                .build();

        tag = Tag.builder()
                .id(1L)
                .name("web")
                .build();

        translation = Translation.builder()
                .id(1L)
                .key("button.save")
                .content("Save")
                .locale(locale)
                .tags(new HashSet<>(Collections.singletonList(tag)))
                .build();
    }

    @Test
    void testCreateTranslation() {
        TranslationRequest request = TranslationRequest.builder()
                .key("button.save")
                .content("Save")
                .localeCode("en")
                .tags(Collections.singletonList("web"))
                .build();

        when(localeRepository.findByCode("en")).thenReturn(Optional.of(locale));
        when(translationRepository.findByKeyAndLocaleCode("button.save", "en"))
                .thenReturn(Optional.empty());
        when(tagRepository.findByNameIn(anyList())).thenReturn(Collections.singletonList(tag));
        when(translationRepository.save(any(Translation.class))).thenReturn(translation);

        TranslationResponse response = translationService.createTranslation(request);

        assertNotNull(response);
        assertEquals("button.save", response.getKey());
        assertEquals("Save", response.getContent());
        verify(translationRepository, times(1)).save(any(Translation.class));
    }

    @Test
    void testUpdateTranslation() {
        TranslationRequest request = TranslationRequest.builder()
                .key("button.save")
                .content("Save Updated")
                .localeCode("en")
                .tags(Collections.singletonList("web"))
                .build();

        when(translationRepository.findById(1L)).thenReturn(Optional.of(translation));
        when(localeRepository.findByCode("en")).thenReturn(Optional.of(locale));
        when(tagRepository.findByNameIn(anyList())).thenReturn(Collections.singletonList(tag));
        when(translationRepository.save(any(Translation.class))).thenReturn(translation);

        TranslationResponse response = translationService.updateTranslation(1L, request);

        assertNotNull(response);
        verify(translationRepository, times(1)).save(any(Translation.class));
    }

    @Test
    void testGetTranslationById() {
        when(translationRepository.findById(1L)).thenReturn(Optional.of(translation));

        TranslationResponse response = translationService.getTranslationById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("button.save", response.getKey());
    }

    @Test
    void testSearchTranslations() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Translation> page = new PageImpl<>(Collections.singletonList(translation));

        when(translationRepository.searchByKeyOrContent("save", pageable)).thenReturn(page);

        Page<TranslationResponse> result = translationService.searchTranslations("save", null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void testDeleteTranslation() {
        when(translationRepository.existsById(1L)).thenReturn(true);
        doNothing().when(translationRepository).deleteById(1L);

        translationService.deleteTranslation(1L);

        verify(translationRepository, times(1)).deleteById(1L);
    }

    @Test
    void testExportTranslationsByLocale() {
        when(translationRepository.findAllByLocaleCodeOrderByUpdatedAtDesc("en"))
                .thenReturn(Collections.singletonList(translation));

        Map<String, String> result = translationService.exportTranslationsByLocale("en");

        assertNotNull(result);
        assertTrue(result.containsKey("button.save"));
        assertEquals("Save", result.get("button.save"));
    }
}

