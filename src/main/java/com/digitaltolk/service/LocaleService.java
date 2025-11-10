package com.digitaltolk.service;

import com.digitaltolk.entity.Locale;

import java.util.List;

public interface LocaleService {
    Locale createLocale(String code, String name);
    List<Locale> getAllLocales();
    Locale getLocaleByCode(String code);
}

