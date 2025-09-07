package ru.nstu.filmsrentapplication.Client.Management.DialogWindows;

import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ru.nstu.filmsrentapplication.Client.RecordTableRow;

import java.time.LocalDate;


public class ClosedRecordsDialogWindow extends DialogWindow {
    public ClosedRecordsDialogWindow(ObservableList<RecordTableRow> list) {
        super("Закрытые заявки аренды");
        TableView<RecordTableRow> table = new TableView<>(list);
        table.setEditable(false);
        table.setPrefHeight(680);

        TableColumn<RecordTableRow, String> nameColumn = new TableColumn<>("ФИО");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("renterName"));

        TableColumn<RecordTableRow, String> filmColumn = new TableColumn<>("Фильм");
        filmColumn.setCellValueFactory(new PropertyValueFactory<>("filmName"));

        TableColumn<RecordTableRow, LocalDate> startDate = new TableColumn<>("Дата аренды");
        startDate.setCellValueFactory(new PropertyValueFactory<>("rentStart"));
        startDate.setStyle("-fx-alignment: CENTER;");

        TableColumn<RecordTableRow, LocalDate> endDate = new TableColumn<>("Дата возврата");
        endDate.setCellValueFactory(new PropertyValueFactory<>("rentEnd"));
        endDate.setStyle("-fx-alignment: CENTER;");

        TableColumn<RecordTableRow, Integer> costColumn = new TableColumn<>("Стоимость аренды");
        costColumn.setCellValueFactory(new PropertyValueFactory<>("cost"));
        costColumn.setStyle("-fx-alignment: CENTER;");

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        table.getColumns().addAll(nameColumn, filmColumn, startDate, endDate, costColumn);

        SortedList<RecordTableRow> sortedList = new SortedList<>(list);
        table.setItems(list);
        sortedList.comparatorProperty().bind(table.comparatorProperty());

        startDate.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate localDate, boolean b) {
                super.updateItem(localDate, b);
                if (b || localDate == null) setText(null);
                else setText(localDate.format(RecordTableRow.getDateTimeFormatter()));
            }
        });

        endDate.setCellFactory(column -> new TableCell<>(){
            @Override
            protected void updateItem(LocalDate localDate, boolean b) {
                super.updateItem(localDate, b);
                if (b || localDate == null) setText(null);
                else setText(localDate.format(RecordTableRow.getDateTimeFormatter()));
            }
        });

        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> stage.close());

        HBox bottomBox = new HBox(closeButton);
        bottomBox.setSpacing(10);
        bottomBox.setStyle("-fx-padding: 10; -fx-alignment: center-right;");

        VBox root = new VBox(table, bottomBox);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setPrefWidth(850);

        Scene scene = new Scene(root, 873, 528);
        stage.setScene(scene);
    }
}
