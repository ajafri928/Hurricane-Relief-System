package com.relief_system;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

public class VolunteerNavController {
    public static final String HOME = "volunteer-home";
    public static final String REQUESTS = "nearby-requests";
    public static final String ACTIVE_TASK = "active-task";
    public static final String SHELTERS = "shelters";
    public static final String PROFILE = "volunteer-profile";

    @FXML
    private VBox homeTab;
    @FXML
    private VBox requestsTab;
    @FXML
    private VBox taskTab;
    @FXML
    private VBox sheltersTab;
    @FXML
    private VBox profileTab;

    public void setActive(String screen) {
        for (VBox tab : new VBox[] { homeTab, requestsTab, taskTab, sheltersTab, profileTab }) {
            tab.getStyleClass().remove("nav-active");
            if (screen.equals(tab.getUserData())) {
                tab.getStyleClass().add("nav-active");
            }
        }
    }

    @FXML
    private void go(MouseEvent event) {
        App.setRoot((String) ((Node) event.getSource()).getUserData());
    }
}
