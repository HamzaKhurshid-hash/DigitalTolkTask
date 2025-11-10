package com.digitaltolk.controller;

import com.digitaltolk.dto.TranslationRequest;
import com.digitaltolk.dto.TranslationResponse;
import com.digitaltolk.service.TranslationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TranslationController.class)
class TranslationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TranslationService translationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void testCreateTranslation() throws Exception {
        TranslationRequest request = TranslationRequest.builder()
                .key("button.save")
                .content("Save")
                .localeCode("en")
                .build();

        TranslationResponse response = TranslationResponse.builder()
                .id(1L)
                .key("button.save")
                .content("Save")
                .localeCode("en")
                .build();

        when(translationService.createTranslation(any(TranslationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/translations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.key").value("button.save"));
    }

    @Test
    @WithMockUser
    void testGetTranslation() throws Exception {
        TranslationResponse response = TranslationResponse.builder()
                .id(1L)
                .key("button.save")
                .content("Save")
                .localeCode("en")
                .build();

        when(translationService.getTranslationById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/translations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser
    void testSearchTranslations() throws Exception {
        Page<TranslationResponse> page = new PageImpl<>(
                Collections.singletonList(TranslationResponse.builder()
                        .id(1L)
                        .key("button.save")
                        .content("Save")
                        .localeCode("en")
                        .build()),
                PageRequest.of(0, 20),
                1
        );

        when(translationService.searchTranslations(any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/translations?search=save"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].key").value("button.save"));
    }

    @Test
    @WithMockUser
    void testDeleteTranslation() throws Exception {
        mockMvc.perform(delete("/api/translations/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}

