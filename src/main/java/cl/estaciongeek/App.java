package cl.estaciongeek;

import cl.estaciongeek.controlador.PrincipalController;
import cl.estaciongeek.dao.EstudioDAOJdbc;
import cl.estaciongeek.dao.ProductoDAOJdbc;
import cl.estaciongeek.repositorio.CatalogoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Único lugar donde se conoce la implementación concreta del DAO
        CatalogoRepository repositorio = new CatalogoRepository(new ProductoDAOJdbc(), new EstudioDAOJdbc());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/vista/principal.fxml"));
        Scene escena = new Scene(loader.load(), 1000, 600);

        PrincipalController controlador = loader.getController();
        controlador.setRepositorio(repositorio);

        stage.setTitle("Estación Geek");
        stage.setScene(escena);
        stage.show();
    }
}