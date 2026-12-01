package com.relief_system;

import java.util.UUID;

import com.model.ReliefRequest;
import com.model.ReliefRequestStatus;
import com.model.ReliefSystem;
import com.model.User;

import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

/**
 * Active task screen (prototype p38, p40, p41).
 * Shows the request the signed-in volunteer accepted and walks them through
 * Accepted -> On the way -> Arrived -> Done.
 */
public class ActiveTaskController {
    private static final String[] STEPS = { "Accepted", "On the way", "Arrived", "Done" };
    private static final String[][] PROBLEMS = {
            { "I can't reach the location", "Flooded or blocked road" },
            { "No one is there", "They may have already left" },
            { "They need more help", "More than I can give right now" },
            { "It isn't safe for me", "Downed lines, deep water, etc." } };

    // "Arrived" isn't a backend status, so remember it here for the session.
    private static UUID myTaskId;
    private static UUID arrivedAt;
    private static UUID needsFor;
    private static String stillNeeds;

    private final ReliefSystem facade = ReliefSystem.getInstance();
    private ReliefRequest request;
    private int problemChoice = -1;

    @FXML
    private VolunteerNavController navController;
    @FXML
    private VBox emptyPane;
    @FXML
    private Label emptyTitle;
    @FXML
    private Label emptyText;
    @FXML
    private VBox taskPane;
    @FXML
    private GridPane stepGrid;
    @FXML
    private Label requesterInitials;
    @FXML
    private Label requesterName;
    @FXML
    private Label addressLabel;
    @FXML
    private HBox phoneRow;
    @FXML
    private Label phoneLabel;
    @FXML
    private Label assistanceLabel;
    @FXML
    private Label peopleLabel;
    @FXML
    private Label descriptionLabel;
    @FXML
    private HBox reportSentNote;
    @FXML
    private Button stepButton;
    @FXML
    private VBox donePane;
    @FXML
    private Label doneText;
    @FXML
    private Label peopleHelped;
    @FXML
    private HBox needsNote;
    @FXML
    private Label needsText;
    @FXML
    private VBox escalatedPane;
    @FXML
    private VBox reportSheet;
    @FXML
    private VBox problemList;
    @FXML
    private Button sendReportButton;

    /** Called by DeliveryController so the done screen can show what they still need. */
    static void rememberStillNeeds(UUID requestId, String text) {
        needsFor = requestId;
        stillNeeds = text;
    }

    @FXML
    private void initialize() {
        navController.setActive(VolunteerNavController.ACTIVE_TASK);
        Ui.show(reportSheet, false);
        Ui.show(reportSentNote, false);
        buildProblemList();
        request = myTask();
        show();
    }

    /**
     * The selected request, but only if the signed-in volunteer accepted it.
     * If they opened a different request since, re-select the task they accepted.
     */
    private ReliefRequest myTask() {
        ReliefRequest selected = facade.getSelectedRequest();
        if (!isMine(selected) && myTaskId != null) {
            try {
                selected = facade.selectRequest(myTaskId);
            } catch (IllegalArgumentException e) {
                selected = null;
            }
        }
        if (!isMine(selected)) {
            return null;
        }
        myTaskId = selected.getId();
        return selected;
    }

    private boolean isMine(ReliefRequest candidate) {
        User me = facade.getCurrentUser();
        return candidate != null && me != null && candidate.getResponder() != null
                && candidate.getResponder().getId().equals(me.getId());
    }

    private void show() {
        ReliefRequestStatus status = request == null ? null : request.getStatus();
        boolean active = status == ReliefRequestStatus.ASSIGNED || status == ReliefRequestStatus.HELP_EN_ROUTE;
        boolean done = status == ReliefRequestStatus.COMPLETE;
        boolean escalated = status == ReliefRequestStatus.ESCALATED_TO_911;

        Ui.show(taskPane, active);
        Ui.show(donePane, done);
        Ui.show(escalatedPane, escalated);
        Ui.show(emptyPane, !active && !done && !escalated);

        if (request == null) {
            emptyTitle.setText("No active task");
            emptyText.setText("Accept a request and it will show up here.");
        } else if (status == ReliefRequestStatus.CANCELLED) {
            emptyTitle.setText("This task was cancelled");
            emptyText.setText("The person who asked for help cancelled their request.");
        } else if (!active && !done && !escalated) {
            emptyTitle.setText("No active task");
            emptyText.setText("This request is no longer active.");
        }

        if (active) {
            showTask();
        } else if (done) {
            showDone();
        }
    }

    private void showTask() {
        User requester = request.getSubmittedBy();
        requesterInitials.setText(requester == null ? "?" : Ui.initials(requester));
        requesterName.setText(shortName(requester));
        addressLabel.setText(request.getLocation() == null ? "Address not available"
                : request.getLocation().formatAddress());

        String phone = request.getContactPhone();
        phoneLabel.setText("Call " + phone);
        Ui.show(phoneRow, phone != null && !phone.isBlank());

        assistanceLabel.setText(request.getAssistance());
        peopleLabel.setText(RequestFormat.peopleAndPets(request)
                + (request.hasSpecialNeeds() ? " · Special needs" : ""));
        String description = request.getDescription();
        descriptionLabel.setText(description);
        Ui.show(descriptionLabel, description != null && !description.isBlank());

        if (request.getStatus() == ReliefRequestStatus.ASSIGNED) {
            buildSteps(0);
            stepButton.setText("I'm on my way");
        } else if (!request.getId().equals(arrivedAt)) {
            buildSteps(1);
            stepButton.setText("I've Arrived");
        } else {
            buildSteps(2);
            stepButton.setText("Confirm Delivery");
        }
    }

    private void showDone() {
        User me = facade.getCurrentUser();
        User requester = request.getSubmittedBy();
        String whose = requester == null ? "This" : requester.getFirstName() + "'s";
        doneText.setText("Thank you, " + me.getFirstName() + ". " + whose + " request is now marked complete.");
        peopleHelped.setText(String.valueOf(Math.max(1, request.getPeopleCount())));

        boolean noted = request.getId().equals(needsFor) && stillNeeds != null;
        needsText.setText(noted ? stillNeeds : "");
        Ui.show(needsNote, noted);
    }

    /** Draws the 4-step bar. Steps before {@code current} get a green check. */
    private void buildSteps(int current) {
        stepGrid.getChildren().clear();
        for (int i = 0; i < STEPS.length; i++) {
            StackPane circle = new StackPane();
            circle.getStyleClass().add("step-circle");
            if (i < current) {
                circle.getStyleClass().add("step-done");
                SVGPath check = new SVGPath();
                check.setContent("M1 5 L4 8 L10 1");
                check.getStyleClass().add("step-check");
                circle.getChildren().add(check);
            } else if (i == current) {
                circle.getStyleClass().add("step-current");
                Region dot = new Region();
                dot.getStyleClass().add("step-dot");
                circle.getChildren().add(dot);
            }

            Label text = new Label(STEPS[i]);
            text.getStyleClass().add("step-text");
            if (i <= current) {
                text.getStyleClass().add("step-text-on");
            }

            stepGrid.add(circle, i * 2, 0);
            stepGrid.add(text, i * 2, 1);
            GridPane.setHalignment(circle, HPos.CENTER);
            GridPane.setHalignment(text, HPos.CENTER);

            if (i < STEPS.length - 1) {
                Region line = new Region();
                line.getStyleClass().add("step-line");
                if (i < current) {
                    line.getStyleClass().add("step-line-done");
                }
                line.setMaxWidth(Double.MAX_VALUE);
                GridPane.setHgrow(line, Priority.ALWAYS);
                stepGrid.add(line, i * 2 + 1, 0);
            }
        }
    }

    private static String shortName(User user) {
        if (user == null) {
            return "Requester";
        }
        String last = user.getLastName() == null || user.getLastName().isEmpty() ? ""
                : " " + user.getLastName().charAt(0) + ".";
        return user.getFirstName() + last;
    }

    @FXML
    private void nextStep() {
        if (request.getStatus() == ReliefRequestStatus.ASSIGNED) {
            facade.respondToRequest(); // sets HELP_EN_ROUTE
        } else if (!request.getId().equals(arrivedAt)) {
            arrivedAt = request.getId(); // visual only
        } else {
            App.setRoot("delivery");
            return;
        }
        show();
    }

    // ---------- Report a problem (p41) ----------

    private void buildProblemList() {
        problemList.getChildren().clear();
        for (int i = 0; i < PROBLEMS.length; i++) {
            Circle radio = new Circle(9);
            radio.getStyleClass().add("problem-radio");
            Label title = new Label(PROBLEMS[i][0]);
            title.getStyleClass().add("problem-title");
            Label sub = new Label(PROBLEMS[i][1]);
            sub.getStyleClass().add("problem-sub");
            HBox option = new HBox(12, radio, new VBox(2, title, sub));
            option.setAlignment(Pos.CENTER_LEFT);
            option.getStyleClass().add("problem-option");
            int choice = i;
            option.setOnMouseClicked(event -> choose(choice));
            problemList.getChildren().add(option);
        }
    }

    private void choose(int choice) {
        problemChoice = choice;
        for (int i = 0; i < problemList.getChildren().size(); i++) {
            problemList.getChildren().get(i).getStyleClass().remove("selected");
            if (i == choice) {
                problemList.getChildren().get(i).getStyleClass().add("selected");
            }
        }
        sendReportButton.setDisable(false);
    }

    @FXML
    private void openReport() {
        problemChoice = -1;
        problemList.getChildren().forEach(node -> node.getStyleClass().remove("selected"));
        sendReportButton.setDisable(true);
        Ui.show(reportSheet, true);
    }

    @FXML
    private void closeReport() {
        Ui.show(reportSheet, false);
    }

    @FXML
    private void sendReport() {
        if (problemChoice < 0) {
            return;
        }
        facade.addRequestComment("Problem reported: " + PROBLEMS[problemChoice][0]
                + " (" + PROBLEMS[problemChoice][1] + ")");
        closeReport();
        Ui.show(reportSentNote, true);
    }

    @FXML
    private void call911() {
        facade.addRequestComment("Volunteer reported a life-threatening emergency");
        facade.escalateRequest();
        closeReport();
        show();
    }

    // ---------- Navigation ----------

    @FXML
    private void findRequest() {
        App.setRoot(VolunteerNavController.REQUESTS);
    }

    @FXML
    private void goHome() {
        App.setRoot(VolunteerNavController.HOME);
    }
}
