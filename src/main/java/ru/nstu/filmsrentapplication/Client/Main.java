package ru.nstu.filmsrentapplication.Client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("RentClientFinalForm.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Films Rent");
        stage.setScene(scene);

        scene.getRoot().requestFocus();
        RentClientController controller = fxmlLoader.getController();
        controller.init();

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}