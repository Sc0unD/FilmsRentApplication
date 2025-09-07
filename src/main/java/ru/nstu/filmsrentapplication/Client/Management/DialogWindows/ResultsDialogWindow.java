package ru.nstu.filmsrentapplication.Client.Management.DialogWindows;

import ru.nstu.filmsrentapplication.Client.RecordTableRow;
import ru.nstu.filmsrentapplication.Exchange.ResultsDTO;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Map;

public class ResultsDialogWindow extends DialogWindow {
    public ResultsDialogWindow(ResultsDTO dto) {
        super("Результаты за запрошенный переиод");

        Label startDateLabel = new Label("Первая запись от:");
        Label startDateValue = new Label(dto.start.format(RecordTableRow.getDateTimeFormatter()));

        Label endDateLabel = new Label("Последняя запись от:");
        Label endDateValue = new Label(dto.end.format(RecordTableRow.getDateTimeFormatter()));

        Label totalRevenueLabel = new Label("Общая выручка:");
        TextField totalRevenueField = new TextField(Integer.toString(dto.totalIncome));
        totalRevenueField.setEditable(false);

        Label totalSoldLabel = new Label("Всего записей аренды:");
        TextField totalSoldField = new TextField(Integer.toString(dto.totalFilmsRentsAmount));
        totalSoldField.setEditable(false);

        VBox filmStatsBox = new VBox(5);
        for (Map.Entry<String, Integer> entry : dto.rentsCount.entrySet()) {
            HBox row = new HBox(10);
            Label filmName = new Label(entry.getKey() + ":");
            Label count = new Label(entry.getValue().toString());
            row.getChildren().addAll(filmName, count);
            filmStatsBox.getChildren().add(row);
        }

        Button closeButton = new Button("Закрыть");
        closeButton.setOnAction(e -> stage.close());
        HBox closeBox = new HBox(closeButton);
        closeBox.setPadding(new Insets(10));
        closeBox.setStyle("-fx-alignment: center-right;");

        GridPane topGrid = new GridPane();
        topGrid.setPadding(new Insets(10));
        topGrid.setHgap(10);
        topGrid.setVgap(10);

        topGrid.add(startDateLabel, 0, 0);
        topGrid.add(startDateValue, 1, 0);

        topGrid.add(endDateLabel, 0, 1);
        topGrid.add(endDateValue, 1, 1);

        topGrid.add(totalRevenueLabel, 0, 2);
        topGrid.add(totalRevenueField, 1, 2);

        topGrid.add(totalSoldLabel, 0, 3);
        topGrid.add(totalSoldField, 1, 3);

        Label filmsCountLabel = new Label("Количество аренд фильмов");

        VBox mainLayout = new VBox(10, topGrid, new Separator(), filmsCountLabel, filmStatsBox, closeBox);
        mainLayout.setPadding(new Insets(10));
        mainLayout.setPrefHeight(Region.USE_COMPUTED_SIZE);

        Scene scene = new Scene(mainLayout);
        stage.setScene(scene);
    }
}
