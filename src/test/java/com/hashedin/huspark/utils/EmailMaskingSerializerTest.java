package com.hashedin.huspark.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailMaskingSerializerTest {

    private EmailMaskingSerializer serializer;

    @Mock
    private JsonGenerator jsonGenerator;

    @Mock
    private SerializerProvider serializerProvider;

    @BeforeEach
    void setUp() {
        serializer = new EmailMaskingSerializer();
    }

    @Test
    void testSerialize_NullEmail() throws IOException {
        serializer.serialize(null, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("");
    }

    @Test
    void testSerialize_EmptyEmail() throws IOException {
        serializer.serialize("", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("");
    }

    @Test
    void testSerialize_NoAtSymbol() throws IOException {
        String email = "invalidemail";
        serializer.serialize(email, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString(email);
    }

    @Test
    void testSerialize_AtSymbolAtStart() throws IOException {
        String email = "@example.com";
        serializer.serialize(email, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString(email);
    }

    @Test
    void testSerialize_ShortUsername_1Char() throws IOException {
        serializer.serialize("a@example.com", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("*@example.com");
    }

    @Test
    void testSerialize_ShortUsername_2Chars() throws IOException {
        serializer.serialize("ab@example.com", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("**@example.com");
    }

    @Test
    void testSerialize_NormalUsername_3Chars() throws IOException {
        serializer.serialize("abc@example.com", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("a*c@example.com");
    }

    @Test
    void testSerialize_NormalUsername_4Chars() throws IOException {
        serializer.serialize("john@example.com", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("j**n@example.com");
    }

    @Test
    void testSerialize_NormalUsername_LongEmail() throws IOException {
        serializer.serialize("johndoe@example.com", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("j*****e@example.com");
    }

    @Test
    void testSerialize_ComplexEmail() throws IOException {
        serializer.serialize("test.user@company.co.uk", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("t*******r@company.co.uk");
    }

    @Test
    void testSerialize_EmailWithNumbers() throws IOException {
        serializer.serialize("user123@example.com", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("u*****3@example.com");
    }

    @Test
    void testSerialize_EmailWithSpecialChars() throws IOException {
        serializer.serialize("user.name+tag@example.com", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("u***********g@example.com");
    }

    @Test
    void testSerialize_VeryShortDomain() throws IOException {
        serializer.serialize("test@a.b", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("t**t@a.b");
    }

    @Test
    void testSerialize_MinimalValidEmail() throws IOException {
        serializer.serialize("a@b", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("*@b");
    }

    @Test
    void testSerialize_LongUsername() throws IOException {
        serializer.serialize("verylongusername@example.com", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("v**************e@example.com");
    }
}