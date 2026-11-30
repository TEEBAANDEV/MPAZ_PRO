package com.mpaz.evaluaciones.repository;

import com.mpaz.evaluaciones.model.InformePedagogico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InformeRepository extends JpaRepository<InformePedagogico, Long> {
    List<InformePedagogico> findByIdEstudianteIgnoreCase(String idEstudiante);
    Optional<InformePedagogico> findByIdEstudianteIgnoreCaseAndIdAsignaturaIgnoreCase(String idEstudiante, String idAsignatura);
}
