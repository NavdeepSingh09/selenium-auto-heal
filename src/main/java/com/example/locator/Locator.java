/**
 * @author: Navdeep
 * Date: 2025-11-27
 * Time: 10:00 a.m.
 */
package com.example.locator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Locator {
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    private String key;
    private String type; // "css", "xpath", "id", "name"
    private String value;
    private String source; // "llm" or "healed"
    private String lastUpdated;

    public Locator() {}

    public Locator(String key, String type, String value, String source) {
        this.key = key;
        this.type = type;
        this.value = value;
        this.source = source;
        this.lastUpdated = converEpochToDateTime();
    }
     public static String  converEpochToDateTime(){
        long Epoch = Instant.now().toEpochMilli();
         Instant instant = Instant.ofEpochMilli(Epoch);
         ZonedDateTime zonedDateTime = instant.atZone(ZoneId.systemDefault());
         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
         return zonedDateTime.format(formatter);
     }

}
