package cl.cinelab.controller;

import cl.cinelab.exception.CineLabException;
import cl.cinelab.exception.ValidacionException;
import cl.cinelab.model.CamaraCine;
import cl.cinelab.model.ClienteProductora;
import cl.cinelab.model.EquipoAudiovisual;
import cl.cinelab.model.MicrofonoProfesional;
import cl.cinelab.model.PanelIluminacion;
import cl.cinelab.model.enums.EstadoEquipo;
import cl.cinelab.model.enums.PatronPolar;
import cl.cinelab.model.enums.ResolucionGrabacion;
import cl.cinelab.model.enums.TemperaturaColor;
import cl.cinelab.model.enums.TipoConexion;
import cl.cinelab.model.enums.TipoEquipo;
import cl.cinelab.repository.InventarioRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/** Formulario modal para registrar o editar un equipo. Recibe sus datos desde PrincipalController. */
public class FormularioEquipoController {

    @FXML private Label lblTitulo;
    @FXML private Label lblError;
    @FXML private ComboBox<TipoEquipo> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtDias;
    @FXML private TextField txtValor;
    @FXML private ComboBox<EstadoEquipo> cmbEstado;
    @FXML private ComboBox<ClienteProductora> cmbCliente;
    @FXML private VBox boxCamara;
    @FXML private ComboBox<ResolucionGrabacion> cmbResolucion;
    @FXML private CheckBox chkLenteKit;
    @FXML private VBox boxMicrofono;
    @FXML private ComboBox<PatronPolar> cmbPatron;
    @FXML private ComboBox<TipoConexion> cmbConexion;
    @FXML private VBox boxPanel;
    @FXML private TextField txtPotencia;
    @FXML private ComboBox<TemperaturaColor> cmbTemperatura;

    private InventarioRepository repositorio;
    private EquipoAudiovisual original;
    private boolean guardado;

    /** Configura el estado inicial del formulario. */
    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoEquipo.values()));
        cmbResolucion.setItems(FXCollections.observableArrayList(ResolucionGrabacion.values()));
        cmbPatron.setItems(FXCollections.observableArrayList(PatronPolar.values()));
        cmbConexion.setItems(FXCollections.observableArrayList(TipoConexion.values()));
        cmbTemperatura.setItems(FXCollections.observableArrayList(TemperaturaColor.values()));
        lblError.setText("");

        cmbTipo.valueProperty().addListener((obs, antes, ahora) -> actualizarCamposPorTipo(ahora));
        actualizarCamposPorTipo(null);
    }

    /**
     * Recibe el Repository y el equipo a editar (null = registrar uno nuevo).
     * Es el punto de transferencia de datos entre el controlador principal y este.
     */
    public void inicializar(InventarioRepository repositorio, EquipoAudiovisual equipo) {
        this.repositorio = repositorio;
        this.original = equipo;
        cargarClientes(null);

        if (equipo == null) {
            lblTitulo.setText("Nuevo equipo");
            cmbEstado.setItems(FXCollections.observableArrayList(EstadoEquipo.DISPONIBLE));
            cmbEstado.getSelectionModel().selectFirst();
            cmbEstado.setDisable(true); // todo equipo inicia en Disponible
        } else {
            lblTitulo.setText("Editar equipo " + equipo.getCodigoEquipo());
            cmbTipo.setValue(equipo.getTipo());
            cmbTipo.setDisable(true);
            txtCodigo.setText(equipo.getCodigoEquipo());
            txtCodigo.setDisable(true); // el codigo no se edita (C5)
            txtMarca.setText(equipo.getMarca());
            txtModelo.setText(equipo.getModelo());
            txtDias.setText(String.valueOf(equipo.getDiasArriendo()));
            txtValor.setText(String.valueOf(equipo.getValorBaseDiario()));

            // Solo puede quedarse igual o avanzar un paso (C6).
            EstadoEquipo actual = equipo.getEstado();
            cmbEstado.setItems(FXCollections.observableArrayList(actual));
            if (actual.siguiente() != null) {
                cmbEstado.getItems().add(actual.siguiente());
            }
            cmbEstado.setValue(actual);
            cargarClientes(equipo.getCliente().getIdCliente());

            if (equipo instanceof CamaraCine c) {
                cmbResolucion.setValue(c.getResolucionGrabacion());
                chkLenteKit.setSelected(c.isIncluyeLenteKit());
            } else if (equipo instanceof MicrofonoProfesional m) {
                cmbPatron.setValue(m.getPatronPolar());
                cmbConexion.setValue(m.getTipoConexion());
            } else if (equipo instanceof PanelIluminacion p) {
                txtPotencia.setText(String.valueOf(p.getPotenciaWatts()));
                cmbTemperatura.setValue(p.getTemperaturaColor());
            }
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    // ------------------------------------------------------------------ acciones

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            EquipoAudiovisual equipo = construirEquipo();
            if (original == null) {
                repositorio.agregar(equipo);
            } else {
                repositorio.actualizar(equipo);
            }
            guardado = true;
            cerrar();
        } catch (CineLabException ex) {
            lblError.setText(ex.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    @FXML
    private void onNuevoCliente() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nuevo cliente");
        dialogo.setHeaderText("Registrar cliente / productora");
        dialogo.initOwner(cmbCliente.getScene().getWindow());
        dialogo.getDialogPane().getStylesheets().addAll(cmbCliente.getScene().getStylesheets());
        ButtonType guardar = new ButtonType("Guardar", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(guardar, ButtonType.CANCEL);

        TextField rut = new TextField();
        rut.setPromptText("12345678-9");
        TextField nombre = new TextField();
        TextField telefono = new TextField();
        telefono.setPromptText("9 digitos");
        Label error = new Label();
        error.getStyleClass().add("error");
        error.setWrapText(true);
        error.setMaxWidth(320);

        GridPane grilla = new GridPane();
        grilla.setHgap(10);
        grilla.setVgap(10);
        grilla.addRow(0, new Label("RUT"), rut);
        grilla.addRow(1, new Label("Nombre / razon social"), nombre);
        grilla.addRow(2, new Label("Telefono"), telefono);
        grilla.add(error, 0, 3, 2, 1);
        dialogo.getDialogPane().setContent(grilla);

        Node botonGuardar = dialogo.getDialogPane().lookupButton(guardar);
        botonGuardar.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                ClienteProductora nuevo = repositorio.registrarCliente(rut.getText(), nombre.getText(),
                        telefono.getText());
                cargarClientes(nuevo.getIdCliente());
            } catch (CineLabException ex) {
                error.setText(ex.getMessage());
                ev.consume(); // mantiene el dialogo abierto para corregir
            }
        });
        dialogo.showAndWait();
    }

    // ------------------------------------------------------------------ apoyo

    /** RF6: solo se habilitan los campos propios del tipo elegido. */
    private void actualizarCamposPorTipo(TipoEquipo tipo) {
        boxCamara.setDisable(tipo != TipoEquipo.CAMARA);
        boxMicrofono.setDisable(tipo != TipoEquipo.MICROFONO);
        boxPanel.setDisable(tipo != TipoEquipo.PANEL);

        if (original == null && tipo != null) {
            String texto = txtCodigo.getText();
            if (texto == null || texto.isBlank() || texto.matches("EQ-(CAM|MIC|ILU)-")) {
                txtCodigo.setText(tipo.getPrefijoCodigo());
            }
        }
    }

    private void cargarClientes(Integer idSeleccionado) {
        try {
            List<ClienteProductora> clientes = repositorio.listarClientes();
            cmbCliente.setItems(FXCollections.observableArrayList(clientes));
            if (idSeleccionado != null) {
                clientes.stream().filter(c -> c.getIdCliente() == idSeleccionado).findFirst()
                        .ifPresent(cmbCliente::setValue);
            }
        } catch (CineLabException ex) {
            lblError.setText(ex.getMessage());
        }
    }

    private EquipoAudiovisual construirEquipo() throws CineLabException {
        TipoEquipo tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de equipo.");
        }
        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int dias = leerEntero(txtDias, "Dias de arriendo");
        int valor = leerEntero(txtValor, "Valor base diario");
        EstadoEquipo estado = cmbEstado.getValue();
        ClienteProductora cliente = cmbCliente.getValue();

        return switch (tipo) {
            case CAMARA -> new CamaraCine(codigo, marca, modelo, dias, valor, estado, cliente,
                    cmbResolucion.getValue(), chkLenteKit.isSelected());
            case MICROFONO -> new MicrofonoProfesional(codigo, marca, modelo, dias, valor, estado, cliente,
                    cmbPatron.getValue(), cmbConexion.getValue());
            case PANEL -> new PanelIluminacion(codigo, marca, modelo, dias, valor, estado, cliente,
                    leerEntero(txtPotencia, "Potencia (watts)"), cmbTemperatura.getValue());
        };
    }

    private int leerEntero(TextField campo, String nombre) throws ValidacionException {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException ex) {
            throw new ValidacionException("El campo '" + nombre + "' debe ser un numero entero. Corrija el valor.");
        }
    }

    private void cerrar() {
        ((Stage) lblError.getScene().getWindow()).close();
    }
}
