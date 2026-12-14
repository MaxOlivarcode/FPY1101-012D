package cl.duoc.rentacar;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        java.net.URL url = App.class.getResource("/cl.duoc.rentacar.view/main-view.fxml");
        if (url == null) { throw new IllegalStateException("No se encontró main-view.fxml en el classpath"); }
        FXMLLoader loader = new FXMLLoader(url);
        Scene scene = new Scene(loader.load());
        stage.setTitle("Rent-a-Car — Registro de arriendos");
        stage.setScene(scene);
        stage.show();
    }
}