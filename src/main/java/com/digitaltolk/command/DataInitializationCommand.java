package com.digitaltolk.command;

import com.digitaltolk.entity.Locale;
import com.digitaltolk.entity.Tag;
import com.digitaltolk.entity.Translation;
import com.digitaltolk.entity.User;
import com.digitaltolk.repository.LocaleRepository;
import com.digitaltolk.repository.TagRepository;
import com.digitaltolk.repository.TranslationRepository;
import com.digitaltolk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializationCommand implements CommandLineRunner {

    private final LocaleRepository localeRepository;
    private final TagRepository tagRepository;
    private final TranslationRepository translationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (args.length > 0 && "populate".equals(args[0])) {
            populateDatabase();
        } else {
            initializeBasicData();
        }
    }

    private void initializeBasicData() {
        log.info("Initializing basic data...");

        // Create default user
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            log.info("Created default user: admin/admin123");
        }

        // Create default locales
        createLocaleIfNotExists("en", "English");
        createLocaleIfNotExists("fr", "French");
        createLocaleIfNotExists("es", "Spanish");

        // Create default tags
        createTagIfNotExists("web");
        createTagIfNotExists("mobile");
        createTagIfNotExists("desktop");

        log.info("Basic data initialization completed");
    }

    private void populateDatabase() {
        log.info("Starting database population with 100k+ records...");
        long startTime = System.currentTimeMillis();

        // Ensure locales and tags exist
        initializeBasicData();

        List<Locale> locales = localeRepository.findAll();
        List<Tag> tags = tagRepository.findAll();

        if (locales.isEmpty() || tags.isEmpty()) {
            log.error("Locales or tags not found. Please initialize basic data first.");
            return;
        }

        int totalRecords = 100000;
        int batchSize = 1000;
        Random random = new Random();

        List<String> sampleKeys = generateSampleKeys(1000);
        List<String> sampleContents = generateSampleContents(1000);

        for (int i = 0; i < totalRecords; i += batchSize) {
            List<Translation> batch = new ArrayList<>();
            int currentBatchSize = Math.min(batchSize, totalRecords - i);

            for (int j = 0; j < currentBatchSize; j++) {
                Locale locale = locales.get(random.nextInt(locales.size()));
                String key = sampleKeys.get(random.nextInt(sampleKeys.size())) + "_" + (i + j);
                String content = sampleContents.get(random.nextInt(sampleContents.size()));

                Translation translation = Translation.builder()
                        .key(key)
                        .content(content)
                        .locale(locale)
                        .build();

                // Add random tags
                Set<Tag> translationTags = new HashSet<>();
                int tagCount = random.nextInt(3) + 1; // 1-3 tags
                Collections.shuffle(tags);
                for (int k = 0; k < Math.min(tagCount, tags.size()); k++) {
                    translationTags.add(tags.get(k));
                }
                translation.setTags(translationTags);

                batch.add(translation);
            }

            translationRepository.saveAll(batch);
            log.info("Saved batch: {} - {} / {}", i + 1, i + currentBatchSize, totalRecords);
        }

        long endTime = System.currentTimeMillis();
        log.info("Database population completed in {} ms. Total records: {}", 
                (endTime - startTime), translationRepository.count());
    }

    private void createLocaleIfNotExists(String code, String name) {
        if (!localeRepository.existsById(code)) {
            Locale locale = Locale.builder()
                    .code(code)
                    .name(name)
                    .build();
            localeRepository.save(locale);
        }
    }

    private void createTagIfNotExists(String name) {
        if (tagRepository.findByName(name).isEmpty()) {
            Tag tag = Tag.builder()
                    .name(name)
                    .build();
            tagRepository.save(tag);
        }
    }

    private List<String> generateSampleKeys(int count) {
        List<String> keys = new ArrayList<>();
        String[] prefixes = {"button", "label", "message", "title", "error", "success", "warning", "info", 
                            "menu", "header", "footer", "sidebar", "form", "field", "validation"};
        String[] suffixes = {"save", "cancel", "delete", "edit", "create", "update", "submit", "reset",
                            "search", "filter", "sort", "export", "import", "download", "upload"};

        for (int i = 0; i < count; i++) {
            String prefix = prefixes[i % prefixes.length];
            String suffix = suffixes[i % suffixes.length];
            keys.add(prefix + "." + suffix);
        }
        return keys;
    }

    private List<String> generateSampleContents(int count) {
        List<String> contents = new ArrayList<>();
        String[] templates = {
            "Sample translation text %d",
            "This is a sample content %d",
            "Translation content for testing %d",
            "Lorem ipsum dolor sit amet %d",
            "Sample text for translation %d"
        };

        for (int i = 0; i < count; i++) {
            contents.add(String.format(templates[i % templates.length], i));
        }
        return contents;
    }
}

