package ru.nstu.filmsrentapplication.Client.Management.DialogWindows;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import ru.nstu.filmsrentapplication.Client.Management.DataRepository;
import ru.nstu.filmsrentapplication.Client.RecordTableRow;

import java.time.LocalDate;

public class RecordAdditionDialogWindow extends DialogWindow {

    private RecordTableRow row = null;

    public RecordTableRow getRow() {
        return row;
    }

    public RecordAdditionDialogWindow(Stage owner) {
        super(owner, "Добавление записи");

        Label nameLabel = new Label("Имя арендатора:");
        TextField nameField = new TextField();

        Label filmLabel = new Label("Фильм:");
        ComboBox<String> filmsComboBox = new ComboBox<>(DataRepository.getInstance().getFilmsNames());

        Label startDateLabel = new Label("Начало аренды:");
        TextField startDatePicker = new TextField();

        startDatePicker.setText(LocalDate.now().format(RecordTableRow.getDateTimeFormatter()));
        startDatePicker.setEditable(false);
        startDatePicker.setMaxWidth(150);

        Label endDateLabel = new Label("Конец аренды:");
        DatePicker endDatePicker = new DatePicker();
        endDatePicker.setEditable(false);
        endDatePicker.setPrefWidth(150);

        Label resultLabel = new Label("Стоимость аренды:");
        TextField resultField = new TextField();
        resultField.setEditable(false);
        resultField.setMaxWidth(150);

        Button closeButton = new Button("Добавить");
        closeButton.setOnAction(e -> {
            if (    endDatePicker.getValue() != null &&
                    nameField.getText() != null &&
                    filmsComboBox.getValue() != null &&
                    resultField.getText() != null
            )
                row = new RecordTableRow(
                        nameField.getText(),
                        filmsComboBox.getValue(),
                        LocalDate.parse(startDatePicker.getText(), RecordTableRow.getDateTimeFormatter()),
                        endDatePicker.getValue(),
                        Integer.parseInt(resultField.getText())
                );
            stage.close();
        });

        Runnable updateResult = () -> {
            LocalDate start = LocalDate.parse(startDatePicker.getText(), RecordTableRow.getDateTimeFormatter());
            LocalDate end = endDatePicker.getValue();
            String film = filmsComboBox.getValue();

            if (end != null && film != null) {
                if (!end.isBefore(start)) {
                    long days = start.until(end).getDays();
                    long cost = DataRepository.getInstance().getFilmRentCost(film);
                    resultField.setText(Long.toString(days * cost));
                } else {
                    resultField.setText("");
                    endDatePicker.setValue(null);
                }
            } else {
                resultField.setText("");
            }
        };

        startDatePicker.setOnAction(e -> updateResult.run());
        endDatePicker.setOnAction(e -> updateResult.run());
        filmsComboBox.setOnAction(e -> updateResult.run());

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(filmLabel, 0, 1);
        grid.add(filmsComboBox, 1 , 1);

        grid.add(startDateLabel, 0, 2);
        grid.add(startDatePicker, 1, 2);

        grid.add(endDateLabel, 0, 3);
        grid.add(endDatePicker, 1, 3);

        grid.add(resultLabel, 0, 4);
        grid.add(resultField, 1, 4);

        HBox buttonBox = new HBox(closeButton);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));
        buttonBox.setSpacing(10);

        grid.add(buttonBox, 1, 5);

        Scene scene = new Scene(grid, 500, 280);
        stage.setScene(scene);
    }
}
