package com.corpaliv.colaboracionservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.jwt.secret=test-only-corpaliv-key-not-for-production-32bytes")
class ColaboracionServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
