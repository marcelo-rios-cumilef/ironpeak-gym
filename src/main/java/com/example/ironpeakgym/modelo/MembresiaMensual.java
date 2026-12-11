package com.example.ironpeakgym.modelo;

import java.time.LocalDate;

public class MembresiaMensual extends Membresia {

    private int diasPorSemana;
    private boolean clasesGrupales;

    public MembresiaMensual(String codigo, String sede, LocalDate fechaInicio, Socio socio,
                            int diasPorSemana, boolean clasesGrupales)
            throws ValidacionException {
        super(codigo, sede, fechaInicio, socio);
        if (!codigo.startsWith("MEN-")) {
            throw new ValidacionException("El código de una membresía mensual debe empezar con MEN-.");
        }
        setDiasPorSemana(diasPorSemana);
        this.clasesGrupales = clasesGrupales;
    }

    public int getDiasPorSemana() { return diasPorSemana; }
    public boolean isClasesGrupales() { return clasesGrupales; }

    public void setDiasPorSemana(int diasPorSemana) throws ValidacionException {
        if (diasPorSemana < 2 || diasPorSemana > 7) {
            throw new ValidacionException("Los días por semana deben estar entre 2 y 7.");
        }
        this.diasPorSemana = diasPorSemana;
    }

    public void setClasesGrupales(boolean clasesGrupales) {
        this.clasesGrupales = clasesGrupales;
    }

    @Override
    public double calcularCuota() {
        double cuota = 30000;
        if (clasesGrupales) {
            cuota += 8000;
        }
        return cuota;
    }
}
