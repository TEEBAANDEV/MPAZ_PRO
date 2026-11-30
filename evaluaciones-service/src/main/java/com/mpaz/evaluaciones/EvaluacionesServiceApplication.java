package com.mpaz.evaluaciones;

import com.mpaz.evaluaciones.model.InformePedagogico;
import com.mpaz.evaluaciones.model.Nota;
import com.mpaz.evaluaciones.repository.InformeRepository;
import com.mpaz.evaluaciones.repository.NotaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EvaluacionesServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EvaluacionesServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initEvaluaciones(NotaRepository notaRepo, InformeRepository informeRepo) {
        return args -> {
            if (notaRepo.count() == 0) {
                notaRepo.save(new Nota(null, "lucas", "Lucas González", "2° Básico A", "lenguaje",
                        "Lenguaje y Comunicación", "Lectura Comprensiva: El Pequeño Zorrito", 6.8,
                        "Excelente dicción, fluidez y comprensión de ideas principales.", "14/10/2026"));
                notaRepo.save(new Nota(null, "lucas", "Lucas González", "2° Básico A", "lenguaje",
                        "Lenguaje y Comunicación", "Dictado de Palabras y Caligrafía", 6.5,
                        "Buena ortografía; reforzar la separación de palabras.", "18/10/2026"));
                notaRepo.save(new Nota(null, "lucas", "Lucas González", "2° Básico A", "matematica",
                        "Matemática", "Cálculo Mental y Sumas hasta 100", 7.0,
                        "Resolución perfecta, cálculo mental rápido y seguro.", "15/10/2026"));
                notaRepo.save(new Nota(null, "lucas", "Lucas González", "2° Básico A", "matematica",
                        "Matemática", "Resolución de Problemas Cotidianos", 6.2,
                        "Buen razonamiento; revisar las sumas con reserva.", "19/10/2026"));
                notaRepo.save(new Nota(null, "lucas", "Lucas González", "2° Básico A", "ciencias",
                        "Ciencias Naturales", "Animales Nativos de Chile y Hábitats", 6.7,
                        "Identificó correctamente al cóndor andino y al huemul.", "16/10/2026"));
                notaRepo.save(new Nota(null, "lucas", "Lucas González", "2° Básico A", "historia",
                        "Historia y Geografía", "Pueblos Originarios y Tradiciones Chilenas", 7.0,
                        "Destacada comprensión de nuestras tradiciones y bailes típicos.", "17/10/2026"));
                notaRepo.save(new Nota(null, "sofia", "Sofía Muñoz", "2° Básico A", "lenguaje",
                        "Lenguaje y Comunicación", "Lectura Comprensiva: El Pequeño Zorrito", 6.9,
                        "Lectura fluida y gran expresividad al leer en voz alta.", "14/10/2026"));
            }

            if (informeRepo.count() == 0) {
                informeRepo.save(new InformePedagogico(null, "lucas", "Lucas González", "2° Básico A",
                        "lenguaje", "Lenguaje y Comunicación", 85, 3, 4,
                        "Excelente comprensión lectora apoyada en la lectura en voz alta.", "20/10/2026"));
                informeRepo.save(new InformePedagogico(null, "lucas", "Lucas González", "2° Básico A",
                        "matematica", "Matemática", 90, 4, 5,
                        "Gran desempeño en cálculo mental y resolución de problemas.", "20/10/2026"));
                informeRepo.save(new InformePedagogico(null, "sofia", "Sofía Muñoz", "2° Básico A",
                        "lenguaje", "Lenguaje y Comunicación", 92, 4, 6,
                        "Participa con entusiasmo y apoya a sus compañeros de banco.", "20/10/2026"));
            }
        };
    }
}
