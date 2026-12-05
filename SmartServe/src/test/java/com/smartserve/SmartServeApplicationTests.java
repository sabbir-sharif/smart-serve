package com.smartserve;

import com.smartserve.common.config.SmartServeProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SmartServeApplicationTests {

	@Autowired
	private SmartServeProperties smartServeProperties;

	@Test
	void contextLoads() {
		assertThat(smartServeProperties.getRestaurant().getDefaultTimezone()).isEqualTo("Asia/Dhaka");
		assertThat(smartServeProperties.getRestaurant().getDefaultQueuePrefix()).isEqualTo("A");
	}

}
