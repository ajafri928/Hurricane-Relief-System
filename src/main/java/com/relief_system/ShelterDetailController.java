package com.relief_system;

import com.model.ReliefSystem;
import com.model.Shelter;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ShelterDetailController {
    @FXML
    private Label nameLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private HBox statusRow;
    @FXML
    private Label distanceLabel;
    @FXML
    private Label filledLabel;
    @FXML
    private FlowPane serviceList;
    @FXML
    private VBox amenitiesCard;
    @FXML
    private FlowPane amenityList;

    @FXML
    private void initialize() {
        Shelter shelter = ReliefSystem.getInstance().getSelectedShelter();
        nameLabel.setText(shelter.getName());
        addressLabel.setText(shelter.getLocation().formatAddress());
        statusRow.getChildren().add(0, SheltersController.status(shelter));
        Double miles = SheltersController.MILES.get(shelter.getId());
        distanceLabel.setText(miles == null || miles < 0 ? "" : String.format("%.1f mi away", miles));
        filledLabel.setText(shelter.getOccupancy() + " of " + shelter.getCapacity());
        addService(shelter.isPetFriendly(), "Pet friendly");
        addService(shelter.isAccessible(), "Wheelchair accessible");
        addService(shelter.hasMedicalStaff(), "Medical staff");
        addService(shelter.hasVetStaff(), "Vet staff");
        if (serviceList.getChildren().isEmpty()) {
            serviceList.getChildren().add(Ui.label("None listed", "hint"));
        }
        for (String amenity : shelter.getAmenities()) {
            amenityList.getChildren().add(Ui.label(amenity, "info-chip"));
        }
        Ui.show(amenitiesCard, !shelter.getAmenities().isEmpty());
    }

    private void addService(boolean offered, String name) {
        if (offered) {
            serviceList.getChildren().add(Ui.label(name, "info-chip"));
        }
    }

    @FXML
    private void back() {
        App.setRoot("shelters");
    }
}
