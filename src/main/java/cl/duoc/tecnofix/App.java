package cl.duoc.tecnofix;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/cl/duoc/tecnofix/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1050, 620);
        stage.setTitle("TecnoFix - Gestión de Taller Técnico (Oracle SQL)");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
