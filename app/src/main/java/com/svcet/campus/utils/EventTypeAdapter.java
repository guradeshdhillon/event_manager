package com.svcet.campus.utils;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import com.svcet.campus.model.Event;
import com.svcet.campus.model.GuestLectureEvent;
import com.svcet.campus.model.HackathonEvent;
import com.svcet.campus.model.WorkshopEvent;

import java.lang.reflect.Type;

/**
 * Custom Gson adapter that handles POLYMORPHIC serialization of Event subclasses.
 *
 * The problem: when we save a List<Event> to JSON, Gson doesn't know
 * whether each element is a HackathonEvent, WorkshopEvent, or GuestLectureEvent.
 * When reading back, it would just create a plain Event object and lose
 * all the subclass-specific fields (teamSize, speakerName, etc.).
 *
 * The solution: we store an extra field "eventType" in each JSON object.
 * On read, we check that field and deserialize into the correct subclass.
 *
 * OOP Concepts: Polymorphism (runtime type resolution), Interface implementation,
 *               File Handling (enables correct Gson deserialization of subclasses)
 */
public class EventTypeAdapter implements JsonSerializer<Event>, JsonDeserializer<Event> {

    // The key we embed in every saved Event JSON object
    private static final String TYPE_FIELD = "eventType";

    /**
     * Serialization: Event subclass → JsonElement
     * Adds the "eventType" discriminator field so we can restore
     * the correct subclass on read.
     */
    @Override
    public JsonElement serialize(Event src,
                                 Type typeOfSrc,
                                 JsonSerializationContext context) {

        // Serialize the full object (using the actual runtime class)
        JsonObject result = context.serialize(src, src.getClass()).getAsJsonObject();

        // Embed the type tag so we know which subclass to restore later
        result.addProperty(TYPE_FIELD, src.getEventType());

        return result;
    }

    /**
     * Deserialization: JsonElement → correct Event subclass
     * Reads the "eventType" field and delegates to the right class.
     */
    @Override
    public Event deserialize(JsonElement json,
                             Type typeOfT,
                             JsonDeserializationContext context) throws JsonParseException {

        JsonObject jsonObject = json.getAsJsonObject();

        // Read the discriminator field
        String type = jsonObject.has(TYPE_FIELD)
                ? jsonObject.get(TYPE_FIELD).getAsString()
                : "Workshop"; // safe default

        // Deserialize into the correct subclass based on type tag
        switch (type) {
            case "Hackathon":
                return context.deserialize(jsonObject, HackathonEvent.class);
            case "Workshop":
                return context.deserialize(jsonObject, WorkshopEvent.class);
            case "Guest Lecture":
                return context.deserialize(jsonObject, GuestLectureEvent.class);
            default:
                // Unknown type — return a WorkshopEvent as safe fallback
                return context.deserialize(jsonObject, WorkshopEvent.class);
        }
    }
}