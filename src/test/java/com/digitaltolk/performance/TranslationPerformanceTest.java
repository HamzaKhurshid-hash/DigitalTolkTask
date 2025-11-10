package com.digitaltolk.performance;

import com.digitaltolk.dto.TranslationRequest;
import com.digitaltolk.entity.Locale;
import com.digitaltolk.entity.Tag;
import com.digitaltolk.repository.LocaleRepository;
import com.digitaltolk.repository.TagRepository;
import com.digitaltolk.repository.TranslationRepository;
import com.digitaltolk.service.TranslationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TranslationPerformanceTest {

    @Autowired
    private TranslationService translationService;

    @Autowired
    private TranslationRepository translationRepository;

    @Autowired
    private LocaleRepository localeRepository;

    @Autowired
    private TagRepository tagRepository;

    private Locale locale;
    private Tag tag;

    @BeforeEach
    void setUp() {
        translationRepository.deleteAll();
        tagRepository.deleteAll();
        localeRepository.deleteAll();

        locale = Locale.builder()
                .code("en")
                .name("English")
                .build();
        localeRepository.save(locale);

        tag = Tag.builder()
                .name("web")
                .build();
        tagRepository.save(tag);
    }

    @Test
    void testSearchPerformance() {
        // Create 1000 translations
        List<TranslationRequest> requests = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            requests.add(TranslationRequest.builder()
                    .key("key." + i)
                    .content("Content " + i)
                    .localeCode("en")
                    .tags(Collections.singletonList("web"))
                    .build());
        }

        requests.forEach(translationService::createTranslation);

        // Measure search performance
        long startTime = System.currentTimeMillis();
        var result = translationService.searchTranslations("key", null, PageRequest.of(0, 20));
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;
        System.out.println("Search took: " + duration + " ms");
        assertTrue(duration < 200, "Search should complete in less than 200ms, took: " + duration + "ms");
    }

    @Test
    void testExportPerformance() {
        // Create 10000 translations
        for (int i = 0; i < 10000; i++) {
            TranslationRequest request = TranslationRequest.builder()
                    .key("key." + i)
                    .content("Content " + i)
                    .localeCode("en")
                    .build();
            translationService.createTranslation(request);
        }

        // Measure export performance
        long startTime = System.currentTimeMillis();
        Map<String, String> result = translationService.exportTranslationsByLocale("en");
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;
        System.out.println("Export took: " + duration + " ms");
        assertEquals(10000, result.size());
        assertTrue(duration < 500, "Export should complete in less than 500ms, took: " + duration + "ms");
    }

    @Test
    void testConcurrentCreatePerformance() throws Exception {
        int threadCount = 10;
        int requestsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        List<CompletableFuture<Void>> futures = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                for (int j = 0; j < requestsPerThread; j++) {
                    TranslationRequest request = TranslationRequest.builder()
                            .key("key." + threadId + "." + j)
                            .content("Content " + threadId + "." + j)
                            .localeCode("en")
                            .build();
                    translationService.createTranslation(request);
                }
            }, executor);
            futures.add(future);
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;
        System.out.println("Concurrent create of " + (threadCount * requestsPerThread) + 
                " translations took: " + duration + " ms");
        
        executor.shutdown();
        assertEquals(threadCount * requestsPerThread, translationRepository.count());
    }
}

