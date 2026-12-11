package com.example.ironpeakgym.modelo;

import java.util.ArrayList;
import java.util.List;

public class Socio {

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;
    private List<Membresia> membresias;

    public Socio(String rut, String nombreCompleto, String telefono, String correo)
            throws ValidacionException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
        this.membresias = new ArrayList<>();
    }

    public String getRut() { return rut; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public List<Membresia> getMembresias() { return membresias; }

    public void setRut(String rut) throws ValidacionException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("El RUT no puede estar vacío.");
        }
        this.rut = rut.trim();
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new ValidacionException("El nombre no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.matches("\\d{9}")) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.contains("@")) {
            throw new ValidacionException("El correo debe contener un '@'.");
        }
        this.correo = correo.trim();
    }

    public void agregarMembresia(Membresia membresia) {
        membresias.add(membresia);
    }
}
