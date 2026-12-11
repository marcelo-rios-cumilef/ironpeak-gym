package com.example.ironpeakgym.repository;

import com.example.ironpeakgym.dao.MembresiaDAO;
import com.example.ironpeakgym.dao.SocioDAO;
import com.example.ironpeakgym.modelo.Membresia;
import com.example.ironpeakgym.modelo.Socio;
import com.example.ironpeakgym.modelo.ValidacionException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class GimnasioRepository {
    private final MembresiaDAO membresiaDAO;
    private final SocioDAO socioDAO;

    public GimnasioRepository(MembresiaDAO membresiaDAO, SocioDAO socioDAO) {
        this.membresiaDAO = membresiaDAO;
        this.socioDAO = socioDAO;
    }

    public void registrarMembresiaConSocio(Membresia membresia, boolean esSocioNuevo)
            throws SQLException, ValidacionException {
        if (membresiaDAO.buscarPorCodigo(membresia.getCodigo()).isPresent()) {
            throw new ValidacionException("Ya existe una membresía con el código " + membresia.getCodigo());
        }

        Socio socio = membresia.getSocio();
        Optional<Socio> socioExistente = socioDAO.buscarPorRut(socio.getRut());

        if (esSocioNuevo && socioExistente.isPresent()) {
            throw new ValidacionException("El socio con RUT " + socio.getRut() + " ya se encuentra registrado.");
        }
        if (!esSocioNuevo && socioExistente.isEmpty()) {
            throw new ValidacionException("No existe un socio registrado con el RUT " + socio.getRut());
        }

        if (esSocioNuevo) {
            socioDAO.guardar(socio);
        }
        membresiaDAO.guardar(membresia);
    }

    public void actualizarMembresia(Membresia membresia) throws SQLException, ValidacionException {
        if (!membresiaDAO.actualizar(membresia)) {
            throw new ValidacionException("No se pudo actualizar la membresía " + membresia.getCodigo());
        }
    }

    public void eliminarMembresia(String codigo) throws SQLException, ValidacionException {
        if (!membresiaDAO.eliminar(codigo)) {
            throw new ValidacionException("No se encontró la membresía " + codigo + " para eliminar.");
        }
    }

    public List<Membresia> obtenerTodasLasMembresias() throws SQLException, ValidacionException {
        return membresiaDAO.listarTodas();
    }

    public List<Socio> obtenerTodosLosSocios() throws SQLException, ValidacionException {
        return socioDAO.listarTodos();
    }
}
