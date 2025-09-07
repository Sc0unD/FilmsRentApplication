package ru.nstu.filmsrentapplication.Client;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import ru.nstu.filmsrentapplication.Client.Management.DataRepository;
import ru.nstu.filmsrentapplication.Client.Management.DialogWindows.*;
import ru.nstu.filmsrentapplication.Client.Management.Manager;
import ru.nstu.filmsrentapplication.Client.Management.ServerDataListener;
import ru.nstu.filmsrentapplication.Exchange.RentRecordDTO;
import ru.nstu.filmsrentapplication.Exchange.RequestDataWithDatesDTO;
import ru.nstu.filmsrentapplication.Exchange.ResultsDTO;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Vector;
import java.util.function.Predicate;

public class RentClientController implements ServerDataListener {

    @FXML
    private Pane root;

    @FXML
    private TableView<RecordTableRow> mainTable;

    @FXML
    private TextField searchTextField;

    @FXML
    private TextField startYearTextField;

    @FXML
    private TextField endYearTextField;

    @FXML
    private CheckBox filterByYearCheckBox;

    @FXML
    private Button addRecordButton;

    @FXML
    private Button closeRecordButton;

    @FXML
    private Button requestClosedRecordsButton;

    @FXML
    private Button checkResultsButton;

    @FXML
    private Button connectButton;

    private Manager manager;

    boolean isConnected;

    @FXML
    public void init() {
        initTable();
        initButtons();
        initCheckBoxes();
        initTextFields();
        initManager();
    }

    public void initManager() {
        manager = new Manager();
        root.getScene().getWindow().setOnCloseRequest(windowEvent -> manager.close());
    }

    public void initTable() {
        TableColumn<RecordTableRow, String> nameColumn = new TableColumn<>("ФИО");
        nameColumn.setCellValueFactory(record -> record.getValue().renterNameProperty());
        nameColumn.setPrefWidth(213);
        nameColumn.setStyle("-fx-alignment: CENTER-LEFT;");

        TableColumn<RecordTableRow, String> filmColumn = new TableColumn<>("Фильм");
        filmColumn.setCellValueFactory(new PropertyValueFactory<>("filmName"));
        filmColumn.setPrefWidth(200);
        filmColumn.setStyle("-fx-alignment: CENTER-LEFT;");

        TableColumn<RecordTableRow, LocalDate> rentStartColumn = new TableColumn<>("Дата выдачи");
        rentStartColumn.setCellValueFactory(new PropertyValueFactory<>("rentStart"));
        rentStartColumn.setPrefWidth(104);
        rentStartColumn.setStyle("-fx-alignment: CENTER;");

        TableColumn<RecordTableRow, LocalDate> rentEndColumn = new TableColumn<>("Дата возврата");
        rentEndColumn.setCellValueFactory(new PropertyValueFactory<>("rentEnd"));
        rentEndColumn.setPrefWidth(104);
        rentEndColumn.setStyle("-fx-alignment: CENTER;");

        TableColumn<RecordTableRow, Integer> costColumn = new TableColumn<>("Стоимость (₽)");
        costColumn.setCellValueFactory(new PropertyValueFactory<>("cost"));
        costColumn.setPrefWidth(104);
        costColumn.setStyle("-fx-alignment: CENTER;");

        TableColumn<RecordTableRow, Integer> releaseYearColumn = new TableColumn<>("Год выпуска\nфильма");
        releaseYearColumn.setCellValueFactory(new PropertyValueFactory<>("releaseYear"));
        releaseYearColumn.setPrefWidth(104);
        releaseYearColumn.setStyle("-fx-alignment: CENTER;");

        mainTable.getColumns().addAll(nameColumn, filmColumn, rentStartColumn, rentEndColumn, costColumn, releaseYearColumn);
        mainTable.setStyle("-fx-alignment: CENTER;");
        mainTable.setItems(DataRepository.getInstance().getSortedList());
        DataRepository.getInstance().getSortedList().comparatorProperty().bind(mainTable.comparatorProperty());

        mainTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(RecordTableRow item, boolean empty) {
                super.updateItem(item, empty);

                if (item == null || empty)
                    setStyle("");
                else if (item.getRentEnd().isBefore(LocalDate.now()))
                    setStyle("-fx-background-color: #ffcccc;");
                else
                    setStyle("");
            }
        });

        rentStartColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate localDate, boolean b) {
                super.updateItem(localDate, b);
                if (b || localDate == null) setText(null);
                else setText(localDate.format(RecordTableRow.getDateTimeFormatter()));
            }
        });

        rentEndColumn.setCellFactory(column -> new TableCell<>(){
            @Override
            protected void updateItem(LocalDate localDate, boolean b) {
                super.updateItem(localDate, b);
                if (b || localDate == null) setText(null);
                else setText(localDate.format(RecordTableRow.getDateTimeFormatter()));
            }
        });
    }

    public void initButtons() {
        addRecordButton.setOnAction(actionEvent -> addRecord());

        closeRecordButton.setOnAction(actionEvent -> closeRecord());

        requestClosedRecordsButton.setOnAction(actionEvent -> requestClosedRecords());

        checkResultsButton.setOnAction(actionEvent -> requestResults());

        connectButton.setOnAction(actionEvent -> connect());
    }

    public void initCheckBoxes() {
        filterByYearCheckBox.setOnAction(actionEvent -> {
            if (filterByYearCheckBox.isSelected()) {
                startYearTextField.setDisable(false);
                startYearTextField.setVisible(true);

                endYearTextField.setDisable(false);
                endYearTextField.setVisible(true);

            }
            else {
                startYearTextField.setText("");
                startYearTextField.setDisable(true);
                startYearTextField.setVisible(false);

                endYearTextField.setText("");
                endYearTextField.setDisable(true);
                endYearTextField.setVisible(false);
            }
        });

        filterByYearCheckBox.setSelected(false);
    }

    public void initTextFields() {
        startYearTextField.textProperty().addListener((obs, oldVal, newVal) -> updateFilters());

        endYearTextField.textProperty().addListener((obs, oldVal, newVal) -> updateFilters());

        searchTextField.textProperty().addListener((obs, oldVal, newVal) -> updateFilters());

        startYearTextField.setVisible(false);
        startYearTextField.setDisable(true);

        endYearTextField.setVisible(false);
        endYearTextField.setDisable(true);
    }

    private void updateFilters() {
        Predicate<RecordTableRow> predicate = tableRow -> {
            try {

                String searchString = searchTextField.getText();

                boolean startYear = startYearTextField.getText().length() != 4 ||
                        tableRow.getReleaseYear() >= Integer.parseInt(startYearTextField.getText());

                boolean endYear = endYearTextField.getText().length() != 4 ||
                        tableRow.getReleaseYear() <= Integer.parseInt(endYearTextField.getText());


                boolean search = searchString.isEmpty() ||
                        tableRow.getRenterName().toLowerCase().contains(searchString.toLowerCase()) ||
                        tableRow.getFilmName().toLowerCase().contains(searchString.toLowerCase());

                return startYear && endYear && search;
            }
            catch (Exception e) {
                e.printStackTrace();
                return true;
            }
        };
        DataRepository.getInstance().getFilteredList().setPredicate(predicate);

    }

    private void connect() {
        isConnected = manager.connect();
        if (isConnected) {
            connectButton.setDisable(true);
            connectButton.setText("Подключено");
        }
        manager.setListenerForSocketThread(this);
    }

    private void addRecord() {
        if (!isConnected) {
            showErrorDialog("Сначала подключитесь к серверу");
            return;
        }
        RecordAdditionDialogWindow window = new RecordAdditionDialogWindow((Stage) root.getScene().getWindow());
        window.show();
        RecordTableRow row = window.getRow();
        try {
            if (row != null) manager.addRecord(row);
        }
        catch (IOException e) {
            showErrorDialog(e.getMessage());
        }
    }

    private void closeRecord() {
        if (!isConnected) {
            showErrorDialog("Сначала подключитесь к серверу");
            return;
        }
        RecordTableRow row = mainTable.getSelectionModel().getSelectedItem();
        try {
            if (row == null) throw new IOException("Выберите запись для закрытия");
            else manager.setRecordClosed(row);
        }
        catch (IOException e) {
            showErrorDialog(e.getMessage());
        }
    }

    private void requestResults() {
        if (!isConnected) {
            showErrorDialog("Сначала подключитесь к серверу");
            return;
        }
        RequestDataDialogWindow window = new RequestDataDialogWindow((Stage) root.getScene().getWindow(), "Запрос отчета за период");
        window.show();
        RequestDataWithDatesDTO dto = window.getResultRequestDTO();
        try {
            if (dto != null) manager.sendResultsRequest(dto);
        }
        catch (IOException e) {
            showErrorDialog(e.getMessage());
        }
    }

    private void requestClosedRecords() {
        if (!isConnected) {
            showErrorDialog("Сначала подключитесь к серверу");
            return;
        }
        RequestDataDialogWindow window = new RequestDataDialogWindow((Stage) root.getScene().getWindow(), "Запрос закрытых записей за период");
        window.show();
        RequestDataWithDatesDTO dto = window.getResultRequestDTO();
        try {
            if (dto != null) manager.sendRequestForCompletedRecords(dto);
        }
        catch (IOException e) {
            showErrorDialog(e.getMessage());
        }
    }

    private void showErrorDialog(String msg) {
        ErrorDialog window = new ErrorDialog((Stage) root.getScene().getWindow(), msg);
        window.show();
    }

    @Override
    public void onServerDataReceived(Vector<RentRecordDTO> dtoVector) {
        Platform.runLater(() -> {
            ObservableList<RecordTableRow> list = FXCollections.observableArrayList();
            dtoVector.forEach(dto -> list.add(RecordTableRow.buildRecordRowFromDTO(dto)));
            ClosedRecordsDialogWindow window = new ClosedRecordsDialogWindow(list);
            window.show();
        });
    }

    @Override
    public void onServerDataReceived(ResultsDTO resultsDTO) {
        Platform.runLater(() -> {
            ResultsDialogWindow window = new ResultsDialogWindow(resultsDTO);
            window.show();
        });
    }
}
