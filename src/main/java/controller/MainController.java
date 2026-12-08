package controller;

import dao.FotoLumenRepository;
import dao.PersistenciaException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Cliente;
import model.Producto;
import model.ReservaFoto;
import model.Retrato;

public class MainController {

    private final FotoLumenRepository repository = new FotoLumenRepository();
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private final ObservableList<ReservaFoto> listaReservas = FXCollections.observableArrayList();

    @FXML public TextField txtClienteCodigo;
    @FXML public TextField txtClienteNombre;
    @FXML public TextField txtClienteCorreo;
    @FXML public TableView<Cliente> tblClientes;
    @FXML public TableColumn<Cliente, String> colClienteCodigo;
    @FXML public TableColumn<Cliente, String> colClienteNombre;
    @FXML public TableColumn<Cliente, String> colClienteCorreo;

    @FXML public TextField txtReservaCodigo;
    @FXML public ComboBox<String> cmbReservaTipo;
    @FXML public ComboBox<Cliente> cmbReservaCliente;
    @FXML public TextField txtReservaDescripcion;
    @FXML public TextField txtReservaSesiones;
    @FXML public TextField txtRetratoLocacion;
    @FXML public TextField txtRetratoPersonas;
    @FXML public TextField txtProductoCantidad;
    @FXML public CheckBox chkProductoEdicion;
    @FXML public ComboBox<String> cmbNuevoEstado;
    @FXML public TableView<ReservaFoto> tblReservas;
    @FXML public TableColumn<ReservaFoto, String> colReservaCodigo;
    @FXML public TableColumn<ReservaFoto, String> colReservaTipo;
    @FXML public TableColumn<ReservaFoto, String> colReservaDescripcion;
    @FXML public TableColumn<ReservaFoto, String> colReservaSesiones;
    @FXML public TableColumn<ReservaFoto, String> colReservaEstado;
    @FXML public TableColumn<ReservaFoto, String> colReservaCliente;
    @FXML public TableColumn<ReservaFoto, String> colReservaDetalle;
    @FXML public TableColumn<ReservaFoto, String> colReservaValor;

    @FXML public Label lblEstado;

    @FXML public TextField txtBuscarReserva;
    private FilteredList<ReservaFoto> listaReservasFiltradas;

    @FXML
    public void initialize() {
        configurarTablaClientes();
        configurarTablaReservas();

        listaReservasFiltradas = new FilteredList<>(listaReservas, r -> true);
        tblReservas.setItems(listaReservasFiltradas);
        configurarBuscadorReservas();

        cmbReservaTipo.setItems(FXCollections.observableArrayList("Retrato", "Producto"));
        cmbReservaTipo.getSelectionModel().selectFirst();
        cmbReservaCliente.setItems(listaClientes);
        cmbNuevoEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbNuevoEstado.getSelectionModel().selectFirst();

        handleCambioTipoReserva();
        cargarClientes();
        cargarReservas();
    }

    private void configurarTablaClientes() {
        colClienteCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colClienteNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colClienteCorreo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCorreo()));
        tblClientes.setItems(listaClientes);
    }

    private void configurarTablaReservas() {
        colReservaCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colReservaTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colReservaDescripcion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescripcion()));
        colReservaSesiones.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getCantSesiones())));
        colReservaEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colReservaCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().getNombre()));

        colReservaDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().obtenerResumen()));
        colReservaValor.setCellValueFactory(data -> {
            int valor = data.getValue().calcularValor();
            return new SimpleStringProperty("$" + String.format("%,d", valor));
        });

        tblReservas.setRowFactory(tv -> new TableRow<ReservaFoto>() {
            @Override
            protected void updateItem(ReservaFoto reserva, boolean empty) {
                super.updateItem(reserva, empty);
                getStyleClass().removeAll("fila-pendiente", "fila-proceso", "fila-finalizada");

                if (!empty && reserva != null) {
                    if ("Pendiente".equalsIgnoreCase(reserva.getEstado())) {
                        getStyleClass().add("fila-pendiente");
                    } else if ("En proceso".equalsIgnoreCase(reserva.getEstado())) {
                        getStyleClass().add("fila-proceso");
                    } else if ("Finalizada".equalsIgnoreCase(reserva.getEstado())) {
                        getStyleClass().add("fila-finalizada");
                    }
                }
            }
        });

        tblReservas.setItems(listaReservas);
    }

    private void configurarBuscadorReservas() {
        txtBuscarReserva.textProperty().addListener((obs, valorAnterior, textoNuevo) -> {
            String filtro = (textoNuevo == null) ? "" : textoNuevo.toLowerCase().trim();
            listaReservasFiltradas.setPredicate(reserva -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean porCodigo = reserva.getCodigo().toLowerCase().contains(filtro);
                boolean porCliente = reserva.getCliente().getNombre().toLowerCase().contains(filtro);
                return porCodigo || porCliente;
            });
        });
    }

    private void cargarClientes() {
        try {
            listaClientes.setAll(repository.listarClientes());
            lblEstado.setText("Datos sincronizados con MySQL.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void cargarReservas() {
        try {
            listaReservas.setAll(repository.listarReservas());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void handleGuardarCliente() {
        try {
            Cliente nuevo = new Cliente(
                    txtClienteCodigo.getText().trim().toUpperCase(),
                    txtClienteNombre.getText().trim(),
                    txtClienteCorreo.getText().trim()
            );
            repository.registrarCliente(nuevo);
            cargarClientes();
            handleLimpiarCliente();
            lblEstado.setText("Cliente " + nuevo.getCodigo() + " registrado.");
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente Registrado", "Cliente guardado en MySQL.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia", e.getMessage());
        }
    }

    @FXML
    public void handleLimpiarCliente() {
        txtClienteCodigo.clear();
        txtClienteNombre.clear();
        txtClienteCorreo.clear();
    }

    @FXML
    public void handleRefrescarClientes() {
        cargarClientes();
    }

    @FXML
    public void handleCambioTipoReserva() {
        boolean esRetrato = "Retrato".equals(cmbReservaTipo.getValue());
        txtRetratoLocacion.setDisable(!esRetrato);
        txtRetratoPersonas.setDisable(!esRetrato);
        txtProductoCantidad.setDisable(esRetrato);
        chkProductoEdicion.setDisable(esRetrato);
    }

    @FXML
    public void handleGuardarReserva() {
        try {
            String codigo = txtReservaCodigo.getText().trim().toUpperCase();
            String tipo = cmbReservaTipo.getValue();
            Cliente cliente = cmbReservaCliente.getValue();
            String descripcion = txtReservaDescripcion.getText().trim();

            if (cliente == null) {
                throw new IllegalArgumentException("Debes seleccionar un cliente.");
            }
            int cantSesiones = Integer.parseInt(txtReservaSesiones.getText().trim());

            ReservaFoto nuevaReserva;
            if ("Retrato".equals(tipo)) {
                String locacion = txtRetratoLocacion.getText().trim();
                int cantPersonas = Integer.parseInt(txtRetratoPersonas.getText().trim());
                nuevaReserva = new Retrato(codigo, descripcion, cantSesiones, "Pendiente", cliente, locacion, cantPersonas);
            } else {
                int cantProductos = Integer.parseInt(txtProductoCantidad.getText().trim());
                boolean requiereEdicion = chkProductoEdicion.isSelected();
                nuevaReserva = new Producto(codigo, descripcion, cantSesiones, "Pendiente", cliente, cantProductos, requiereEdicion);
            }

            repository.registrarReserva(nuevaReserva);
            cargarReservas();
            handleLimpiarReserva();
            lblEstado.setText("Reserva " + codigo + " registrada exitosamente.");
            mostrarAlerta(Alert.AlertType.INFORMATION, "Reserva Registrada", "La reserva se guardó en MySQL.");

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato Numérico Inválido", "Revisa que sesiones, personas o productos sean números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia", e.getMessage());
        }
    }

    @FXML
    public void handleCambiarEstado() {
        ReservaFoto seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una reserva en la tabla primero.");
            return;
        }
        try {
            String nuevoEstado = cmbNuevoEstado.getValue();
            repository.cambiarEstadoReserva(seleccionada.getCodigo(), nuevoEstado);
            cargarReservas();
            lblEstado.setText("Estado de " + seleccionada.getCodigo() + " actualizado a " + nuevoEstado + ".");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar", e.getMessage());
        }
    }

    @FXML
    public void handleEliminarReserva() {
        ReservaFoto seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una reserva en la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarReserva(seleccionada.getCodigo());
            cargarReservas();
            lblEstado.setText("Reserva " + seleccionada.getCodigo() + " eliminada.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
        }
    }

    @FXML
    public void handleLimpiarReserva() {
        txtReservaCodigo.clear();
        txtReservaDescripcion.clear();
        txtReservaSesiones.clear();
        txtRetratoLocacion.clear();
        txtRetratoPersonas.clear();
        txtProductoCantidad.clear();
        chkProductoEdicion.setSelected(false);
    }

    @FXML
    public void handleRefrescarReservas() {
        cargarReservas();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}