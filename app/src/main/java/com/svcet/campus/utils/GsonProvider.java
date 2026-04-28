package com.svcet.campus.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.User;

import java.time.ZonedDateTime;

/**
 * Provides a pre-configured Gson instance used across the entire app.
 *
 * Registers all custom TypeAdapters so serialization and
 * deserialization work correctly for polymorphic types and java.time.
 *
 * Uses a simple static factory — single point of configuration.
 *
 * OOP Concepts: Utility class, Encapsulation, File Handling support
 */
public class GsonProvider {

    // Private constructor — this class should never be instantiated
    private GsonProvider() {}

    /**
     * Builds and returns a fully configured Gson instance.
     *
     * @return Gson instance with all adapters registered
     */
    public static Gson getGson() {
        return new GsonBuilder()
                // Handle ZonedDateTime <-> ISO-8601 string
                .registerTypeAdapter(ZonedDateTime.class, new ZonedDateTimeAdapter())
                // Handle polymorphic Event subclasses
                .registerTypeAdapter(Event.class, new EventTypeAdapter())
                // Handle polymorphic User subclasses
                .registerTypeAdapter(User.class, new UserTypeAdapter())
                // Pretty-print JSON (makes files human-readable for demo)
                .setPrettyPrinting()
                // Allow serialization of fields with null values
                .serializeNulls()
                .create();
    }
}