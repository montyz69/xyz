package com.hashedin.huspark.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class PhoneMaskingSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String phone, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (phone == null || phone.isEmpty()) {
            gen.writeString("");
            return;
        }

        if (phone.length() <= 4) {
            gen.writeString("*".repeat(phone.length()));
            return;
        }

        String masked = "*".repeat(phone.length() - 4) + phone.substring(phone.length() - 4);
        gen.writeString(masked);
    }
}