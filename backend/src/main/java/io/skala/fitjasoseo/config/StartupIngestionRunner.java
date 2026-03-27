package io.skala.fitjasoseo.config;

import io.skala.fitjasoseo.service.IngestionService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupIngestionRunner implements ApplicationRunner {

    private final ApplicationProperties properties;
    private final IngestionService ingestionService;

    public StartupIngestionRunner(ApplicationProperties properties, IngestionService ingestionService) {
        this.properties = properties;
        this.ingestionService = ingestionService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (properties.data().autoIngestOnStartup()) {
            ingestionService.ingestAll(true);
        }
    }
}
