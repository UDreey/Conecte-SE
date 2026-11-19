package br.com.conectse.projeto_conecte;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ConecteSeApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConecteSeApplication.class, args);
	}

}
