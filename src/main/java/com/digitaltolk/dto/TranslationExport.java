package com.digitaltolk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslationExport {
    private String locale;
    private Map<String, String> translations;
    private Long timestamp;
}

