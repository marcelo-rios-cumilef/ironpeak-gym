package com.example.ironpeakgym.dao;

import com.example.ironpeakgym.modelo.Socio;
import com.example.ironpeakgym.modelo.ValidacionException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface SocioDAO {
    boolean guardar(Socio socio) throws SQLException;
    boolean actualizar(Socio socio) throws SQLException;
    Optional<Socio> buscarPorRut(String rut) throws SQLException, ValidacionException;
    List<Socio> listarTodos() throws SQLException, ValidacionException;
}

