package com.relief_system;

import java.time.Duration;
import java.time.LocalDateTime;

import com.model.HurricaneEvent;
import com.model.ReliefSystem;
import com.model.User;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Hurricane tracker screen (prototype p21). Only shows the fields that have data.
 * Open it with {@link #open(String)} so the back arrow knows where to return.
 */
public class HurricaneTrackerController {
    private static String backTo = NavController.HOME;

    private final ReliefSystem facade = ReliefSystem.getInstance();

    @FXML
    private Label titleLabel;
    @FXML
    private VBox noStormPane;
    @FXML
    private VBox stormPane;
    @FXML
    private Label categoryChip;
    @FXML
    private HBox statsRow;
    @FXML
    private VBox locationCard;
    @FXML
    private Label locationLabel;
    @FXML
    private VBox pathCard;
    @FXML
    private Label pathLabel;
    @FXML
    private VBox datesCard;
    @FXML
    private Label datesLabel;
    @FXML
    private HBox limitedNote;
    @FXML
    private HBox footer;

    /**
     * Opens the tracker.
     *
     * @param from the screen to go back to (e.g. "home" or "alerts")
     */
    public static void open(String from) {
        backTo = from;
        App.setRoot("hurricane-tracker");
    }

    @FXML
    private void initialize() {
        User user = facade.getCurrentUser();
        Ui.show(footer, user != null && !user.isResponder());

        HurricaneEvent hurricane = facade.getActiveHurricane();
        Ui.show(noStormPane, hurricane == null);
        Ui.show(stormPane, hurricane != null);
        if (hurricane == null) {
            titleLabel.setText("Hurricane tracker");
            return;
        }

        titleLabel.setText(hurricane.getName());
        categoryChip.setText("Category " + hurricane.getCategory() + " · " + titleCase(hurricane.getStatus()));

        if (hurricane.getWindSpeed() > 0) {
            addStat(String.format("%.0f mph", hurricane.getWindSpeed()), "Max winds");
        }
        if (hasText(hurricane.getDirection())) {
            addStat(hurricane.getDirection(), "Moving");
        }
        LocalDateTime eta = hurricane.getEstimatedArrivalTime();
        if (eta != null) {
            long hours = Duration.between(LocalDateTime.now(), eta).toHours();
            addStat(hours > 0 ? hours + " hrs" : "Now", "Until landfall");
        }
        Ui.show(statsRow, !statsRow.getChildren().isEmpty());

        boolean hasLocation = hurricane.getLocation() != null;
        if (hasLocation) {
            locationLabel.setText(hurricane.getLocation().formatAddress());
        }
        Ui.show(locationCard, hasLocation);

        boolean hasPath = hasText(hurricane.getPath());
        pathLabel.setText(hasPath ? hurricane.getPath() : "");
        Ui.show(pathCard, hasPath);

        String dates = "";
        if (hasText(hurricane.getStartDate())) {
            dates = "Started " + hurricane.getStartDate();
        }
        if (hasText(hurricane.getEndDate())) {
            dates += (dates.isEmpty() ? "" : "\n") + "Ends " + hurricane.getEndDate();
        }
        datesLabel.setText(dates);
        Ui.show(datesCard, !dates.isEmpty());

        boolean anyDetails = !statsRow.getChildren().isEmpty() || hasLocation || hasPath || !dates.isEmpty();
        Ui.show(limitedNote, !anyDetails);
    }

    private void addStat(String value, String label) {
        if (!statsRow.getChildren().isEmpty()) {
            Region divider = new Region();
            divider.getStyleClass().add("stat-divider");
            statsRow.getChildren().add(divider);
        }
        VBox stat = new VBox(2, Ui.label(value, "stat-number"), Ui.label(label, "stat-label"));
        stat.setAlignment(Pos.CENTER);
        stat.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(stat, Priority.ALWAYS);
        statsRow.getChildren().add(stat);
    }

    private static boolean hasText(String text) {
        return text != null && !text.isBlank();
    }

    private static String titleCase(String text) {
        if (!hasText(text)) {
            return "";
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    @FXML
    private void back() {
        App.setRoot(backTo);
    }

    @FXML
    private void findShelter() {
        App.setRoot("shelters");
    }

    @FXML
    private void getHelp() {
        App.setRoot(NavController.GET_HELP);
    }
}
