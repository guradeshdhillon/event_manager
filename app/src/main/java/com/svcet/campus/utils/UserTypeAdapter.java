package com.svcet.campus.utils;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import com.svcet.campus.model.Organizer;
import com.svcet.campus.model.Student;
import com.svcet.campus.model.User;

import java.lang.reflect.Type;

/**
 * Custom Gson adapter for polymorphic User (Student / Organizer).
 *
 * Works exactly like EventTypeAdapter — embeds a "role" discriminator
 * field on write, reads it back to pick the correct subclass on read.
 *
 * OOP Concepts: Polymorphism, Interface implementation, File Handling
 */
public class UserTypeAdapter implements JsonSerializer<User>, JsonDeserializer<User> {

    private static final String TYPE_FIELD = "role";

    @Override
    public JsonElement serialize(User src,
                                 Type typeOfSrc,
                                 JsonSerializationContext context) {

        JsonObject result = context.serialize(src, src.getClass()).getAsJsonObject();
        result.addProperty(TYPE_FIELD, src.getRole());
        return result;
    }

    @Override
    public User deserialize(JsonElement json,
                            Type typeOfT,
                            JsonDeserializationContext context) throws JsonParseException {

        JsonObject jsonObject = json.getAsJsonObject();

        String role = jsonObject.has(TYPE_FIELD)
                ? jsonObject.get(TYPE_FIELD).getAsString()
                : User.ROLE_STUDENT;

        switch (role) {
            case User.ROLE_ORGANIZER:
                return context.deserialize(jsonObject, Organizer.class);
            case User.ROLE_STUDENT:
            default:
                return context.deserialize(jsonObject, Student.class);
        }
    }
}