package com.relief_system;

import java.util.ArrayList;

import com.model.EmergencyContact;
import com.model.Location;
import com.model.ReliefManagement;
import com.model.ReliefRequest;
import com.model.ReliefRequestStatus;
import com.model.ReliefSystem;
import com.model.User;
import com.model.VolunteerRole;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Volunteer profile screen (prototype p43). Same info as the victim profile
 * (contact, emergency contacts, sign out) plus volunteer stats, skill and task history.
 */
public class VolunteerProfileController {
    private final ReliefSystem facade = ReliefSystem.getInstance();

    @FXML
    private VolunteerNavController navController;
    @FXML
    private Label initialsLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label verifiedChip;
    @FXML
    private Label peopleLabel;
    @FXML
    private Label tasksLabel;
    @FXML
    private Label activeLabel;
    @FXML
    private FlowPane skillsPane;
    @FXML
    private Label phoneLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private VBox historyList;
    @FXML
    private Label noHistoryLabel;
    @FXML
    private VBox contactList;
    @FXML
    private Label noContactsLabel;

    @FXML
    private void initialize() {
        navController.setActive(VolunteerNavController.PROFILE);
        User user = facade.getCurrentUser();
        if (user == null) {
            return;
        }

        initialsLabel.setText(Ui.initials(user));
        nameLabel.setText(RequestFormat.fullName(user));
        Ui.show(verifiedChip, user.isResponder());

        showStats(user);

        Label skill = new Label(skillName(user.getSpecialty()));
        skill.getStyleClass().add("skill-chip");
        skillsPane.getChildren().add(skill);

        String phone = user.getContactPhone();
        phoneLabel.setText(phone == null || phone.isBlank() ? "Not available" : phone);
        Location home = user.getLocation();
        addressLabel.setText(home == null ? "Not available" : home.formatAddress());

        for (EmergencyContact contact : user.getEmergencyContacts()) {
            String relationship = contact.getRelationship() == null || contact.getRelationship().isBlank() ? ""
                    : " · " + contact.getRelationship();
            contactList.getChildren().add(new VBox(2, Ui.label(contact.getName() + relationship, "field-heading"),
                    Ui.label(contact.getPhone(), "hint")));
        }
        Ui.show(noContactsLabel, user.getEmergencyContacts().isEmpty());
    }

    /** Counts the requests this volunteer accepted. */
    private void showStats(User user) {
        int people = 0;
        int done = 0;
        int active = 0;
        ArrayList<ReliefRequest> history = new ArrayList<>();
        for (ReliefRequest request : ReliefManagement.getInstance().getReliefRequests()) {
            User responder = request.getResponder();
            if (responder == null || !responder.getId().equals(user.getId())) {
                continue;
            }
            ReliefRequestStatus status = request.getStatus();
            if (status == ReliefRequestStatus.COMPLETE) {
                done++;
                people += Math.max(1, request.getPeopleCount());
                history.add(request);
            } else if (status == ReliefRequestStatus.ESCALATED_TO_911) {
                history.add(request);
            } else if (status == ReliefRequestStatus.ASSIGNED || status == ReliefRequestStatus.HELP_EN_ROUTE) {
                active++;
            }
        }
        peopleLabel.setText(String.valueOf(people));
        tasksLabel.setText(String.valueOf(done));
        activeLabel.setText(String.valueOf(active));

        for (ReliefRequest request : history) {
            VBox text = new VBox(2, Ui.label(request.getAssistance(), "field-heading"),
                    Ui.label(RequestFormat.displayId(request.getId()), "hint"));
            HBox.setHgrow(text, Priority.ALWAYS);
            HBox row = new HBox(10, text, Ui.chip(request.getStatus()));
            row.setAlignment(Pos.CENTER_LEFT);
            historyList.getChildren().add(row);
        }
        Ui.show(noHistoryLabel, history.isEmpty());
    }

    private static String skillName(VolunteerRole role) {
        if (role == null) {
            return "General help";
        }
        return switch (role) {
            case TRANSPORTATION -> "Transportation";
            case GENERAL -> "General help";
            case CPR_CERTIFIED -> "First aid / CPR";
            case EMS -> "EMS";
        };
    }

    @FXML
    private void signOut() {
        facade.signOut();
        App.setRoot("welcome");
    }
}
