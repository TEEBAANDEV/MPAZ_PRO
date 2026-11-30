package com.mpaz.curricular.model;

import jakarta.persistence.*;

@Entity
@Table(name = "objetivos_curriculares")
public class ObjetivoCurricular {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String idAsignatura;

    @Column(nullable = false)
    private String nombreAsignatura;

    @Column(nullable = false)
    private String codigo;

    @Column(nullable = false)
    private String titulo;

    @Column(length = 2000, nullable = false)
    private String descripcion;

    @Column(length = 1000, nullable = false)
    private String pregunta;

    @Column(length = 1000, nullable = false)
    private String opciones;

    @Column(nullable = false)
    private Integer indiceCorrecto = 0;

    @Column(nullable = false)
    private String estado = "PENDIENTE";

    @Column(nullable = false)
    private Boolean asignadoAlCurso = false;

    @Column(nullable = false)
    private Integer intentosMaximos = 3;

    private String fechaInicio = "2026-03-01";
    private String fechaFin = "2026-12-15";

    public ObjetivoCurricular() {
    }

    public ObjetivoCurricular(
            Long id,
            String idAsignatura,
            String nombreAsignatura,
            String codigo,
            String titulo,
            String descripcion,
            String pregunta,
            String opciones,
            Integer indiceCorrecto,
            String estado,
            Boolean asignadoAlCurso,
            Integer intentosMaximos
    ) {
        this.id = id;
        this.idAsignatura = idAsignatura;
        this.nombreAsignatura = nombreAsignatura;
        this.codigo = codigo;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.pregunta = pregunta;
        this.opciones = opciones;
        this.indiceCorrecto = indiceCorrecto;
        this.estado = estado;
        this.asignadoAlCurso = asignadoAlCurso;
        this.intentosMaximos = intentosMaximos;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIdAsignatura() { return idAsignatura; }
    public void setIdAsignatura(String idAsignatura) { this.idAsignatura = idAsignatura; }

    public String getNombreAsignatura() { return nombreAsignatura; }
    public void setNombreAsignatura(String nombreAsignatura) { this.nombreAsignatura = nombreAsignatura; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getPregunta() { return pregunta; }
    public void setPregunta(String pregunta) { this.pregunta = pregunta; }

    public String getOpciones() { return opciones; }
    public void setOpciones(String opciones) { this.opciones = opciones; }

    public Integer getIndiceCorrecto() { return indiceCorrecto; }
    public void setIndiceCorrecto(Integer indiceCorrecto) { this.indiceCorrecto = indiceCorrecto; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Boolean getAsignadoAlCurso() { return asignadoAlCurso; }
    public void setAsignadoAlCurso(Boolean asignadoAlCurso) { this.asignadoAlCurso = asignadoAlCurso; }

    public Integer getIntentosMaximos() { return intentosMaximos; }
    public void setIntentosMaximos(Integer intentosMaximos) { this.intentosMaximos = intentosMaximos; }

    public String getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }

    public String getFechaFin() { return fechaFin; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }
}
