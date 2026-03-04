package gov.usds.ecfrmetrics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RedApplication {

	public static void main(String[] args) {
		System.out.println("ECFR Govt up and running.....");
		SpringApplication.run(RedApplication.class, args);
	}

}
