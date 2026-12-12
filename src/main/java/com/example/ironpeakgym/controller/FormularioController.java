package com.example.ironpeakgym.controller;

import com.example.ironpeakgym.modelo.*;
import com.example.ironpeakgym.repository.GimnasioRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;

public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private RadioButton rbSocioNuevo;
    @FXML private RadioButton rbSocioExistente;
    @FXML private ComboBox<Socio> cbSociosExistentes;
    @FXML private GridPane gridSocioNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    @FXML private ComboBox<String> cbTipoMembresia;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbSede;
    @FXML private DatePicker dpFechaInicio;
    @FXML private Label lblEstado;
    @FXML private ComboBox<EstadoMembresia> cbEstado;

    @FXML private GridPane paneMensual;
    @FXML private Spinner<Integer> spDiasSemana;
    @FXML private CheckBox chkClasesGrupales;

    @FXML private GridPane paneTrimestral;
    @FXML private Spinner<Integer> spEvaluaciones;
    @FXML private ComboBox<String> cbEntrenador;

    @FXML private GridPane paneAnual;
    @FXML private Spinner<Integer> spCongelaciones;
    @FXML private ComboBox<String> cbTurno;

    private GimnasioRepository repository;
    private Membresia membresiaEnEdicion;

    @FXML
    public void initialize() {
        ToggleGroup grupoSocio = new ToggleGroup();
        rbSocioNuevo.setToggleGroup(grupoSocio);
        rbSocioExistente.setToggleGroup(grupoSocio);

        grupoSocio.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            boolean esNuevo = rbSocioNuevo.isSelected();
            gridSocioNuevo.setVisible(esNuevo);
            gridSocioNuevo.setManaged(esNuevo);
            cbSociosExistentes.setVisible(!esNuevo);
            cbSociosExistentes.setManaged(!esNuevo);
        });

        cbTipoMembresia.setItems(FXCollections.observableArrayList("Mensual", "Trimestral", "Anual"));
        cbTipoMembresia.setValue("Mensual");
        cbTipoMembresia.valueProperty().addListener((obs, oldVal, newVal) -> actualizarPanelTipo(newVal));

        cbSede.setItems(FXCollections.observableArrayList("Centro", "Norte", "Sur"));
        cbSede.setValue("Centro");
        dpFechaInicio.setValue(LocalDate.now());
        cbEstado.setItems(FXCollections.observableArrayList(EstadoMembresia.values()));

        spDiasSemana.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2, 7, 3));
        spEvaluaciones.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 3, 1));
        cbEntrenador.setItems(FXCollections.observableArrayList("General", "Personalizado"));
        cbEntrenador.setValue("General");

        spCongelaciones.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 3, 1));
        cbTurno.setItems(FXCollections.observableArrayList("Mañana", "Tarde", "Libre"));
        cbTurno.setValue("Libre");
    }

    public void inicializarDatos(GimnasioRepository repository, Membresia membresiaEditar) {
        this.repository = repository;
        this.membresiaEnEdicion = membresiaEditar;

        try {
            cbSociosExistentes.setItems(FXCollections.observableArrayList(repository.obtenerTodosLosSocios()));
        } catch (SQLException | ValidacionException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar los socios: " + e.getMessage());
        }

        if (membresiaEditar != null) {
            cargarModoEdicion(membresiaEditar);
        }
    }

    private void cargarModoEdicion(Membresia m) {
        lblTituloFormulario.setText("Editar Membresía: " + m.getCodigo());

        rbSocioExistente.setSelected(true);
        rbSocioNuevo.setDisable(true);
        rbSocioExistente.setDisable(true);
        cbSociosExistentes.setDisable(true);
        for (Socio s : cbSociosExistentes.getItems()) {
            if (s.getRut().equals(m.getSocio().getRut())) {
                cbSociosExistentes.setValue(s);
                break;
            }
        }

        txtCodigo.setText(m.getCodigo());
        txtCodigo.setDisable(true);
        cbTipoMembresia.setValue(m.getTipoMembresia());
        cbTipoMembresia.setDisable(true);
        cbSede.setValue(m.getSede());
        dpFechaInicio.setValue(m.getFechaInicio());

        lblEstado.setVisible(true);
        lblEstado.setManaged(true);
        cbEstado.setVisible(true);
        cbEstado.setManaged(true);
        cbEstado.setValue(m.getEstado());

        if (m instanceof MembresiaMensual mm) {
            spDiasSemana.getValueFactory().setValue(mm.getDiasPorSemana());
            chkClasesGrupales.setSelected(mm.isClasesGrupales());
        } else if (m instanceof MembresiaTrimestral mt) {
            spEvaluaciones.getValueFactory().setValue(mt.getEvaluacionesFisicas());
            cbEntrenador.setValue(mt.getTipoEntrenador());
        } else if (m instanceof MembresiaAnual ma) {
            spCongelaciones.getValueFactory().setValue(ma.getCongelacionesPermitidas());
            cbTurno.setValue(ma.getTurno());
        }
    }

    private void actualizarPanelTipo(String tipo) {
        boolean esMensual = "Mensual".equals(tipo);
        boolean esTrimestral = "Trimestral".equals(tipo);
        boolean esAnual = "Anual".equals(tipo);

        paneMensual.setVisible(esMensual);
        paneMensual.setManaged(esMensual);
        paneTrimestral.setVisible(esTrimestral);
        paneTrimestral.setManaged(esTrimestral);
        paneAnual.setVisible(esAnual);
        paneAnual.setManaged(esAnual);
    }

    @FXML
    private void onGuardar() {
        try {
            boolean esSocioNuevo = rbSocioNuevo.isSelected() && membresiaEnEdicion == null;
            Socio socio;

            if (esSocioNuevo) {
                socio = new Socio(
                        txtRut.getText(),
                        txtNombre.getText(),
                        txtTelefono.getText(),
                        txtCorreo.getText()
                );
            } else {
                socio = cbSociosExistentes.getValue();
                if (socio == null) {
                    throw new ValidacionException("Debes seleccionar un socio existente.");
                }
            }

            String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
            String sede = cbSede.getValue();
            LocalDate fecha = dpFechaInicio.getValue();
            String tipo = cbTipoMembresia.getValue();

            Membresia membresia = switch (tipo) {
                case "Mensual" -> new MembresiaMensual(
                        codigo, sede, fecha, socio,
                        spDiasSemana.getValue(),
                        chkClasesGrupales.isSelected()
                );
                case "Trimestral" -> new MembresiaTrimestral(
                        codigo, sede, fecha, socio,
                        spEvaluaciones.getValue(),
                        cbEntrenador.getValue()
                );
                case "Anual" -> new MembresiaAnual(
                        codigo, sede, fecha, socio,
                        spCongelaciones.getValue(),
                        cbTurno.getValue()
                );
                default -> throw new ValidacionException("Tipo de membresía inválido.");
            };

            if (membresiaEnEdicion != null) {
                membresia.setEstado(cbEstado.getValue());
                repository.actualizarMembresia(membresia);
            } else {
                repository.registrarMembresiaConSocio(membresia, esSocioNuevo);
            }

            cerrarVentana();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Datos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
