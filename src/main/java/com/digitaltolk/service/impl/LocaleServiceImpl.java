package com.digitaltolk.service.impl;

import com.digitaltolk.entity.Locale;
import com.digitaltolk.repository.LocaleRepository;
import com.digitaltolk.service.LocaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LocaleServiceImpl implements LocaleService {

    private final LocaleRepository localeRepository;

    @Override
    public Locale createLocale(String code, String name) {
        if (localeRepository.existsById(code)) {
            throw new RuntimeException("Locale already exists: " + code);
        }
        Locale locale = Locale.builder()
                .code(code)
                .name(name)
                .build();
        return localeRepository.save(locale);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Locale> getAllLocales() {
        return localeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Locale getLocaleByCode(String code) {
        return localeRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Locale not found: " + code));
    }
}

