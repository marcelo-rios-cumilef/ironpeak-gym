package com.example.ironpeakgym.modelo;

import java.time.LocalDate;

public abstract class Membresia {

    private String codigo;
    private String sede;
    private LocalDate fechaInicio;
    private EstadoMembresia estado;
    private Socio socio;

    public Membresia(String codigo, String sede, LocalDate fechaInicio, Socio socio)
            throws ValidacionException {
        if (codigo == null || !codigo.matches("(MEN|TRI|ANU)-\\d{4}")) {
            throw new ValidacionException(
                    "El código debe tener el formato MEN-0000, TRI-0000 o ANU-0000.");
        }
        this.codigo = codigo;
        setSede(sede);
        setFechaInicio(fechaInicio);
        if (socio == null) {
            throw new ValidacionException("La membresía debe asociarse a un socio.");
        }
        this.socio = socio;
        this.estado = EstadoMembresia.PENDIENTE_PAGO;
    }

    public abstract double calcularCuota();

    public String getCodigo() { return codigo; }
    public String getSede() { return sede; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public EstadoMembresia getEstado() { return estado; }
    public Socio getSocio() { return socio; }

    public void setSede(String sede) throws ValidacionException {
        if (sede == null || !(sede.equals("Centro") || sede.equals("Norte") || sede.equals("Sur"))) {
            throw new ValidacionException("La sede debe ser Centro, Norte o Sur.");
        }
        this.sede = sede;
    }

    public void setFechaInicio(LocalDate fechaInicio) throws ValidacionException {
        if (fechaInicio == null) {
            throw new ValidacionException("La fecha de inicio no puede estar vacía.");
        }
        if (fechaInicio.isBefore(LocalDate.of(2024, 1, 1))
                || fechaInicio.isAfter(LocalDate.now().plusDays(30))) {
            throw new ValidacionException(
                    "La fecha de inicio debe estar entre 2024 y 30 días desde hoy.");
        }
        this.fechaInicio = fechaInicio;
    }

    public void setEstado(EstadoMembresia estado) {
        this.estado = estado;
    }
}