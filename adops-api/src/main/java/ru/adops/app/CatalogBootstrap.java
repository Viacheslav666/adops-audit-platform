package ru.adops.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import ru.adops.domain.CatalogSnapshot;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

@Configuration
class CatalogBootstrap {
    @Bean ApplicationRunner importCatalog(CatalogStore store, ObjectMapper json,
        @Value("${adops.catalog.path:catalog/rules.json}") String file) {
        return args -> {
            Path path=Path.of(file);
            if (!Files.isRegularFile(path) || Files.size(path)>5_000_000L)
                throw new IllegalStateException("Catalog file absent or oversized: " + path.getFileName());
            byte[] raw=Files.readAllBytes(path);
            CatalogSnapshot snapshot=json.readerFor(CatalogSnapshot.class)
                .with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).readValue(raw);
            store.importBaseline(snapshot, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw)));
        };
    }
}
