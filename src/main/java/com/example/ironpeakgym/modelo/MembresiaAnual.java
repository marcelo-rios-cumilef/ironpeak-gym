package com.example.ironpeakgym.modelo;

import java.time.LocalDate;

public class MembresiaAnual extends Membresia implements Congelable {

    private int congelacionesPermitidas;
    private String turno;

    public MembresiaAnual(String codigo, String sede, LocalDate fechaInicio, Socio socio,
                          int congelacionesPermitidas, String turno)
            throws ValidacionException {
        super(codigo, sede, fechaInicio, socio);
        if (!codigo.startsWith("ANU-")) {
            throw new ValidacionException("El código de una membresía anual debe empezar con ANU-.");
        }
        setCongelacionesPermitidas(congelacionesPermitidas);
        setTurno(turno);
    }

    public int getCongelacionesPermitidas() { return congelacionesPermitidas; }
    public String getTurno() { return turno; }

    public void setCongelacionesPermitidas(int congelacionesPermitidas) throws ValidacionException {
        if (congelacionesPermitidas < 0 || congelacionesPermitidas > 3) {
            throw new ValidacionException("Las congelaciones permitidas deben estar entre 0 y 3.");
        }
        this.congelacionesPermitidas = congelacionesPermitidas;
    }

    public void setTurno(String turno) throws ValidacionException {
        if (turno == null
                || !(turno.equals("Mañana") || turno.equals("Tarde") || turno.equals("Libre"))) {
            throw new ValidacionException("El turno debe ser Mañana, Tarde o Libre.");
        }
        this.turno = turno;
    }

    @Override
    public double calcularCuota() {
        double cuota = 280000 + 12000 * congelacionesPermitidas;
        if (turno.equals("Mañana")) {
            cuota -= 25000;
        }
        return cuota;
    }

    @Override
    public int obtenerDiasCongelables() {
        return 30 * congelacionesPermitidas;
    }
}
