package com.nabdia.protocols;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:protocols;MODE=PostgreSQL", "spring.jpa.hibernate.ddl-auto=create-drop"})
class ProtocolsApplicationTests {

	@Test
	void contextLoads() {
	}

}
