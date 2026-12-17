package cl.cinelab.controller;

import cl.cinelab.exception.CineLabException;
import cl.cinelab.model.EquipoAudiovisual;
import cl.cinelab.model.enums.EstadoEquipo;
import cl.cinelab.repository.InventarioRepository;
import cl.cinelab.util.Alertas;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/** Vista principal: tabla, busqueda en tiempo real y acciones. Solo habla con el Repository. */
public class PrincipalController {

    private static final String TODOS = "Todos los estados";

    @FXML private TextField txtBusqueda;
    @FXML private ComboBox<Object> cmbFiltroEstado;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnFicha;
    @FXML private Label lblResumen;
    @FXML private TableView<EquipoAudiovisual> tablaEquipos;
    @FXML private TableColumn<EquipoAudiovisual, String> colCodigo;
    @FXML private TableColumn<EquipoAudiovisual, String> colTipo;
    @FXML private TableColumn<EquipoAudiovisual, String> colEquipo;
    @FXML private TableColumn<EquipoAudiovisual, String> colCliente;
    @FXML private TableColumn<EquipoAudiovisual, String> colEstado;
    @FXML private TableColumn<EquipoAudiovisual, Integer> colCosto;

    private final ObservableList<EquipoAudiovisual> datosTabla = FXCollections.observableArrayList();
    private final NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
    private InventarioRepository repositorio;

    /** Estado inicial de la vista: columnas, filtros y botones. */
    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoEquipo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo().getEtiqueta()));
        colEquipo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMarca() + " " + d.getValue().getModelo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        // Polimorfismo visible: cada subclase calcula su propio costo.
        colCosto.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().calcularCostoArriendo()));
        colCosto.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Integer costo, boolean vacio) {
                super.updateItem(costo, vacio);
                setText(vacio || costo == null ? null : "$ " + formatoPesos.format(costo));
                setStyle("-fx-alignment: CENTER-RIGHT;");
            }
        });
        colEstado.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean vacio) {
                super.updateItem(estado, vacio);
                getStyleClass().removeIf(s -> s.startsWith("estado-"));
                if (vacio || estado == null) {
                    setText(null);
                } else {
                    setText(estado);
                    getStyleClass().add("estado-" + estado.toLowerCase(Locale.ROOT).replace(' ', '-'));
                }
            }
        });

        tablaEquipos.setItems(datosTabla);
        tablaEquipos.setPlaceholder(new Label("No hay equipos que coincidan con la busqueda."));

        cmbFiltroEstado.getItems().add(TODOS);
        cmbFiltroEstado.getItems().addAll((Object[]) EstadoEquipo.values());
        cmbFiltroEstado.getSelectionModel().selectFirst();

        // Busqueda en tiempo real: sin boton de confirmacion.
        txtBusqueda.textProperty().addListener((obs, antes, ahora) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, antes, ahora) -> aplicarFiltros());

        var sinSeleccion = tablaEquipos.getSelectionModel().selectedItemProperty().isNull();
        btnEditar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
        btnAvanzar.disableProperty().bind(sinSeleccion);
        btnFicha.disableProperty().bind(sinSeleccion);

        tablaEquipos.setOnMouseClicked(ev -> {
            if (ev.getClickCount() == 2 && tablaEquipos.getSelectionModel().getSelectedItem() != null) {
                onEditar();
            }
        });
    }

    /** Recibe el Repository desde MainApp y carga los datos de la BD. */
    public void setRepositorio(InventarioRepository repositorio) {
        this.repositorio = repositorio;
        try {
            repositorio.cargar();
        } catch (CineLabException ex) {
            Alertas.error("No se pudo cargar el inventario", ex.getMessage());
        }
        aplicarFiltros();
    }

    // ------------------------------------------------------------------ acciones

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        EquipoAudiovisual seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void onEliminar() {
        EquipoAudiovisual seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        boolean acepta = Alertas.confirmar("Eliminar equipo",
                "Se eliminara definitivamente el equipo " + seleccionado + ".\nEsta accion no se puede deshacer. "
                        + "Desea continuar?");
        if (!acepta) {
            return;
        }
        try {
            repositorio.eliminar(seleccionado.getCodigoEquipo());
            aplicarFiltros();
        } catch (CineLabException ex) {
            Alertas.error("No se pudo eliminar", ex.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        EquipoAudiovisual seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        try {
            repositorio.avanzarEstado(seleccionado.getCodigoEquipo());
            aplicarFiltros();
        } catch (CineLabException ex) {
            Alertas.error("No se pudo cambiar el estado", ex.getMessage());
        }
    }

    @FXML
    private void onFicha() {
        EquipoAudiovisual seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            // Polimorfismo via interfaz VerificableTecnico: cada subclase genera su propia ficha.
            Alertas.info("Ficha tecnica " + seleccionado.getCodigoEquipo(), seleccionado.generarFichaVerificacion());
        }
    }

    // ------------------------------------------------------------------ apoyo

    private void abrirFormulario(EquipoAudiovisual equipo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/formulario_equipo.fxml"));
            Parent raiz = loader.load();
            FormularioEquipoController controlador = loader.getController();
            controlador.inicializar(repositorio, equipo); // transferencia de datos entre controladores

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaEquipos.getScene().getWindow());
            ventana.setTitle(equipo == null ? "Nuevo equipo" : "Editar equipo " + equipo.getCodigoEquipo());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource("/css/cinelab.css").toExternalForm());
            ventana.setScene(escena);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                aplicarFiltros();
            }
        } catch (IOException ex) {
            Alertas.error("No se pudo abrir el formulario", ex.getMessage());
        }
    }

    private void aplicarFiltros() {
        if (repositorio == null) {
            return;
        }
        Object filtro = cmbFiltroEstado.getValue();
        EstadoEquipo estado = filtro instanceof EstadoEquipo e ? e : null;
        EquipoAudiovisual seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();

        List<EquipoAudiovisual> resultado = repositorio.buscar(txtBusqueda.getText(), estado);
        datosTabla.setAll(resultado);

        if (seleccionado != null) {
            resultado.stream()
                    .filter(e -> e.getCodigoEquipo().equals(seleccionado.getCodigoEquipo()))
                    .findFirst()
                    .ifPresent(e -> tablaEquipos.getSelectionModel().select(e));
        }
        lblResumen.setText(resultado.size() + " equipo(s) mostrados de " + repositorio.getEquipos().size()
                + "   |   Total arriendos listados: $ "
                + formatoPesos.format(repositorio.calcularTotalArriendos(resultado)));
    }
}
