package dev.mps;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class MpsApplication {

	public static void main(String[] args) {
		SpringApplication.run(MpsApplication.class, args);
	}

}
