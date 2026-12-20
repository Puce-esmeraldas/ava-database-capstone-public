package com.project.back_end;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@org.springframework.test.context.ActiveProfiles("local")
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:clinic-test;DB_CLOSE_DELAY=-1")
class BackEndApplicationTests {

	@Test
	void contextLoads() {
	}

}
