package com.aetherianartificer.townstead.clothing;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservedClothingTest {
    /** MCA hands clothes without a profession to anyone, even ones marked {@code exclude}. */
    @Test
    void clothesKeptOutOfRandomPicksNameAProfession() throws IOException {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.isDirectory(root.resolve("src/main/resources/data/mca/skins/clothing"))) {
            root = root.getParent();
        }
        List<Path> files;
        try (var walk = Files.walk(root.resolve("src/main/resources/data/mca/skins/clothing"))) {
            files = walk.filter(file -> file.toString().endsWith(".json")).toList();
        }
        assertFalse(files.isEmpty());
        for (Path file : files) {
            for (JsonElement element : JsonParser.parseString(Files.readString(file)).getAsJsonArray()) {
                JsonObject clothes = element.getAsJsonObject();
                if (!clothes.has("exclude") || !clothes.get("exclude").getAsBoolean()) continue;
                assertTrue(clothes.has("profession"), clothes.get("id") + " in " + file.getFileName());
            }
        }
    }
}
