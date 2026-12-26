package com.clinicqueue.appointmentqueuesystem;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"JWT_SECRET=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
})
class AppointmentQueueSystemApplicationTests {

	@Test
	void contextLoads() {
	}
}
