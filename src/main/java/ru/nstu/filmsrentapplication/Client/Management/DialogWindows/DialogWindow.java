package ru.nstu.filmsrentapplication.Client.Management.DialogWindows;

import javafx.stage.Modality;
import javafx.stage.Stage;

public abstract class DialogWindow {
    Stage stage;

    public DialogWindow(Stage owner, String title) {
        this(title);
        setOwner(owner);
    }

    public DialogWindow(String title) {
        stage = new Stage();
        stage.setTitle(title);
    }

    public void show() {
        stage.showAndWait();
    }

    public void setOwner(Stage owner) {
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(owner);
    }
}