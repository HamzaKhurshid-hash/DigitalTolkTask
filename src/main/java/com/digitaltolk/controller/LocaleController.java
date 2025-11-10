package com.digitaltolk.controller;

import com.digitaltolk.entity.Locale;
import com.digitaltolk.service.LocaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locales")
@RequiredArgsConstructor
@Tag(name = "Locales", description = "Locale management endpoints")
public class LocaleController {

    private final LocaleService localeService;

    @PostMapping
    @Operation(summary = "Create locale", description = "Create a new locale")
    public ResponseEntity<Locale> createLocale(@RequestParam String code, @RequestParam String name) {
        Locale locale = localeService.createLocale(code, name);
        return ResponseEntity.ok(locale);
    }

    @GetMapping
    @Operation(summary = "Get all locales", description = "Get all available locales")
    public ResponseEntity<List<Locale>> getAllLocales() {
        List<Locale> locales = localeService.getAllLocales();
        return ResponseEntity.ok(locales);
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get locale", description = "Get locale by code")
    public ResponseEntity<Locale> getLocaleByCode(@PathVariable String code) {
        Locale locale = localeService.getLocaleByCode(code);
        return ResponseEntity.ok(locale);
    }
}

