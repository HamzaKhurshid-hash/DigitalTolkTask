package com.digitaltolk.service;

import com.digitaltolk.entity.Locale;
import com.digitaltolk.repository.LocaleRepository;
import com.digitaltolk.service.impl.LocaleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocaleServiceTest {

    @Mock
    private LocaleRepository localeRepository;

    @InjectMocks
    private LocaleServiceImpl localeService;

    private Locale locale;

    @BeforeEach
    void setUp() {
        locale = Locale.builder()
                .code("en")
                .name("English")
                .build();
    }

    @Test
    void testCreateLocale() {
        when(localeRepository.existsById("en")).thenReturn(false);
        when(localeRepository.save(any(Locale.class))).thenReturn(locale);

        Locale result = localeService.createLocale("en", "English");

        assertNotNull(result);
        assertEquals("en", result.getCode());
        assertEquals("English", result.getName());
        verify(localeRepository, times(1)).save(any(Locale.class));
    }

    @Test
    void testGetAllLocales() {
        List<Locale> locales = Arrays.asList(locale);
        when(localeRepository.findAll()).thenReturn(locales);

        List<Locale> result = localeService.getAllLocales();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("en", result.get(0).getCode());
    }

    @Test
    void testGetLocaleByCode() {
        when(localeRepository.findByCode("en")).thenReturn(Optional.of(locale));

        Locale result = localeService.getLocaleByCode("en");

        assertNotNull(result);
        assertEquals("en", result.getCode());
    }

    @Test
    void testGetLocaleByCodeNotFound() {
        when(localeRepository.findByCode("de")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> localeService.getLocaleByCode("de"));
    }
}

