module ru.nstu.filmsrentapplication {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports ru.nstu.filmsrentapplication.Client;
    opens ru.nstu.filmsrentapplication.Client to javafx.fxml;
    exports ru.nstu.filmsrentapplication.Client.Management;
    opens ru.nstu.filmsrentapplication.Client.Management to javafx.fxml;
    exports ru.nstu.filmsrentapplication.Exchange;
}