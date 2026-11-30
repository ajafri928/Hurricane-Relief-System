package com.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import model.*;

public class CreateController {

    @FXML
    private Button secondaryButton;

    @FXML 
    private TextField txt_password;

    @FXML
    private TextField txt_username;

    @FXML
    void login(ActionEvent event) {
        String userName = txt_username.getText();
        String password = txt_password.getText();
        System.out.println("Your name is " + userName + "pass " + password);
    }

}
