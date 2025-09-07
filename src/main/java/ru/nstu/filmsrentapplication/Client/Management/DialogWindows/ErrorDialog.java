package ru.nstu.filmsrentapplication.Client.Management.DialogWindows;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;


public class ErrorDialog extends DialogWindow {
    public ErrorDialog(Stage owner, String msg) {
        super(owner, "Ошибка");

        TextArea textArea = new TextArea();
        textArea.setText(msg);
        textArea.setEditable(false);
        textArea.setWrapText(true);

        Button closeButton = new Button("Закрыть");
        closeButton.setOnAction(e -> stage.close());

        HBox bottomBox = new HBox(closeButton);
        bottomBox.setPadding(new Insets(10));
        bottomBox.setSpacing(10);
        bottomBox.setStyle("-fx-alignment: center-right;");

        BorderPane root = new BorderPane();
        root.setCenter(textArea);
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, 400, 250);
        stage.setScene(scene);
    }
}
