package com.cineverse.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.booking.expiration.enabled=false")
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
