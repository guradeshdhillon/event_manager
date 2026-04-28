package com.svcet.campus.utils;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.ZonedDateTime;

/**
 * Custom Gson TypeAdapter for ZonedDateTime.
 *
 * Gson does not know how to serialize/deserialize java.time classes
 * by default. This adapter converts ZonedDateTime to/from its
 * ISO-8601 string representation (e.g., "2025-10-15T10:00:00+05:30[Asia/Kolkata]").
 *
 * OOP Concepts: Class, Inheritance (extends TypeAdapter), File Handling support
 */
public class ZonedDateTimeAdapter extends TypeAdapter<ZonedDateTime> {

    /**
     * Serialization: ZonedDateTime → JSON string
     * Called when writing objects TO the JSON file.
     */
    @Override
    public void write(JsonWriter out, ZonedDateTime value) throws IOException {
        if (value == null) {
            out.nullValue();
        } else {
            // Store as ISO-8601 string — preserves timezone info
            out.value(value.toString());
        }
    }

    /**
     * Deserialization: JSON string → ZonedDateTime
     * Called when reading objects FROM the JSON file.
     */
    @Override
    public ZonedDateTime read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        try {
            // Parse the ISO-8601 string back to ZonedDateTime
            return ZonedDateTime.parse(in.nextString());
        } catch (Exception e) {
            // If the stored string is malformed, return null safely
            return null;
        }
    }
}