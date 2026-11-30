package com.mpaz.curricular.repository;

import com.mpaz.curricular.model.ObjetivoCurricular;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ObjetivoCurricularRepository extends JpaRepository<ObjetivoCurricular, Long> {
    List<ObjetivoCurricular> findByEstadoIgnoreCaseAndAsignadoAlCursoTrue(String estado);
}
