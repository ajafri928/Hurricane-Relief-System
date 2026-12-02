package com.relief_system;

import java.util.ArrayList;

import com.model.ReliefRequest;
import com.model.ReliefRequestStatus;
import com.model.ReliefSystem;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class VolunteerRequestController {
    private final ReliefSystem facade = ReliefSystem.getInstance();
    private ReliefRequest request;

    @FXML
    private HBox nav;
    @FXML
    private VolunteerNavController navController;
    @FXML
    private Label titleLabel;
    @FXML
    private VBox detailPane;
    @FXML
    private HBox urgencyBox;
    @FXML
    private Label postedLabel;
    @FXML
    private Label assistanceLabel;
    @FXML
    private Label reasonLabel;
    @FXML
    private Label peopleLabel;
    @FXML
    private Label needsLabel;
    @FXML
    private VBox messageCard;
    @FXML
    private Label messageLabel;
    @FXML
    private VBox takenPane;
    @FXML
    private Label takenText;
    @FXML
    private VBox otherList;
    @FXML
    private HBox actionBar;

    @FXML
    private void initialize() {
        navController.setActive(VolunteerNavController.REQUESTS);
        request = facade.getSelectedRequest();
        titleLabel.setText("Request " + RequestFormat.displayId(request.getId()));
        urgencyBox.getChildren().add(Ui.urgency(request.getUrgency()));
        postedLabel.setText(Ui.submitted(request));
        assistanceLabel.setText(request.getAssistance());
        reasonLabel.setText(facade.explainRecommendation(request));
        Ui.show(reasonLabel, !reasonLabel.getText().isEmpty());
        peopleLabel.setText(RequestFormat.peopleAndPets(request));
        needsLabel.setText(request.hasSpecialNeeds() ? "Yes" : "None");
        String message = request.getDescription();
        messageLabel.setText(message);
        Ui.show(messageCard, message != null && !message.isBlank());
        showTaken(request.getStatus() != ReliefRequestStatus.SUBMITTED);
    }

    private void showTaken(boolean taken) {
        Ui.show(detailPane, !taken);
        Ui.show(actionBar, !taken);
        Ui.show(takenPane, taken);
        Ui.show(nav, taken);
        if (!taken) {
            return;
        }
        takenText.setText(request.getResponder() == null ? "This request is no longer open."
                : "Another volunteer accepted this request. Thanks for jumping in!");
        ArrayList<ReliefRequest> open = facade.listOpenRequests();
        for (ReliefRequest other : open.subList(0, Math.min(2, open.size()))) {
            otherList.getChildren().add(Ui.requestCard(other));
        }
    }

    @FXML
    private void accept() {
        if (request.getStatus() != ReliefRequestStatus.SUBMITTED) {
            showTaken(true);
            return;
        }
        facade.claimRequest();
        App.setRoot(VolunteerNavController.ACTIVE_TASK);
    }

    @FXML
    private void back() {
        App.setRoot(VolunteerNavController.REQUESTS);
    }
}
