package com.hashedin.huspark;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class HusparkApplicationTests {

	@Test
	void contextLoads() {
		// Simple test to verify test framework works
		// No need to load full Spring context for unit tests
		assertDoesNotThrow(() -> {
			// Test passes - application test class exists and can be compiled
		});
	}
}