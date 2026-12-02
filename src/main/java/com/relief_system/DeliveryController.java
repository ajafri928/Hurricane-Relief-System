package com.relief_system;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import com.model.ReliefRequest;
import com.model.ReliefRequestStatus;
import com.model.ReliefSystem;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

/**
 * Confirm delivery screen (prototype p39). Opened from the active task once
 * the volunteer taps "I've Arrived" and then "Confirm Delivery".
 */
public class DeliveryController {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a");

    private final ReliefSystem facade = ReliefSystem.getInstance();
    private ReliefRequest request;

    @FXML
    private Label arrivedLabel;
    @FXML
    private VBox itemList;
    @FXML
    private TextArea needsArea;
    @FXML
    private CheckBox safeSwitch;
    @FXML
    private Button completeButton;

    @FXML
    private void initialize() {
        request = facade.getSelectedRequest();
        if (request == null) {
            return;
        }
        String address = request.getLocation() == null ? "" : request.getLocation().formatAddress() + " · ";
        arrivedLabel.setText(address + TIME.format(LocalTime.now()));

        // No item data in the backend, so list the kinds of help they asked for.
        String assistance = request.getAssistance() == null ? "" : request.getAssistance();
        for (String item : assistance.split(",")) {
            if (!item.isBlank()) {
                itemList.getChildren().add(checkBox(item.trim(), true));
            }
        }
        itemList.getChildren().add(checkBox("Shelter info", false));
    }

    private static CheckBox checkBox(String text, boolean selected) {
        CheckBox box = new CheckBox(text);
        box.setSelected(selected);
        box.getStyleClass().add("field-heading");
        return box;
    }

    @FXML
    private void safetyChanged() {
        completeButton.setText(safeSwitch.isSelected() ? "Mark Complete" : "Alert Response Team");
    }

    @FXML
    private void complete() {
        if (request == null) {
            back();
            return;
        }

        ArrayList<String> delivered = new ArrayList<>();
        for (Node node : itemList.getChildren()) {
            if (node instanceof CheckBox box && box.isSelected()) {
                delivered.add(box.getText());
            }
        }
        if (!delivered.isEmpty()) {
            facade.addRequestComment("Delivered: " + String.join(", ", delivered));
        }

        String note = needsArea.getText() == null ? "" : needsArea.getText().trim();
        if (!note.isEmpty()) {
            facade.addRequestComment("Still needs: " + note);
            ActiveTaskController.rememberStillNeeds(request.getId(), note);
        }

        if (safeSwitch.isSelected()) {
            // NOT completeRequest(): that one only allows shelter managers.
            facade.updateRequestStatus(ReliefRequestStatus.COMPLETE);
        } else {
            facade.addRequestComment("Volunteer reported that not everyone is safe");
            facade.escalateRequest();
        }
        App.setRoot(VolunteerNavController.ACTIVE_TASK);
    }

    @FXML
    private void back() {
        App.setRoot(VolunteerNavController.ACTIVE_TASK);
    }
}
