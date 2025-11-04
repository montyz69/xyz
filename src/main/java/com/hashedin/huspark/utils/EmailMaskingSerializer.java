package com.hashedin.huspark.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class EmailMaskingSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String email, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (email == null || email.isEmpty()) {
            gen.writeString("");
            return;
        }

        int atIndex = email.indexOf('@');
        if (atIndex <= 0) {
            gen.writeString(email);
            return;
        }

        String username = email.substring(0, atIndex);
        String domain = email.substring(atIndex);

        if (username.length() <= 2) {
            gen.writeString("*".repeat(username.length()) + domain);
        } else {
            String masked = username.charAt(0) +
                    "*".repeat(username.length() - 2) +
                    username.charAt(username.length() - 1) +
                    domain;
            gen.writeString(masked);
        }
    }
}