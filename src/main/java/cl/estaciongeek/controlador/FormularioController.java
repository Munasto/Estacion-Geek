package cl.estaciongeek.controlador;

import cl.estaciongeek.excepciones.PersistenciaException;
import cl.estaciongeek.excepciones.ValidacionException;
import cl.estaciongeek.modelo.*;
import cl.estaciongeek.repositorio.CatalogoRepository;
import cl.estaciongeek.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<TipoProducto> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private ComboBox<Genero> cbGenero;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtTamanio;
    @FXML private ComboBox<Estudio> cbEstudio;

    @FXML private GridPane panelJuego;
    @FXML private ComboBox<ClasificacionEdad> cbClasificacion;
    @FXML private ComboBox<ModoJuego> cbModoJuego;

    @FXML private GridPane panelDlc;
    @FXML private ComboBox<TipoContenido> cbTipoContenido;
    @FXML private TextField txtHoras;

    @FXML private GridPane panelAcceso;
    @FXML private TextField txtAvance;
    @FXML private TextField txtMeses;

    private CatalogoRepository repositorio;
    private ProductoDigital productoEditado;   // null = modo "nuevo"

    // Agrupa los datos comunes ya validados
    private record DatosComunes(String titulo, Genero genero, int anio,
                                double precio, double tamanio, Estudio estudio) { }

    @FXML
    private void initialize() {
        // Los ComboBox se llenan con los valores de los enum
        cbTipo.getItems().setAll(TipoProducto.values());
        cbGenero.getItems().setAll(Genero.values());
        cbClasificacion.getItems().setAll(ClasificacionEdad.values());
        cbModoJuego.getItems().setAll(ModoJuego.values());
        cbTipoContenido.getItems().setAll(TipoContenido.values());

        // Un panel oculto tampoco ocupa espacio en la ventana
        for (GridPane panel : new GridPane[]{panelJuego, panelDlc, panelAcceso}) {
            panel.managedProperty().bind(panel.visibleProperty());
        }
        cbTipo.valueProperty().addListener((obs, anterior, nuevo) -> mostrarPanel(nuevo));
        mostrarPanel(null);
    }

    public void setRepositorio(CatalogoRepository repositorio) throws PersistenciaException {
        this.repositorio = repositorio;
        cbEstudio.getItems().setAll(repositorio.listarEstudios());
    }

    // Se llama solo al editar, después de setRepositorio
    public void prepararEdicion(ProductoDigital p) {
        productoEditado = p;
        lblTitulo.setText("Editar producto " + p.getCodigo());
        cbTipo.setValue(p.getTipo());
        cbTipo.setDisable(true);            // el tipo define la subclase: no se cambia
        txtCodigo.setText(p.getCodigo());
        txtCodigo.setDisable(true);         // el código es final en el modelo
        txtTitulo.setText(p.getTitulo());
        cbGenero.setValue(p.getGenero());
        txtAnio.setText(String.valueOf(p.getAnioLanzamiento()));
        txtPrecio.setText(String.valueOf(p.getPrecioBase()));
        txtTamanio.setText(String.valueOf(p.getTamanioGb()));

        // El estudio del producto es otro objeto: se busca por código en la lista del ComboBox
        for (Estudio e : cbEstudio.getItems()) {
            if (e.getCodigoEstudio().equals(p.getEstudio().getCodigoEstudio())) {
                cbEstudio.setValue(e);
            }
        }

        if (p instanceof JuegoCompleto j) {
            cbClasificacion.setValue(j.getClasificacion());
            cbModoJuego.setValue(j.getModoJuego());
        } else if (p instanceof ExpansionDLC d) {
            cbTipoContenido.setValue(d.getTipoContenido());
            txtHoras.setText(String.valueOf(d.getHorasContenido()));
        } else if (p instanceof AccesoAnticipado a) {
            txtAvance.setText(String.valueOf(a.getPorcentajeAvance()));
            txtMeses.setText(String.valueOf(a.getMesesLanzamiento()));
        }
    }

    @FXML
    private void guardar() {
        try {
            if (productoEditado == null) {
                repositorio.registrarProducto(construirProducto());
            } else {
                aplicarCambios(productoEditado);
                repositorio.actualizarProducto(productoEditado);
            }
            cerrar();
        } catch (ValidacionException e) {
            // Incluye CodigoDuplicadoException y LimiteExcedidoException (son subclases)
            mostrarAviso(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("No se pudo guardar", e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    // ---------- modo "nuevo": crea la subclase correcta ----------

    private ProductoDigital construirProducto() throws ValidacionException {
        TipoProducto tipo = Validador.seleccion(cbTipo.getValue(), "Tipo");
        String codigo = Validador.codigoProducto(txtCodigo.getText(), tipo);
        DatosComunes d = leerDatosComunes();

        return switch (tipo) {
            case JUEGO -> new JuegoCompleto(codigo, d.titulo(), d.genero(), d.anio(), d.precio(),
                    d.tamanio(), Estado.EN_REVISION, d.estudio(),
                    Validador.seleccion(cbClasificacion.getValue(), "Clasificación"),
                    Validador.seleccion(cbModoJuego.getValue(), "Modo de juego"));
            case DLC -> new ExpansionDLC(codigo, d.titulo(), d.genero(), d.anio(), d.precio(),
                    d.tamanio(), Estado.EN_REVISION, d.estudio(),
                    Validador.seleccion(cbTipoContenido.getValue(), "Tipo de contenido"),
                    Validador.entero(txtHoras.getText(), "Horas de contenido", 1, 500));
            case ACCESO_ANTICIPADO -> new AccesoAnticipado(codigo, d.titulo(), d.genero(), d.anio(),
                    d.precio(), d.tamanio(), Estado.EN_REVISION, d.estudio(),
                    Validador.entero(txtAvance.getText(), "Porcentaje de avance", 0, 100),
                    Validador.entero(txtMeses.getText(), "Meses para lanzamiento", 1, 36));
        };
    }

    // ---------- modo "editar": primero valida todo, después modifica ----------

    private void aplicarCambios(ProductoDigital p) throws ValidacionException {
        DatosComunes d = leerDatosComunes();

        if (p instanceof JuegoCompleto j) {
            ClasificacionEdad clasificacion = Validador.seleccion(cbClasificacion.getValue(), "Clasificación");
            ModoJuego modo = Validador.seleccion(cbModoJuego.getValue(), "Modo de juego");
            aplicarComunes(j, d);
            j.setClasificacion(clasificacion);
            j.setModoJuego(modo);
        } else if (p instanceof ExpansionDLC dlc) {
            TipoContenido contenido = Validador.seleccion(cbTipoContenido.getValue(), "Tipo de contenido");
            int horas = Validador.entero(txtHoras.getText(), "Horas de contenido", 1, 500);
            aplicarComunes(dlc, d);
            dlc.setTipoContenido(contenido);
            dlc.setHorasContenido(horas);
        } else if (p instanceof AccesoAnticipado a) {
            int avance = Validador.entero(txtAvance.getText(), "Porcentaje de avance", 0, 100);
            int meses = Validador.entero(txtMeses.getText(), "Meses para lanzamiento", 1, 36);
            aplicarComunes(a, d);
            a.setPorcentajeAvance(avance);
            a.setMesesLanzamiento(meses);
        }
    }

    private DatosComunes leerDatosComunes() throws ValidacionException {
        String titulo = Validador.texto(txtTitulo.getText(), "Título", 2, 100);
        Genero genero = Validador.seleccion(cbGenero.getValue(), "Género");
        int anio = Validador.entero(txtAnio.getText(), "Año de lanzamiento",
                1980, Validador.anioActual() + 2);
        double precio = Validador.decimal(txtPrecio.getText(), "Precio base", 0.99, 149.99);
        double tamanio = Validador.decimal(txtTamanio.getText(), "Tamaño (GB)", 0.1, 500);
        Estudio estudio = Validador.seleccion(cbEstudio.getValue(), "Estudio");
        return new DatosComunes(titulo, genero, anio, precio, tamanio, estudio);
    }

    private void aplicarComunes(ProductoDigital p, DatosComunes d) {
        p.setTitulo(d.titulo());
        p.setGenero(d.genero());
        p.setAnioLanzamiento(d.anio());
        p.setPrecioBase(d.precio());
        p.setTamanioGb(d.tamanio());
        p.setEstudio(d.estudio());
    }

    // ---------- apoyo visual ----------

    private void mostrarPanel(TipoProducto tipo) {
        panelJuego.setVisible(tipo == TipoProducto.JUEGO);
        panelDlc.setVisible(tipo == TipoProducto.DLC);
        panelAcceso.setVisible(tipo == TipoProducto.ACCESO_ANTICIPADO);

        if (tipo == TipoProducto.JUEGO) {
            txtCodigo.setPromptText("JG-00123");
        } else if (tipo == TipoProducto.DLC) {
            txtCodigo.setPromptText("DLC-0042");
        } else if (tipo == TipoProducto.ACCESO_ANTICIPADO) {
            txtCodigo.setPromptText("AA-0007");
        }

        // Ajusta el alto de la ventana al panel visible
        if (txtCodigo.getScene() != null && txtCodigo.getScene().getWindow() != null) {
            txtCodigo.getScene().getWindow().sizeToScene();
        }
    }

    private void cerrar() {
        ((Stage) txtTitulo.getScene().getWindow()).close();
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