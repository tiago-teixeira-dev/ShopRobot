package com.example.apptwo.importer;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link JsonFileReader} (USLP05 - AC3).
 */
class JsonFileReaderTest {

    @TempDir
    Path dir;

    private final JsonFileReader reader = new JsonFileReader();

    /** Creates a temporary file with the given content. */
    private Path write(String name, String content) throws IOException {
        Path file = dir.resolve(name);
        Files.writeString(file, content);
        return file;
    }

    @Test
    void readsValidJson() throws Exception {
        Path file = write("valid.geojson", """
                {"type": "FeatureCollection",
                 "features": [{"type": "Feature", "properties": {"name": "Nike", "level": 0}}]}
                """);

        JsonNode root = reader.read(file);

        assertEquals("FeatureCollection", root.get("type").asText());
        assertEquals("Nike", root.get("features").get(0).get("properties").get("name").asText());
    }

    @Test
    void missingFileThrows() {
        JsonReadException e = assertThrows(JsonReadException.class,
                () -> reader.read(dir.resolve("nope.json")));
        assertTrue(e.getMessage().startsWith("File not found"));
    }

    @Test
    void nullPathThrows() {
        assertThrows(JsonReadException.class, () -> reader.read(null));
    }

    @Test
    void invalidJsonThrows() throws IOException {
        Path file = write("broken.json", "{\"type\": \"FeatureCollection\",");
        JsonReadException e = assertThrows(JsonReadException.class, () -> reader.read(file));
        assertTrue(e.getMessage().startsWith("Invalid JSON"));
    }

    @Test
    void emptyFileThrows() throws IOException {
        Path file = write("empty.json", "");
        JsonReadException e = assertThrows(JsonReadException.class, () -> reader.read(file));
        assertTrue(e.getMessage().startsWith("The file is empty"));
    }
}