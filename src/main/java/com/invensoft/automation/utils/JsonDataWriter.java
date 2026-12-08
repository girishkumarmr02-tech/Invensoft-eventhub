package com.invensoft.automation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class JsonDataWriter {

    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private static final Object LOCK = new Object();

    private JsonDataWriter() {}

    public static void writeValue(Path file, String testCaseId, String[] path, String value) {
        synchronized (LOCK) {
            try {
                JsonNode root = MAPPER.readTree(file.toFile());
                ObjectNode node = findTestCase(root, testCaseId);

                for (int i = 0; i < path.length - 1; i++) {
                    JsonNode child = node.get(path[i]);
                    if (child == null || child.isNull()) {
                        node = node.putObject(path[i]);
                    } else if (child.isObject()) {
                        node = (ObjectNode) child;
                    } else {
                        throw new IllegalStateException("'" + path[i] + "' in " + testCaseId + " is not an object");
                    }
                }
                node.put(path[path.length - 1], value);

                Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
                MAPPER.writeValue(tmp.toFile(), root);
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new IllegalStateException("Could not write " + String.join(".", path) + " for " + testCaseId, e);
            }
        }
    }

    private static ObjectNode findTestCase(JsonNode root, String id) {
        if (root.isObject() && root.path(id).isObject()) return (ObjectNode) root.get(id);
        if (root.isArray()) {
            for (JsonNode n : root) if (id.equals(n.path("testCaseId").asText())) return (ObjectNode) n;
        }
        if (root.has("testCases")) return findTestCase(root.get("testCases"), id);
        throw new IllegalArgumentException("Test case not found in JSON: " + id);
    }
}
