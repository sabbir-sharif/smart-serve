package com.smartserve;

import com.smartserve.common.config.SmartServeProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(SmartServeProperties.class)
public class SmartServeApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartServeApplication.class, args);
	}

}
