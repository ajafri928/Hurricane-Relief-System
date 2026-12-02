package com.relief_system;

import com.model.Location;
import com.model.ReliefSystem;
import com.model.User;
import com.model.UserRole;
import com.model.VolunteerRole;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class VolunteerSignupController {
    private static final String[] STEP_NAMES = { "Your account", "Your skills", "Verify ID" };

    private final ReliefSystem facade = ReliefSystem.getInstance();
    private int step;
    private int firstStep;
    private Button vehicle;

    @FXML
    private Region progress1;
    @FXML
    private Region progress2;
    @FXML
    private Region progress3;
    @FXML
    private Label stepLabel;
    @FXML
    private Label errorLabel;
    @FXML
    private VBox accountPane;
    @FXML
    private VBox skillsPane;
    @FXML
    private VBox idPane;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField addressField;
    @FXML
    private TextField cityField;
    @FXML
    private TextField stateField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button firstAidButton;
    @FXML
    private Button medicalButton;
    @FXML
    private Button noVehicleButton;
    @FXML
    private Button continueButton;

    @FXML
    private void initialize() {
        vehicle = noVehicleButton;
        firstStep = facade.getCurrentUser() == null ? 1 : 2;
        show(firstStep);
    }

    private void show(int next) {
        step = next;
        Ui.show(accountPane, step == 1);
        Ui.show(skillsPane, step == 2);
        Ui.show(idPane, step == 3);
        Ui.show(errorLabel, false);
        Region[] bars = { progress1, progress2, progress3 };
        for (int i = 0; i < bars.length; i++) {
            bars[i].getStyleClass().remove("progress-done");
            if (i < step) {
                bars[i].getStyleClass().add("progress-done");
            }
        }
        stepLabel.setText("Step " + step + " of 3 · " + STEP_NAMES[step - 1]);
        continueButton.setText(step == 3 ? "Finish" : "Continue");
    }

    @FXML
    private void next() {
        if (step == 1 && !createAccount()) {
            return;
        }
        if (step < 3) {
            show(step + 1);
            return;
        }
        User user = facade.getCurrentUser();
        if (!user.getRoles().contains(UserRole.VOLUNTEER)) {
            user.getRoles().add(UserRole.VOLUNTEER);
        }
        user.setSpecialty(specialty());
        App.setRoot("volunteer-home");
    }

    private boolean createAccount() {
        boolean missing = false;
        for (TextField field : new TextField[] { firstNameField, lastNameField, usernameField, phoneField,
                addressField, cityField, stateField, passwordField }) {
            boolean empty = field.getText().isBlank();
            Ui.error(field, empty);
            missing |= empty;
        }
        if (missing) {
            return error("Please fill in every field.");
        }
        String state = stateField.getText().trim();
        if (!state.matches("[A-Za-z]{2}")) {
            Ui.error(stateField, true);
            return error("State must be 2 letters, like SC.");
        }
        if (passwordField.getText().length() < 8) {
            Ui.error(passwordField, true);
            return error("Your password must be at least 8 characters.");
        }

        String username = usernameField.getText().trim();
        Location home = new Location(addressField.getText().trim(), cityField.getText().trim(), state.toUpperCase(), "");
        User user = facade.registerUser(username, firstNameField.getText().trim(), lastNameField.getText().trim(),
                passwordField.getText(), home);
        if (user == null) {
            Ui.error(usernameField, true);
            return error("That username is already taken.");
        }
        user.setContactPhone(phoneField.getText().trim());
        facade.signIn(username, passwordField.getText());
        firstStep = 2;
        return true;
    }

    private boolean error(String message) {
        errorLabel.setText(message);
        Ui.show(errorLabel, true);
        return false;
    }

    private VolunteerRole specialty() {
        if (medicalButton.getStyleClass().contains("selected")) {
            return VolunteerRole.EMS;
        }
        if (firstAidButton.getStyleClass().contains("selected")) {
            return VolunteerRole.CPR_CERTIFIED;
        }
        return vehicle == noVehicleButton ? VolunteerRole.GENERAL : VolunteerRole.TRANSPORTATION;
    }

    @FXML
    private void toggleChip(ActionEvent event) {
        Button chip = (Button) event.getSource();
        if (!chip.getStyleClass().remove("selected")) {
            chip.getStyleClass().add("selected");
        }
    }

    @FXML
    private void pickVehicle(ActionEvent event) {
        vehicle.getStyleClass().remove("selected");
        vehicle = (Button) event.getSource();
        vehicle.getStyleClass().add("selected");
    }

    @FXML
    private void back() {
        if (step > firstStep) {
            show(step - 1);
        } else {
            close();
        }
    }

    @FXML
    private void close() {
        User user = facade.getCurrentUser();
        App.setRoot(user == null ? "welcome" : Ui.homeFor(user));
    }
}
