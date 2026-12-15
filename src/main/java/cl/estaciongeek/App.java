package cl.estaciongeek;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        stage.setTitle("Estación Geek");
        stage.setScene(new Scene(new Label("Estación Geek funcionando"), 400, 200));
        stage.show();
    }
}
