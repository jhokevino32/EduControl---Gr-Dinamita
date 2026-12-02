package pe.edu.certus.educontrol;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import pe.edu.certus.educontrol.model.Alumno;
import pe.edu.certus.educontrol.repository.AlumnoRepository;

@SpringBootApplication
public class EduControlApplication {

    public static void main(String[] args) {
        SpringApplication.run(EduControlApplication.class, args);
    }

    // Esto inserta un alumno de prueba al arrancar la aplicación
    @Bean
    CommandLineRunner initData(AlumnoRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                Alumno a1 = new Alumno();
                a1.setDni("75816457");
                a1.setNombres("Jhon Kevin");
                a1.setApellidos("Gonzales");
                repo.save(a1);
            }
        };
    }
}