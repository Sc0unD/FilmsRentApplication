package ru.nstu.filmsrentapplication.Client.Management.DialogWindows;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.nstu.filmsrentapplication.Exchange.RequestDataWithDatesDTO;

import java.time.LocalDate;

public class RequestDataDialogWindow extends DialogWindow {

    private RequestDataWithDatesDTO resultRequestDTO = null;

    public RequestDataWithDatesDTO getResultRequestDTO() {
        return resultRequestDTO;
    }

    public RequestDataDialogWindow(Stage owner, String title) {
        super(owner, title);

        Label startLabel = new Label("Начало периода:");
        DatePicker startPicker = new DatePicker();
        startPicker.setEditable(false);

        Label endLabel = new Label("Конец периода:");
        DatePicker endPicker = new DatePicker();
        endPicker.setEditable(false);

        Button closeButton = new Button("Запрос");
        closeButton.setOnAction(e -> {

            LocalDate start, end;

            start = startPicker.getValue() == null ? LocalDate.MIN : startPicker.getValue();
            end = endPicker.getValue() == null ? LocalDate.MAX : endPicker.getValue();

            resultRequestDTO = new RequestDataWithDatesDTO(start, end);
            stage.close();
        });

        Runnable validateDates = () -> {
            LocalDate start = startPicker.getValue();
            LocalDate end = endPicker.getValue();

            if (start != null && end != null) {
                if (end.isBefore(start)) {
                    endPicker.setValue(null);
                }
            }
        };

        startPicker.setOnAction(e -> validateDates.run());
        endPicker.setOnAction(e -> validateDates.run());

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(startLabel, 0, 0);
        grid.add(startPicker, 1, 0);
        grid.add(endLabel, 0, 1);
        grid.add(endPicker, 1, 1);

        HBox closeBox = new HBox(closeButton);
        closeBox.setStyle("-fx-alignment: center-right;");
        closeBox.setPadding(new Insets(10, 0, 0, 0));

        VBox layout = new VBox(10, grid, closeBox);
        layout.setPadding(new Insets(10));

        Scene scene = new Scene(layout, 400, 200);
        stage.setScene(scene);
    }
}
