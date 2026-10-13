package com.example.apptwo.importer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads a JSON file and returns its content as a tree of {@link JsonNode}.
 *
 * <p>Base for the GeoJSON import of stores and levels (USLP06).
 * Any problem is reported as a {@link JsonReadException} with a clear message.</p>
 */
public class JsonFileReader {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Reads and parses a JSON file.
     *
     * @param file path of the file to read
     * @return the root node of the parsed content
     * @throws JsonReadException if the file is missing, empty,
     *                           cannot be read or is not valid JSON
     */
    public JsonNode read(Path file) throws JsonReadException {
        if (file == null || !Files.isRegularFile(file)) {
            throw new JsonReadException("File not found: " + file);
        }
        try {
            JsonNode root = mapper.readTree(file.toFile());
            if (root == null || root.isMissingNode()) {
                throw new JsonReadException("The file is empty: " + file);
            }
            return root;
        } catch (JsonProcessingException e) {
            throw new JsonReadException("Invalid JSON in " + file
                    + " (line " + e.getLocation().getLineNr() + ")", e);
        } catch (IOException e) {
            throw new JsonReadException("Could not read the file: " + file, e);
        }
    }
}