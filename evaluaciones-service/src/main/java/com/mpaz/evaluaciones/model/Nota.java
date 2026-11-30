package com.mpaz.evaluaciones.model;

import jakarta.persistence.*;

@Entity
@Table(name = "notas")
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String idEstudiante;

    @Column(nullable = false)
    private String nombreEstudiante;

    @Column(nullable = false)
    private String curso = "2° Básico A";

    @Column(nullable = false)
    private String idAsignatura;

    @Column(nullable = false)
    private String nombreAsignatura;

    @Column(nullable = false)
    private String tituloEvaluacion;

    @Column(nullable = false)
    private Double calificacion;

    @Column(length = 1000, nullable = false)
    private String retroalimentacion;

    @Column(nullable = false)
    private String fecha;

    public Nota() {
    }

    public Nota(
            Long id,
            String idEstudiante,
            String nombreEstudiante,
            String curso,
            String idAsignatura,
            String nombreAsignatura,
            String tituloEvaluacion,
            Double calificacion,
            String retroalimentacion,
            String fecha
    ) {
        this.id = id;
        this.idEstudiante = idEstudiante;
        this.nombreEstudiante = nombreEstudiante;
        this.curso = curso;
        this.idAsignatura = idAsignatura;
        this.nombreAsignatura = nombreAsignatura;
        this.tituloEvaluacion = tituloEvaluacion;
        this.calificacion = calificacion;
        this.retroalimentacion = retroalimentacion;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(String idEstudiante) { this.idEstudiante = idEstudiante; }

    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }

    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }

    public String getIdAsignatura() { return idAsignatura; }
    public void setIdAsignatura(String idAsignatura) { this.idAsignatura = idAsignatura; }

    public String getNombreAsignatura() { return nombreAsignatura; }
    public void setNombreAsignatura(String nombreAsignatura) { this.nombreAsignatura = nombreAsignatura; }

    public String getTituloEvaluacion() { return tituloEvaluacion; }
    public void setTituloEvaluacion(String tituloEvaluacion) { this.tituloEvaluacion = tituloEvaluacion; }

    public Double getCalificacion() { return calificacion; }
    public void setCalificacion(Double calificacion) { this.calificacion = calificacion; }

    public String getRetroalimentacion() { return retroalimentacion; }
    public void setRetroalimentacion(String retroalimentacion) { this.retroalimentacion = retroalimentacion; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}
