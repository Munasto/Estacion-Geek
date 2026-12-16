package cl.estaciongeek.controlador;

import cl.estaciongeek.excepciones.PersistenciaException;
import cl.estaciongeek.excepciones.ValidacionException;
import cl.estaciongeek.modelo.ProductoDigital;
import cl.estaciongeek.repositorio.CatalogoRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<ProductoDigital> tablaProductos;
    @FXML private TableColumn<ProductoDigital, String> colCodigo;
    @FXML private TableColumn<ProductoDigital, String> colTitulo;
    @FXML private TableColumn<ProductoDigital, String> colTipo;
    @FXML private TableColumn<ProductoDigital, String> colGenero;
    @FXML private TableColumn<ProductoDigital, String> colEstado;
    @FXML private TableColumn<ProductoDigital, Number> colPrecio;
    @FXML private TableColumn<ProductoDigital, String> colEstudio;

    private CatalogoRepository repositorio;
    private final ObservableList<ProductoDigital> productos = FXCollections.observableArrayList();

    // Se ejecuta automáticamente cuando se carga el FXML
    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().toString()));
        colGenero.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGenero().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        colEstudio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstudio().getNombre()));

        // El precio se calcula con el metodo polimórfico de cada subclase
        colPrecio.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calcularPrecioFinal()));
        colPrecio.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : String.format("$%.2f", valor.doubleValue()));
            }
        });

        // Filtro en tiempo real: cada letra escrita vuelve a filtrar la lista
        FilteredList<ProductoDigital> filtrados = new FilteredList<>(productos, p -> true);
        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> filtrados.setPredicate(p -> coincide(p, nuevo)));

        SortedList<ProductoDigital> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaProductos.comparatorProperty());
        tablaProductos.setItems(ordenados);
    }

    // El controlador recibe el Repository desde fuera; nunca crea DAO ni conexiones
    public void setRepositorio(CatalogoRepository repositorio) {
        this.repositorio = repositorio;
        cargarProductos();
    }

    public void cargarProductos() {
        try {
            productos.setAll(repositorio.listarProductos());
        } catch (PersistenciaException e) {
            mostrarError("No se pudo cargar el catálogo", e.getMessage());
        }
    }
    @FXML
    private void nuevoProducto() {
        abrirFormulario(null);
    }

    @FXML
    private void editarProducto() {
        ProductoDigital seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Seleccione un producto de la tabla.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    // Abre el formulario como ventana modal: la principal queda bloqueada hasta cerrarlo
    private void abrirFormulario(ProductoDigital producto) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/formulario.fxml"));
            Scene escena = new Scene(loader.load());

            FormularioController formulario = loader.getController();
            formulario.setRepositorio(repositorio);      // mismo Repository, sin crear DAO nuevos
            if (producto != null) {
                formulario.prepararEdicion(producto);
            }

            Stage ventana = new Stage();
            ventana.setTitle(producto == null ? "Nuevo producto" : "Editar producto");
            ventana.initOwner(tablaProductos.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setResizable(false);
            ventana.setScene(escena);
            ventana.showAndWait();                       // espera hasta que se cierre

            cargarProductos();                           // refresca la tabla desde MySQL
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los estudios", e.getMessage());
        }
    }
    @FXML
    private void abrirEstudios() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/estudios.fxml"));
            Scene escena = new Scene(loader.load());

            EstudiosController controladorEstudios = loader.getController();
            controladorEstudios.setRepositorio(repositorio);

            Stage ventana = new Stage();
            ventana.setTitle("Estudios");
            ventana.initOwner(tablaProductos.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();

            cargarProductos();   // si se cambió el nombre de un estudio, la tabla lo refleja
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de estudios", e.getMessage());
        }
    }
    @FXML
    private void avanzarEstado() {
        ProductoDigital seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Seleccione un producto de la tabla.");
            return;
        }
        try {
            repositorio.avanzarEstado(seleccionado);
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("No se pudo cambiar el estado", e.getMessage());
        }
        cargarProductos();
    }

    @FXML
    private void eliminarProducto() {
        ProductoDigital seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Seleccione un producto de la tabla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el producto " + seleccionado + "?", ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repositorio.eliminarProducto(seleccionado.getCodigo());
            } catch (PersistenciaException e) {
                mostrarError("No se pudo eliminar", e.getMessage());
            }
            cargarProductos();
        }
    }

    private boolean coincide(ProductoDigital p, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String filtro = texto.trim().toLowerCase();
        return p.getCodigo().toLowerCase().contains(filtro)
                || p.getTitulo().toLowerCase().contains(filtro)
                || p.getTipo().toString().toLowerCase().contains(filtro)
                || p.getGenero().toString().toLowerCase().contains(filtro)
                || p.getEstado().toString().toLowerCase().contains(filtro)
                || p.getEstudio().getNombre().toLowerCase().contains(filtro);
    }

    private void mostrarAviso(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(titulo);
        alerta.showAndWait();
    }
}