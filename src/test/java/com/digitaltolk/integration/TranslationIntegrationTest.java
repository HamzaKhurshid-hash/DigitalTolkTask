package com.digitaltolk.integration;

import com.digitaltolk.dto.TranslationRequest;
import com.digitaltolk.dto.TranslationResponse;
import com.digitaltolk.entity.Locale;
import com.digitaltolk.entity.User;
import com.digitaltolk.repository.LocaleRepository;
import com.digitaltolk.repository.TranslationRepository;
import com.digitaltolk.repository.UserRepository;
import com.digitaltolk.service.AuthService;
import com.digitaltolk.service.TranslationService;
import com.digitaltolk.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TranslationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TranslationService translationService;

    @Autowired
    private TranslationRepository translationRepository;

    @Autowired
    private LocaleRepository localeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private String authToken;

    @BeforeEach
    void setUp() {
        translationRepository.deleteAll();
        localeRepository.deleteAll();
        userRepository.deleteAll();

        // Create user
        User user = User.builder()
                .username("testuser")
                .password(passwordEncoder.encode("password"))
                .enabled(true)
                .build();
        userRepository.save(user);

        // Create locale
        Locale locale = Locale.builder()
                .code("en")
                .name("English")
                .build();
        localeRepository.save(locale);

        // Generate token
        authToken = jwtUtil.generateToken("testuser");
    }

    @Test
    void testCreateAndRetrieveTranslation() throws Exception {
        TranslationRequest request = TranslationRequest.builder()
                .key("button.save")
                .content("Save")
                .localeCode("en")
                .tags(Collections.singletonList("web"))
                .build();

        mockMvc.perform(post("/api/translations")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.key").value("button.save"))
                .andExpect(jsonPath("$.content").value("Save"));

        mockMvc.perform(get("/api/translations/1")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.key").value("button.save"));
    }

    @Test
    void testExportTranslations() throws Exception {
        // Create translation
        TranslationRequest request = TranslationRequest.builder()
                .key("button.save")
                .content("Save")
                .localeCode("en")
                .build();
        translationService.createTranslation(request);

        mockMvc.perform(get("/api/translations/export/en")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['button.save']").value("Save"));
    }
}

