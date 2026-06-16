package com.avengers.command.config;

import com.avengers.command.service.DocumentIngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class VectorStoreInitializer {

    private static final Logger log = LoggerFactory.getLogger(VectorStoreInitializer.class);

    private final JdbcTemplate jdbcTemplate;
    private final DocumentIngestionService ingestionService;

    public VectorStoreInitializer(JdbcTemplate jdbcTemplate, DocumentIngestionService ingestionService) {
        this.jdbcTemplate = jdbcTemplate;
        this.ingestionService = ingestionService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initializeVectorStoreEveryTime() {
        log.info("Refreshing vector store collections...");

        clearVectorStore();

        log.info("Starting document ingestion pipeline...");
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:game/*.*");

            if (resources.length == 0) {
                log.warn("No initialization documents found in 'src/main/resources/game/'");
                return;
            }

            for (Resource resource : resources) {
                String originalFilename = resource.getFilename();
                if (originalFilename == null) continue;

                log.info("Processing initialization file: {}", originalFilename);

                // Compute dynamic tag using strict string formatting
                String dynamicTag = extractTagFromFilename(originalFilename);

                // Pass resource and computed tag into ingestion pipeline
                ingestionService.ingest(resource, dynamicTag);

                log.info("Successfully ingested chunks from {} with tag: [{}]", originalFilename, dynamicTag);
            }

            log.info("Vector store dynamic refresh initialization complete.");

        } catch (IOException e) {
            log.error("Failed to read dynamic documents during startup initialization", e);
            throw new RuntimeException("Vector store initialization failed", e);
        }
    }

    /**
     * Extracts a dynamic tag by isolating the file base name and sanitizing it.
     * Maps "game_rules.txt" -> "game_rules" and "level_1.txt" -> "level_1"
     */
    private String extractTagFromFilename(String filename) {
        int extensionIndex = filename.lastIndexOf('.');
        String baseName = (extensionIndex == -1) ? filename : filename.substring(0, extensionIndex);

        // Sanitize formatting: lowercase and convert hyphens to underscores for unified key structures
        return baseName.toLowerCase()
                .replace(".txt", "")
                .replace("-", "_")
                .trim();
    }

    /**
     * Truncates the vector store table to ensure a clean slate on every reload.
     */
    private void clearVectorStore() {
        try {
            jdbcTemplate.execute("TRUNCATE TABLE vector_store");
            log.info("Cleaned vector_store tables successfully.");
        } catch (Exception e) {
            log.warn("Could not clear vector_store table (it might not exist yet): {}", e.getMessage());
        }
    }
}
