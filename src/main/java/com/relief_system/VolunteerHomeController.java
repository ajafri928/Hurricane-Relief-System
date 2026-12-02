package com.relief_system;

import java.util.ArrayList;

import com.model.ReliefRequest;
import com.model.ReliefSystem;
import com.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class VolunteerHomeController {
    private static boolean available = true;

    @FXML
    private VolunteerNavController navController;
    @FXML
    private Label greetingLabel;
    @FXML
    private Label initialsLabel;
    @FXML
    private HBox availabilityCard;
    @FXML
    private Label availabilityTitle;
    @FXML
    private Label availabilityText;
    @FXML
    private CheckBox availableSwitch;
    @FXML
    private VBox requestsSection;
    @FXML
    private VBox requestList;
    @FXML
    private Label noRequestsLabel;
    @FXML
    private VBox offDutySection;

    @FXML
    private void initialize() {
        navController.setActive(VolunteerNavController.HOME);
        User user = ReliefSystem.getInstance().getCurrentUser();
        greetingLabel.setText("Hi, " + user.getFirstName());
        initialsLabel.setText(Ui.initials(user));
        ArrayList<ReliefRequest> requests = ReliefSystem.getInstance().listOpenRequests();
        for (ReliefRequest request : requests.subList(0, Math.min(3, requests.size()))) {
            requestList.getChildren().add(Ui.requestCard(request));
        }
        Ui.show(noRequestsLabel, requests.isEmpty());
        showAvailability();
    }

    private void showAvailability() {
        availableSwitch.setSelected(available);
        availabilityTitle.setText(available ? "You're available" : "You're off duty");
        availabilityText.setText(available ? "Showing open requests" : "You won't get new requests");
        availabilityCard.getStyleClass().remove("available");
        if (available) {
            availabilityCard.getStyleClass().add("available");
        }
        Ui.show(requestsSection, available);
        Ui.show(offDutySection, !available);
    }

    @FXML
    private void toggleAvailable() {
        available = availableSwitch.isSelected();
        showAvailability();
    }

    @FXML
    private void goAvailable() {
        available = true;
        showAvailability();
    }

    @FXML
    private void seeAll() {
        App.setRoot(VolunteerNavController.REQUESTS);
    }
}
