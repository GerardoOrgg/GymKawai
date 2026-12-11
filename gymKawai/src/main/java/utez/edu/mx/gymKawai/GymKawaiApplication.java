package utez.edu.mx.gymKawai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GymKawaiApplication {

	public static void main(String[] args) {
		SpringApplication.run(GymKawaiApplication.class, args);
	}

}
