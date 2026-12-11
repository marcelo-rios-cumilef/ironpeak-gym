package com.example.ironpeakgym.dao;

import com.example.ironpeakgym.modelo.Membresia;
import com.example.ironpeakgym.modelo.ValidacionException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface MembresiaDAO {
    boolean guardar(Membresia membresia) throws SQLException;
    boolean actualizar(Membresia membresia) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
    Optional<Membresia> buscarPorCodigo(String codigo) throws SQLException, ValidacionException;
    List<Membresia> listarTodas() throws SQLException, ValidacionException;
}
