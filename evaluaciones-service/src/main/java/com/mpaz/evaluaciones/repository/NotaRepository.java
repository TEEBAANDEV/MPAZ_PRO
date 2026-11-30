package com.mpaz.evaluaciones.repository;

import com.mpaz.evaluaciones.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotaRepository extends JpaRepository<Nota, Long> {
    List<Nota> findAllByOrderByIdDesc();
    List<Nota> findByIdEstudianteIgnoreCaseOrderByIdDesc(String idEstudiante);
}
