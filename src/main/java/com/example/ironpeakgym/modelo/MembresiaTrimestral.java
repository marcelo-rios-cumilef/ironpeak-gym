package com.example.ironpeakgym.modelo;

import java.time.LocalDate;

public class MembresiaTrimestral extends Membresia implements Congelable {

    private int evaluacionesFisicas;
    private String tipoEntrenador;

    public MembresiaTrimestral(String codigo, String sede, LocalDate fechaInicio, Socio socio,
                               int evaluacionesFisicas, String tipoEntrenador)
            throws ValidacionException {
        super(codigo, sede, fechaInicio, socio);
        if (!codigo.startsWith("TRI-")) {
            throw new ValidacionException("El código de una membresía trimestral debe empezar con TRI-.");
        }
        setEvaluacionesFisicas(evaluacionesFisicas);
        setTipoEntrenador(tipoEntrenador);
    }

    public int getEvaluacionesFisicas() { return evaluacionesFisicas; }
    public String getTipoEntrenador() { return tipoEntrenador; }

    public void setEvaluacionesFisicas(int evaluacionesFisicas) throws ValidacionException {
        if (evaluacionesFisicas < 1 || evaluacionesFisicas > 3) {
            throw new ValidacionException("Las evaluaciones físicas deben estar entre 1 y 3.");
        }
        this.evaluacionesFisicas = evaluacionesFisicas;
    }

    public void setTipoEntrenador(String tipoEntrenador) throws ValidacionException {
        if (tipoEntrenador == null
                || !(tipoEntrenador.equals("Grupal") || tipoEntrenador.equals("Personalizado"))) {
            throw new ValidacionException("El tipo de entrenador debe ser Grupal o Personalizado.");
        }
        this.tipoEntrenador = tipoEntrenador;
    }

    @Override
    public double calcularCuota() {
        double cuota = 80000 + 10000 * evaluacionesFisicas;
        if (tipoEntrenador.equals("Personalizado")) {
            cuota += 20000;
        }
        return cuota;
    }

    @Override
    public int obtenerDiasCongelables() {
        return 15;
    }
}
