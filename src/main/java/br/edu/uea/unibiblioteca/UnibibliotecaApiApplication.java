package br.edu.uea.unibiblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class UnibibliotecaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(UnibibliotecaApiApplication.class, args);
    }
}
