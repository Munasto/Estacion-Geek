package cl.estaciongeek.controlador;

import cl.estaciongeek.excepciones.PersistenciaException;
import cl.estaciongeek.excepciones.ValidacionException;
import cl.estaciongeek.modelo.Estudio;
import cl.estaciongeek.repositorio.CatalogoRepository;
import cl.estaciongeek.util.Validador;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Optional;

public class EstudiosController {

    @FXML private TableView<Estudio> tablaEstudios;
    @FXML private TableColumn<Estudio, String> colCodigo;
    @FXML private TableColumn<Estudio, String> colNombre;
    @FXML private TableColumn<Estudio, String> colPais;
    @FXML private TableColumn<Estudio, String> colCorreo;
    @FXML private TableColumn<Estudio, Number> colAnio;

    @FXML private Label lblModo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPais;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtAnio;

    private CatalogoRepository repositorio;
    private final ObservableList<Estudio> estudios = FXCollections.observableArrayList();
    private Estudio estudioSeleccionado;   // null = modo "nuevo"

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoEstudio()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colPais.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPais()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreo()));
        colAnio.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAnioFundacion()));
        tablaEstudios.setItems(estudios);

        // Al seleccionar una fila, sus datos pasan al formulario para editarlos
        tablaEstudios.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, nuevo) -> {
                    if (nuevo != null) {
                        mostrarEnFormulario(nuevo);
                    }
                });
    }

    public void setRepositorio(CatalogoRepository repositorio) {
        this.repositorio = repositorio;
        cargarEstudios();
    }

    private void cargarEstudios() {
        try {
            estudios.setAll(repositorio.listarEstudios());
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los estudios", e.getMessage());
        }
    }

    private void mostrarEnFormulario(Estudio e) {
        estudioSeleccionado = e;
        lblModo.setText("Editar estudio");
        txtCodigo.setText(e.getCodigoEstudio());
        txtCodigo.setDisable(true);          // el código es final: no se modifica
        txtNombre.setText(e.getNombre());
        txtPais.setText(e.getPais());
        txtCorreo.setText(e.getCorreo());
        txtAnio.setText(String.valueOf(e.getAnioFundacion()));
    }

    @FXML
    private void limpiarFormulario() {
        estudioSeleccionado = null;
        tablaEstudios.getSelectionModel().clearSelection();
        lblModo.setText("Nuevo estudio");
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtNombre.clear();
        txtPais.clear();
        txtCorreo.clear();
        txtAnio.clear();
    }

    @FXML
    private void guardar() {
        try {
            // Validaciones C4 de la ficha
            String nombre = Validador.texto(txtNombre.getText(), "Nombre", 2, 60);
            String pais = Validador.texto(txtPais.getText(), "País de origen", 2, 40);
            String correo = Validador.correo(txtCorreo.getText());
            int anio = Validador.entero(txtAnio.getText(), "Año de fundación", 1970, Validador.anioActual());

            if (estudioSeleccionado == null) {
                String codigo = Validador.codigoEstudio(txtCodigo.getText());
                repositorio.registrarEstudio(new Estudio(codigo, nombre, pais, correo, anio));
            } else {
                // Se crea un objeto nuevo con el mismo código: si falla, el original no queda modificado
                repositorio.actualizarEstudio(new Estudio(estudioSeleccionado.getCodigoEstudio(),
                        nombre, pais, correo, anio));
            }
            cargarEstudios();
            limpiarFormulario();
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("No se pudo guardar el estudio", e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (estudioSeleccionado == null) {
            mostrarAviso("Seleccione un estudio de la tabla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el estudio " + estudioSeleccionado + "?", ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repositorio.eliminarEstudio(estudioSeleccionado.getCodigoEstudio());
                cargarEstudios();
                limpiarFormulario();
            } catch (PersistenciaException e) {
                // Ej.: la clave foránea impide borrar un estudio con productos
                mostrarError("No se pudo eliminar", e.getMessage());
            }
        }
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