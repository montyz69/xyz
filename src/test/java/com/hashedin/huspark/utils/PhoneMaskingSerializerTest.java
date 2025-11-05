package com.hashedin.huspark.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PhoneMaskingSerializerTest {

    private PhoneMaskingSerializer serializer;

    @Mock
    private JsonGenerator jsonGenerator;

    @Mock
    private SerializerProvider serializerProvider;

    @BeforeEach
    void setUp() {
        serializer = new PhoneMaskingSerializer();
    }

    @Test
    void testSerialize_NullPhone() throws IOException {
        serializer.serialize(null, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("");
    }

    @Test
    void testSerialize_EmptyPhone() throws IOException {
        serializer.serialize("", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("");
    }

    @Test
    void testSerialize_ShortPhone_1Digit() throws IOException {
        serializer.serialize("1", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("*");
    }

    @Test
    void testSerialize_ShortPhone_2Digits() throws IOException {
        serializer.serialize("12", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("**");
    }

    @Test
    void testSerialize_ShortPhone_3Digits() throws IOException {
        serializer.serialize("123", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("***");
    }

    @Test
    void testSerialize_ShortPhone_4Digits() throws IOException {
        serializer.serialize("1234", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("****");
    }

    @Test
    void testSerialize_NormalPhone_10Digits() throws IOException {
        serializer.serialize("1234567890", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("******7890");
    }

    @Test
    void testSerialize_NormalPhone_WithCountryCode() throws IOException {
        serializer.serialize("+911234567890", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("*********7890");
    }

    @Test
    void testSerialize_Phone_5Digits() throws IOException {
        serializer.serialize("12345", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("*2345");
    }

    @Test
    void testSerialize_Phone_8Digits() throws IOException {
        serializer.serialize("12345678", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("****5678");
    }

    @Test
    void testSerialize_PhoneWithSpaces() throws IOException {
        serializer.serialize("123 456 7890", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("********7890");
    }

    @Test
    void testSerialize_PhoneWithDashes() throws IOException {
        serializer.serialize("123-456-7890", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("********7890");
    }
}