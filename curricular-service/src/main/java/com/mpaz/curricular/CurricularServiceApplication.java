package com.mpaz.curricular;

import com.mpaz.curricular.model.ObjetivoCurricular;
import com.mpaz.curricular.repository.ObjetivoCurricularRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CurricularServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CurricularServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initObjetivos(ObjetivoCurricularRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                // Lenguaje
                repo.save(new ObjetivoCurricular(
                        null, "lenguaje", "Lenguaje y Comunicación", "OA 04",
                        "Lectura de Cuentos Breves",
                        "Había una vez un pequeño zorrito chileno que vivía en la cordillera. Cada mañana saludaba al sol y ayudaba a sus amigos del bosque a encontrar semillas.",
                        "¿Dónde vivía el pequeño zorrito del cuento?",
                        "En la cordillera,En la playa,En la ciudad",
                        0, "AUTORIZADO", true, 3
                ));
                repo.save(new ObjetivoCurricular(
                        null, "lenguaje", "Lenguaje y Comunicación", "OA 05",
                        "Fábula de la Tortuga y la Liebre",
                        "La tortuga avanzaba paso a paso sin rendirse, mientras la liebre confiaba en su velocidad y se quedó dormida bajo un árbol.",
                        "¿Quién llegó primero a la meta gracias a su constancia?",
                        "La liebre veloz,La tortuga constante,El búho del bosque",
                        1, "AUTORIZADO", true, 3
                ));

                // Matemática
                repo.save(new ObjetivoCurricular(
                        null, "matematica", "Matemática", "OA 09",
                        "Adición y Sustracción hasta el 100",
                        "En la sala de 2° básico, Sofía tiene 15 lápices de colores y su compañero le regala 10 lápices más para dibujar.",
                        "¿Cuántos lápices tiene Sofía en total?",
                        "20 lápices,25 lápices,30 lápices",
                        1, "AUTORIZADO", true, 3
                ));
                repo.save(new ObjetivoCurricular(
                        null, "matematica", "Matemática", "OA 11",
                        "Resta en Problemas Cotidianos",
                        "Lucas llevó 18 bolitas al recreo y prestó 6 bolitas a su mejor amigo para jugar en el patio.",
                        "¿Con cuántas bolitas se quedó Lucas?",
                        "12 bolitas,14 bolitas,24 bolitas",
                        0, "AUTORIZADO", true, 3
                ));

                // Ciencias
                repo.save(new ObjetivoCurricular(
                        null, "ciencias", "Ciencias Naturales", "OA 02",
                        "Animales Nativos de Chile",
                        "El huemul y el cóndor andino son animales protegidos en nuestro país. El cóndor vuela alto en la cordillera y el huemul camina por los bosques del sur.",
                        "¿Cuál de estos animales vuela en la cordillera?",
                        "El cóndor andino,El pudú,El delfín chileno",
                        0, "AUTORIZADO", true, 3
                ));
                repo.save(new ObjetivoCurricular(
                        null, "ciencias", "Ciencias Naturales", "OA 03",
                        "Ciclo del Agua en la Naturaleza",
                        "El calor del sol evapora el agua del mar, sube formando nubes blancas y luego cae como lluvia sobre los ríos y montañas.",
                        "¿Qué forma el vapor de agua cuando sube al cielo?",
                        "Rocas volcánicas,Nubes en el cielo,Arena de playa",
                        1, "AUTORIZADO", true, 3
                ));

                // Historia
                repo.save(new ObjetivoCurricular(
                        null, "historia", "Historia y Geografía", "OA 01",
                        "Pueblos Originarios y Tradiciones",
                        "En Chile celebramos nuestras fiestas tradicionales con bailes típicos como la cueca y platos tradicionales como las ricas empanadas chilenas.",
                        "¿Cuál es nuestro baile típico tradicional?",
                        "El tango,La cueca,La salsa",
                        1, "AUTORIZADO", true, 3
                ));
                repo.save(new ObjetivoCurricular(
                        null, "historia", "Historia y Geografía", "OA 07",
                        "Zonas Naturales de Chile",
                        "En el Norte Grande de Chile se encuentra el Desierto de Atacama, el lugar más árido y soleado del planeta.",
                        "¿Dónde está ubicado el Desierto de Atacama?",
                        "En el Norte Grande,En la Antártica,En Isla de Pascua",
                        0, "AUTORIZADO", true, 3
                ));

                // Ejemplo de propuesta docente pendiente de autorización UTP
                repo.save(new ObjetivoCurricular(
                        null, "lenguaje", "Lenguaje y Comunicación", "OA 06",
                        "Comprensión de Poemas Infantiles",
                        "Las rondas de Gabriela Mistral nos invitan a cantar tomados de la mano mirando los cerros y el mar de Chile.",
                        "¿Qué nos invitan a hacer las rondas del poema?",
                        "Cantar tomados de la mano,Dormir toda la tarde,Correr en silencio",
                        0, "PENDIENTE", false, 3
                ));
            }
        };
    }
}
