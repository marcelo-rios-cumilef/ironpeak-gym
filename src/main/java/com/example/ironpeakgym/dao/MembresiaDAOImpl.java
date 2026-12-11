package com.example.ironpeakgym.dao;

import com.example.ironpeakgym.modelo.*;
import com.example.ironpeakgym.util.ConexionBD;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MembresiaDAOImpl implements MembresiaDAO {

    @Override
    public boolean guardar(Membresia m) throws SQLException {
        String sql = """
            INSERT INTO membresia (
                codigo, rut_socio, tipo_membresia, sede, fecha_inicio, estado,
                dias_por_semana, clases_grupales, evaluaciones_fisicas, tipo_entrenador,
                congelaciones_permitidas, turno
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getCodigo());
            ps.setString(2, m.getSocio().getRut());
            ps.setString(4, m.getSede());
            ps.setDate(5, Date.valueOf(m.getFechaInicio()));
            ps.setString(6, m.getEstado().name());
            asignarParametrosSubtipo(ps, m);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Membresia m) throws SQLException {
        String sql = """
            UPDATE membresia SET
                rut_socio = ?, tipo_membresia = ?, sede = ?, fecha_inicio = ?, estado = ?,
                dias_por_semana = ?, clases_grupales = ?, evaluaciones_fisicas = ?,
                tipo_entrenador = ?, congelaciones_permitidas = ?, turno = ?
            WHERE codigo = ?
            """;
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getSocio().getRut());
            ps.setString(3, m.getSede());
            ps.setDate(4, Date.valueOf(m.getFechaInicio()));
            ps.setString(5, m.getEstado().name());
            asignarParametrosSubtipoActualizar(ps, m);
            ps.setString(12, m.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM membresia WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Membresia> buscarPorCodigo(String codigo) throws SQLException, ValidacionException {
        String sql = """
            SELECT m.*, s.nombre_completo, s.telefono, s.correo
            FROM membresia m
            INNER JOIN socio s ON m.rut_socio = s.rut
            WHERE m.codigo = ?
            """;
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearMembresia(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Membresia> listarTodas() throws SQLException, ValidacionException {
        List<Membresia> lista = new ArrayList<>();
        String sql = """
            SELECT m.*, s.nombre_completo, s.telefono, s.correo
            FROM membresia m
            INNER JOIN socio s ON m.rut_socio = s.rut
            ORDER BY m.codigo
            """;
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearMembresia(rs));
            }
        }
        return lista;
    }

    private void asignarParametrosSubtipo(PreparedStatement ps, Membresia m) throws SQLException {
        for (int i = 7; i <= 12; i++) ps.setObject(i, null);

        if (m instanceof MembresiaMensual mm) {
            ps.setString(3, "MENSUAL");
            ps.setInt(7, mm.getDiasPorSemana());
            ps.setBoolean(8, mm.isClasesGrupales());
        } else if (m instanceof MembresiaTrimestral mt) {
            ps.setString(3, "TRIMESTRAL");
            ps.setInt(9, mt.getEvaluacionesFisicas());
            ps.setString(10, mt.getTipoEntrenador());
        } else if (m instanceof MembresiaAnual ma) {
            ps.setString(3, "ANUAL");
            ps.setInt(11, ma.getCongelacionesPermitidas());
            ps.setString(12, ma.getTurno());
        }
    }

    private void asignarParametrosSubtipoActualizar(PreparedStatement ps, Membresia m) throws SQLException {
        for (int i = 6; i <= 11; i++) ps.setObject(i, null);

        if (m instanceof MembresiaMensual mm) {
            ps.setString(2, "MENSUAL");
            ps.setInt(6, mm.getDiasPorSemana());
            ps.setBoolean(7, mm.isClasesGrupales());
        } else if (m instanceof MembresiaTrimestral mt) {
            ps.setString(2, "TRIMESTRAL");
            ps.setInt(8, mt.getEvaluacionesFisicas());
            ps.setString(9, mt.getTipoEntrenador());
        } else if (m instanceof MembresiaAnual ma) {
            ps.setString(2, "ANUAL");
            ps.setInt(10, ma.getCongelacionesPermitidas());
            ps.setString(11, ma.getTurno());
        }
    }

    private Membresia mapearMembresia(ResultSet rs) throws SQLException, ValidacionException {
        Socio socio = new Socio(
                rs.getString("rut_socio"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo")
        );

        String codigo = rs.getString("codigo");
        String sede = rs.getString("sede");
        LocalDate fechaInicio = rs.getDate("fecha_inicio").toLocalDate();
        EstadoMembresia estado = EstadoMembresia.valueOf(rs.getString("estado"));
        String tipo = rs.getString("tipo_membresia");

        Membresia m = switch (tipo) {
            case "MENSUAL" -> new MembresiaMensual(
                    codigo, sede, fechaInicio, socio,
                    rs.getInt("dias_por_semana"),
                    rs.getBoolean("clases_grupales")
            );
            case "TRIMESTRAL" -> new MembresiaTrimestral(
                    codigo, sede, fechaInicio, socio,
                    rs.getInt("evaluaciones_fisicas"),
                    rs.getString("tipo_entrenador")
            );
            case "ANUAL" -> new MembresiaAnual(
                    codigo, sede, fechaInicio, socio,
                    rs.getInt("congelaciones_permitidas"),
                    rs.getString("turno")
            );
            default -> throw new ValidacionException("Tipo de membresía desconocido en BD: " + tipo);
        };

        m.setEstado(estado);
        return m;
    }
}

