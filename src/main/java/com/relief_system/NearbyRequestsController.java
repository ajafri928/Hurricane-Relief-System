package com.relief_system;

import java.util.ArrayList;

import com.model.ReliefRequest;
import com.model.ReliefSystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class NearbyRequestsController {
    private final ArrayList<ReliefRequest> requests = ReliefSystem.getInstance().listOpenRequests();
    private Button selected;

    @FXML
    private VolunteerNavController navController;
    @FXML
    private Button allChip;
    @FXML
    private VBox requestList;
    @FXML
    private Label emptyLabel;

    @FXML
    private void initialize() {
        navController.setActive(VolunteerNavController.REQUESTS);
        allChip.setText("All (" + requests.size() + ")");
        selected = allChip;
        show("ALL");
    }

    @FXML
    private void filter(ActionEvent event) {
        selected.getStyleClass().remove("selected");
        selected = (Button) event.getSource();
        selected.getStyleClass().add("selected");
        show((String) selected.getUserData());
    }

    private void show(String urgency) {
        requestList.getChildren().clear();
        for (ReliefRequest request : requests) {
            if (urgency.equals("ALL") || urgency.equals(String.valueOf(request.getUrgency()))) {
                requestList.getChildren().add(Ui.requestCard(request));
            }
        }
        Ui.show(emptyLabel, requestList.getChildren().isEmpty());
    }
}
