package cl.duoc.rentacar.controller;

import cl.duoc.rentacar.dao.PersistenciaException;
import cl.duoc.rentacar.dao.VehiculoDAO;
import cl.duoc.rentacar.dao.VehiculoDAOImpl;
import cl.duoc.rentacar.model.Auto;
import cl.duoc.rentacar.model.Camioneta;
import cl.duoc.rentacar.model.Vehiculo;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Locale;

public class MainController {

    // Implementación DAO asignada
    private final VehiculoDAO dao = new VehiculoDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtPatente;
    @FXML private TextField txtAnioFabricacion;
    @FXML private TextField txtDiasArriendo;
    @FXML private CheckBox chkElectrico;
    @FXML private CheckBox chkTodoTerreno;
    @FXML private CheckBox chkSeguroAdicional;
    @FXML private TextField txtCapacidadCarga;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, Integer> colId;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, Integer> colAnio;
    @FXML private TableColumn<Vehiculo, String> colPropulsion;
    @FXML private TableColumn<Vehiculo, String> colTerreno;
    @FXML private TableColumn<Vehiculo, Integer> colDias;
    @FXML private TableColumn<Vehiculo, String> colTotal;

    @FXML private Label lblMensaje;

    private Vehiculo enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Auto.TIPO, Camioneta.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioFabricacion()));
        colPropulsion.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isElectrico() ? "Eléctrico" : "Combustible"));
        colTerreno.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isTodoTerreno() ? "Todo terreno" : "Uso urbano"));
        colDias.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDiasArriendo()));
        colTotal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMonto(c.getValue().calcularTotalArriendo())));

        tabla.setPlaceholder(new Label("No hay arriendos registrados para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Vehiculo vehiculo;
        try {
            vehiculo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(vehiculo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " registrado correctamente.");
            } else {
                vehiculo.setId(enEdicion.getId());
                dao.actualizar(vehiculo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtPatente.setText(seleccionado.getPatente());
        txtAnioFabricacion.setText(String.valueOf(seleccionado.getAnioFabricacion()));
        txtDiasArriendo.setText(String.valueOf(seleccionado.getDiasArriendo()));
        chkElectrico.setSelected(seleccionado.isElectrico());
        chkTodoTerreno.setSelected(seleccionado.isTodoTerreno());

        if (seleccionado instanceof Auto auto) {
            chkSeguroAdicional.setSelected(auto.isSeguroAdicional());
        } else if (seleccionado instanceof Camioneta camioneta) {
            txtCapacidadCarga.setText(String.valueOf(camioneta.getCapacidadCarga()));
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtPatente.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de VehiculoDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Vehiculo crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de vehículo.");
        }
        String patente = txtPatente.getText();
        int anio = leerEntero(txtAnioFabricacion.getText(), "Año: debe ser un número entero.");
        int dias = leerEntero(txtDiasArriendo.getText(), "Días de arriendo: debe ser un número entero.");
        boolean electrico = chkElectrico.isSelected();
        boolean todoTerreno = chkTodoTerreno.isSelected();

        if (Auto.TIPO.equals(tipo)) {
            return new Auto(patente, anio, electrico, todoTerreno, dias, chkSeguroAdicional.isSelected());
        }
        double carga = leerDecimal(txtCapacidadCarga.getText(), "Capacidad de carga: debe ser un número.");
        return new Camioneta(patente, anio, electrico, todoTerreno, dias, carga);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esAuto = Auto.TIPO.equals(cbTipo.getValue());
        boolean esCamioneta = Camioneta.TIPO.equals(cbTipo.getValue());
        chkSeguroAdicional.setDisable(!esAuto);
        txtCapacidadCarga.setDisable(!esCamioneta);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtPatente.clear();
        txtAnioFabricacion.clear();
        txtDiasArriendo.clear();
        chkElectrico.setSelected(false);
        chkTodoTerreno.setSelected(false);
        chkSeguroAdicional.setSelected(false);
        txtCapacidadCarga.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Vehiculo v) {
        return v.getPatente() + " (" + v.getTipo() + ")";
    }

    private String formatearMonto(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}