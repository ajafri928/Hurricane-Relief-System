package com.relief_system;

import com.model.ReliefSystem;

import javafx.fxml.FXML;

public class ChooseRoleController {
    @FXML
    private void needHelp() {
        App.setRoot("home");
    }

    @FXML
    private void volunteer() {
        App.setRoot(ReliefSystem.getInstance().getCurrentUser() == null ? "volunteer-signup" : "volunteer-home");
    }

    @FXML
    private void logIn() {
        App.setRoot("login");
    }
}
