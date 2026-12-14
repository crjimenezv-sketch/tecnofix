package cl.duoc.tecnofix.controlador;

import cl.duoc.tecnofix.excepciones.ValidacionException;
import cl.duoc.tecnofix.modelo.*;
import cl.duoc.tecnofix.negocio.DispositivoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<EstadoOrden> cmbEstado;

    // Cliente
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    // Campos específicos Notebook
    @FXML private VBox boxNotebook;
    @FXML private TextField txtRam;
    @FXML private ComboBox<String> cmbTipoAlmacenamiento;

    // Campos específicos Smartphone
    @FXML private VBox boxSmartphone;
    @FXML private TextField txtAlmacenamientoSp;
    @FXML private ComboBox<String> cmbSistemaOperativo;

    private DispositivoRepository repository;
    private Dispositivo dispositivoEnEdicion;
    private Runnable onGuardarCallback;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Notebook", "Smartphone"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.values()));
        cmbTipoAlmacenamiento.setItems(FXCollections.observableArrayList("SSD", "HDD"));
        cmbSistemaOperativo.setItems(FXCollections.observableArrayList("Android", "iOS"));

        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarVisibilidadCampos(newVal));
        cmbTipo.setValue("Notebook");
        cmbEstado.setValue(EstadoOrden.INGRESADO);
        cmbTipoAlmacenamiento.setValue("SSD");
        cmbSistemaOperativo.setValue("Android");
    }

    public void inicializarDatos(DispositivoRepository repository, Dispositivo editar, Runnable callback) {
        this.repository = repository;
        this.dispositivoEnEdicion = editar;
        this.onGuardarCallback = callback;

        if (editar != null) {
            txtCodigo.setText(editar.getCodigoOrden());
            txtCodigo.setDisable(true);
            cmbTipo.setValue(editar.getTipoDispositivo());
            cmbTipo.setDisable(true);

            txtMarca.setText(editar.getMarca());
            txtModelo.setText(editar.getModelo());
            txtAnio.setText(String.valueOf(editar.getAnioFabricacion()));
            cmbEstado.setValue(editar.getEstado());

            txtRut.setText(editar.getCliente().getRut());
            txtRut.setDisable(true);
            txtNombreCliente.setText(editar.getCliente().getNombreCompleto());
            txtTelefono.setText(editar.getCliente().getTelefono());
            txtCorreo.setText(editar.getCliente().getCorreo());

            if (editar instanceof Notebook nb) {
                txtRam.setText(String.valueOf(nb.getRamGb()));
                cmbTipoAlmacenamiento.setValue(nb.getTipoAlmacenamiento());
            } else if (editar instanceof Smartphone sp) {
                txtAlmacenamientoSp.setText(String.valueOf(sp.getAlmacenamientoGb()));
                cmbSistemaOperativo.setValue(sp.getSistemaOperativo());
            }
        }
    }

    private void actualizarVisibilidadCampos(String tipo) {
        boolean esNotebook = "Notebook".equalsIgnoreCase(tipo);
        boxNotebook.setVisible(esNotebook);
        boxNotebook.setManaged(esNotebook);
        boxSmartphone.setVisible(!esNotebook);
        boxSmartphone.setManaged(!esNotebook);
    }

    @FXML
    private void handleGuardar() {
        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            Cliente cliente = new Cliente(
                    txtRut.getText(),
                    txtNombreCliente.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );

            Dispositivo dispositivo;
            if ("Notebook".equalsIgnoreCase(cmbTipo.getValue())) {
                int ram = Integer.parseInt(txtRam.getText().trim());
                dispositivo = new Notebook(
                        txtCodigo.getText(),
                        txtMarca.getText(),
                        txtModelo.getText(),
                        anio,
                        cmbEstado.getValue(),
                        cliente,
                        ram,
                        cmbTipoAlmacenamiento.getValue()
                );
            } else {
                int alm = Integer.parseInt(txtAlmacenamientoSp.getText().trim());
                dispositivo = new Smartphone(
                        txtCodigo.getText(),
                        txtMarca.getText(),
                        txtModelo.getText(),
                        anio,
                        cmbEstado.getValue(),
                        cliente,
                        alm,
                        cmbSistemaOperativo.getValue()
                );
            }

            if (dispositivoEnEdicion == null) {
                repository.registrarDispositivo(dispositivo);
            } else {
                repository.actualizarDispositivo(dispositivo);
            }

            if (onGuardarCallback != null) {
                onGuardarCallback.run();
            }
            cerrarVentana();

        } catch (NumberFormatException e) {
            mostrarError("Formato numérico inválido", "Verifique que el año, la RAM o el almacenamiento sean números enteros.");
        } catch (ValidacionException e) {
            mostrarError("Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de Base de Datos Oracle", "No se pudo guardar en Oracle SQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
