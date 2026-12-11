package com.example.ironpeakgym.dao;

import com.example.ironpeakgym.modelo.Socio;
import com.example.ironpeakgym.modelo.ValidacionException;
import com.example.ironpeakgym.util.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SocioDAOImpl implements SocioDAO {

    @Override
    public boolean guardar(Socio socio) throws SQLException {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            ps.setString(4, socio.getCorreo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Socio socio) throws SQLException {
        String sql = "UPDATE socio SET nombre_completo = ?, telefono = ?, correo = ? WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, socio.getNombreCompleto());
            ps.setString(2, socio.getTelefono());
            ps.setString(3, socio.getCorreo());
            ps.setString(4, socio.getRut());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Socio> buscarPorRut(String rut) throws SQLException, ValidacionException {
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM socio WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearSocio(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Socio> listarTodos() throws SQLException, ValidacionException {
        List<Socio> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM socio ORDER BY nombre_completo";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearSocio(rs));
            }
        }
        return lista;
    }

    private Socio mapearSocio(ResultSet rs) throws SQLException, ValidacionException {
        return new Socio(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo")
        );
    }
}

