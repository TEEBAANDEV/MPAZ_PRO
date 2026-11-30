package com.mpaz.evaluaciones.model;

import jakarta.persistence.*;

@Entity
@Table(name = "informes_pedagogicos")
public class InformePedagogico {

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
    private String asignatura;

    @Column(nullable = false)
    private Integer porcentajeLogro = 0;

    @Column(nullable = false)
    private Integer desafiosCompletados = 0;

    @Column(nullable = false)
    private Integer estrellas = 0;

    @Column(length = 1500, nullable = false)
    private String observacionDocente = "";

    @Column(nullable = false)
    private String fecha;

    public InformePedagogico() {
    }

    public InformePedagogico(
            Long id,
            String idEstudiante,
            String nombreEstudiante,
            String curso,
            String idAsignatura,
            String asignatura,
            Integer porcentajeLogro,
            Integer desafiosCompletados,
            Integer estrellas,
            String observacionDocente,
            String fecha
    ) {
        this.id = id;
        this.idEstudiante = idEstudiante;
        this.nombreEstudiante = nombreEstudiante;
        this.curso = curso;
        this.idAsignatura = idAsignatura;
        this.asignatura = asignatura;
        this.porcentajeLogro = porcentajeLogro;
        this.desafiosCompletados = desafiosCompletados;
        this.estrellas = estrellas;
        this.observacionDocente = observacionDocente;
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

    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }

    public Integer getPorcentajeLogro() { return porcentajeLogro; }
    public void setPorcentajeLogro(Integer porcentajeLogro) { this.porcentajeLogro = porcentajeLogro; }

    public Integer getDesafiosCompletados() { return desafiosCompletados; }
    public void setDesafiosCompletados(Integer desafiosCompletados) { this.desafiosCompletados = desafiosCompletados; }

    public Integer getEstrellas() { return estrellas; }
    public void setEstrellas(Integer estrellas) { this.estrellas = estrellas; }

    public String getObservacionDocente() { return observacionDocente; }
    public void setObservacionDocente(String observacionDocente) { this.observacionDocente = observacionDocente; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}
