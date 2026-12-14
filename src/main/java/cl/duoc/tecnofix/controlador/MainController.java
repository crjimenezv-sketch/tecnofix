package cl.duoc.tecnofix.controlador;

import cl.duoc.tecnofix.excepciones.ValidacionException;
import cl.duoc.tecnofix.modelo.Dispositivo;
import cl.duoc.tecnofix.negocio.DispositivoRepository;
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
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Dispositivo> tablaDispositivos;
    @FXML private TableColumn<Dispositivo, String> colCodigo;
    @FXML private TableColumn<Dispositivo, String> colTipo;
    @FXML private TableColumn<Dispositivo, String> colEquipo;
    @FXML private TableColumn<Dispositivo, String> colDetalle;
    @FXML private TableColumn<Dispositivo, String> colCliente;
    @FXML private TableColumn<Dispositivo, String> colEstado;
    @FXML private TableColumn<Dispositivo, String> colTarifa;
    @FXML private Label lblTotalEquipos;
    @FXML private Label lblRecaudacionEstimada;

    private final DispositivoRepository repository = new DispositivoRepository();
    private final ObservableList<Dispositivo> listaDispositivos = FXCollections.observableArrayList();
    private FilteredList<Dispositivo> listaFiltrada;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltrosI3();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigoOrden()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoDispositivo()));
        colEquipo.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMarca() + " " + data.getValue().getModelo() + " (" + data.getValue().getAnioFabricacion() + ")"
        ));
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDetalleTecnico()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCliente().getNombreCompleto() + " [" + data.getValue().getCliente().getRut() + "]"
        ));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().getEtiqueta()));
        colTarifa.setCellValueFactory(data -> new SimpleStringProperty(
                String.format("$%,.0f", data.getValue().calcularCostoReparacion())
        ));
    }

    // Variante Interfaz I3: Búsqueda por texto combinada con filtro por tipo en tiempo real
    private void configurarFiltrosI3() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Notebook", "Smartphone"));
        cmbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaDispositivos, p -> true);
        tablaDispositivos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String textoBusqueda = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue() == null ? "Todos" : cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(dispositivo -> {
            boolean coincideTipo = "Todos".equalsIgnoreCase(tipoSeleccionado)
                    || dispositivo.getTipoDispositivo().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = textoBusqueda.isEmpty()
                    || dispositivo.getCodigoOrden().toLowerCase().contains(textoBusqueda)
                    || dispositivo.getCliente().getRut().toLowerCase().contains(textoBusqueda)
                    || dispositivo.getCliente().getNombreCompleto().toLowerCase().contains(textoBusqueda)
                    || dispositivo.getMarca().toLowerCase().contains(textoBusqueda)
                    || dispositivo.getModelo().toLowerCase().contains(textoBusqueda);

            return coincideTipo && coincideTexto;
        });

        actualizarResumen();
    }

    private void actualizarResumen() {
        int cantidad = listaFiltrada.size();
        double total = listaFiltrada.stream().mapToDouble(Dispositivo::calcularCostoReparacion).sum();
        lblTotalEquipos.setText("Equipos mostrados: " + cantidad);
        lblRecaudacionEstimada.setText(String.format("Total estimado: $%,.0f", total));
    }

    @FXML
    public void cargarDatosDesdeBD() {
        try {
            listaDispositivos.setAll(repository.obtenerTodos());
            aplicarFiltros();
        } catch (SQLException | ValidacionException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos Oracle",
                    "No se pudieron cargar los dispositivos desde Oracle SQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleNuevoDispositivo() {
        abrirModalFormulario(null);
    }

    @FXML
    private void handleEditarDispositivo() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un dispositivo de la tabla para editar.");
            return;
        }
        abrirModalFormulario(seleccionado);
    }

    @FXML
    private void handleAvanzarEstado() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un dispositivo para avanzar su estado.");
            return;
        }

        try {
            repository.avanzarEstadoDispositivo(seleccionado);
            tablaDispositivos.refresh();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado",
                    "La orden " + seleccionado.getCodigoOrden() + " avanzó a: " + seleccionado.getEstado().getEtiqueta());
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Flujo de Estados", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error Oracle SQL", "No se pudo actualizar el estado: " + e.getMessage());
        }
    }

    @FXML
    private void handleVerResumen() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un dispositivo para ver su ficha.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Ficha de Diagnóstico (DiagnosticoGenerable)",
                seleccionado.generarResumenOrden());
    }

    @FXML
    private void handleEliminarDispositivo() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un dispositivo para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar orden " + seleccionado.getCodigoOrden() + "?");
        confirmacion.setContentText("Equipo: " + seleccionado.getMarca() + " " + seleccionado.getModelo() +
                "\nCliente: " + seleccionado.getCliente().getNombreCompleto());

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarDispositivo(seleccionado.getCodigoOrden());
                cargarDatosDesdeBD();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error Oracle SQL", "No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroTipo.setValue("Todos");
    }

    private void abrirModalFormulario(Dispositivo dispositivoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/tecnofix/formulario-view.fxml"));
            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(dispositivoEditar == null ? "Registrar Nuevo Dispositivo" : "Editar Orden " + dispositivoEditar.getCodigoOrden());
            modal.setScene(new Scene(loader.load()));

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, dispositivoEditar, this::cargarDatosDesdeBD);

            modal.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz", "No se pudo abrir el formulario: " + e.getMessage());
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
