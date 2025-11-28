/**
 * @author: Navdeep
 * Date: 2025-11-27
 * Time: 10:00 a.m.
 */
package com.example.locator;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import static com.example.locator.Locator.converEpochToDateTime;

public class LocatorStore {
    private Map<String, Locator> store = new HashMap<>();
    private File backingFile;
    private ObjectMapper mapper = new ObjectMapper();

    public LocatorStore(String resourcePath) {
        try {
            // Use external file path if provided else load from resources then copy to temp file for writes
            URL res = getClass().getClassLoader().getResource(resourcePath);
            if (res != null) {
                // load into memory
                store = mapper.readValue(res, new TypeReference<Map<String, Locator>>() {});
                // create writable copy in target directory
                backingFile = new File("src/main/resources/locators.json");
                mapper.writerWithDefaultPrettyPrinter().writeValue(backingFile, store);
            } else {
                backingFile = new File("src/main/resources/locators.json");
                if (backingFile.exists()) {
                    store = mapper.readValue(backingFile, new TypeReference<Map<String, Locator>>() {});
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to init LocatorStore", e);
        }
    }

    public Locator get(String key) {
        return store.get(key);
    }

    public void put(String key, Locator locator) {
        locator.setLastUpdated(converEpochToDateTime());
        store.put(key, locator);
        persist();
    }

    private synchronized void persist() {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(backingFile, store);
        } catch (Exception e) {
            throw new RuntimeException("Failed to persist locators", e);
        }
    }
}
