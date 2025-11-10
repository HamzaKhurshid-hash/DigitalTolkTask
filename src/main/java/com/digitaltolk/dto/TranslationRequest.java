package com.digitaltolk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranslationRequest {
    
    @NotBlank(message = "Key is required")
    private String key;
    
    @NotBlank(message = "Content is required")
    private String content;
    
    @NotBlank(message = "Locale code is required")
    private String localeCode;
    
    private List<String> tags;
}

