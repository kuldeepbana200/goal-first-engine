package com.goalfirst.engine;

import com.goalfirst.engine.common.validation.GoalDeadline;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Clock;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class GoalFirstEngineApplicationTests {

	@Autowired
	private Clock clock;

	@Autowired
	private Validator validator;

	@Test
	void contextLoads() {
	}

	@Test
	void springBeanValidationUsesTheConfiguredClock() {
		assertEquals("Asia/Kolkata", clock.getZone().getId());
		LocalDate today = LocalDate.now(clock);

		assertEquals(0, validator.validateValue(DeadlineProbe.class, "deadline", today.plusMonths(6)).size());
		assertEquals(0, validator.validateValue(DeadlineProbe.class, "deadline", today.plusMonths(36)).size());
		assertEquals(1, validator.validateValue(DeadlineProbe.class, "deadline", today.plusMonths(6).minusDays(1)).size());
	}

	private record DeadlineProbe(@GoalDeadline LocalDate deadline) {
	}
}
