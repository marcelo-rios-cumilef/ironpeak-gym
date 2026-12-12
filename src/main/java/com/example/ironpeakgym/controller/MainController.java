package com.example.ironpeakgym.controller;

import com.example.ironpeakgym.dao.MembresiaDAOImpl;
import com.example.ironpeakgym.dao.SocioDAOImpl;
import com.example.ironpeakgym.modelo.Congelable;
import com.example.ironpeakgym.modelo.Membresia;
import com.example.ironpeakgym.modelo.ValidacionException;
import com.example.ironpeakgym.repository.GimnasioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Membresia> tablaMembresias;
    @FXML private TableColumn<Membresia, String> colCodigo;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, String> colRut;
    @FXML private TableColumn<Membresia, String> colNombre;
    @FXML private TableColumn<Membresia, String> colSede;
    @FXML private TableColumn<Membresia, String> colFecha;
    @FXML private TableColumn<Membresia, String> colEstado;
    @FXML private TableColumn<Membresia, String> colCuota;
    @FXML private TableColumn<Membresia, String> colCongelables;
    @FXML private Label lblTotalRegistros;
    @FXML private Label lblTotalRecaudacion;

    private final GimnasioRepository repository;
    private final ObservableList<Membresia> masterData = FXCollections.observableArrayList();
    private FilteredList<Membresia> filteredData;

    public MainController() {
        this.repository = new GimnasioRepository(new MembresiaDAOImpl(), new SocioDAOImpl());
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltroEnTiempoReal();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoMembresia()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().getNombreCompleto()));
        colSede.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSede()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaInicio().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().name()));
        colCuota.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().calcularCuota())));
        colCongelables.setCellValueFactory(c -> {
            if (c.getValue() instanceof Congelable cong) {
                return new SimpleStringProperty(cong.obtenerDiasCongelables() + " días");
            }
            return new SimpleStringProperty("No aplica");
        });
    }

    private void configurarFiltroEnTiempoReal() {
        filteredData = new FilteredList<>(masterData, p -> true);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> {
            String filtro = (nuevo == null) ? "" : nuevo.trim().toLowerCase();
            filteredData.setPredicate(m -> {
                if (filtro.isEmpty()) return true;
                return m.getCodigo().toLowerCase().contains(filtro)
                        || m.getSocio().getRut().toLowerCase().contains(filtro)
                        || m.getSocio().getNombreCompleto().toLowerCase().contains(filtro)
                        || m.getSede().toLowerCase().contains(filtro)
                        || m.getTipoMembresia().toLowerCase().contains(filtro);
            });
            actualizarTotales();
        });
        tablaMembresias.setItems(filteredData);
    }

    public void cargarDatosDesdeBD() {
        try {
            masterData.setAll(repository.obtenerTodasLasMembresias());
            actualizarTotales();
        } catch (SQLException | ValidacionException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Carga", e.getMessage());
        }
    }

    private void actualizarTotales() {
        int cantidad = filteredData.size();
        double suma = filteredData.stream().mapToDouble(Membresia::calcularCuota).sum();
        lblTotalRegistros.setText("Total membresías: " + cantidad);
        lblTotalRecaudacion.setText(String.format("Total cuotas: $%,.0f", suma));
    }

    @FXML
    private void onNuevaMembresia() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarMembresia() {
        Membresia seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Selecciona una membresía de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarMembresia() {
        Membresia seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Selecciona una membresía de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar la membresía " + seleccionada.getCodigo() + "?");
        confirm.setContentText("Esta acción eliminará el registro de la base de datos.");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                repository.eliminarMembresia(seleccionada.getCodigo());
                cargarDatosDesdeBD();
            } catch (SQLException | ValidacionException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(Membresia membresiaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/ironpeakgym/FormularioView.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioController ctrl = loader.getController();
            ctrl.inicializarDatos(repository, membresiaEditar);

            Stage stage = new Stage();
            stage.setTitle(membresiaEditar == null ? "Nueva Membresía" : "Editar Membresía");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            cargarDatosDesdeBD();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista",
                    "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

