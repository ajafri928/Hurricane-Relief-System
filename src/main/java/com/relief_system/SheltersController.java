package com.relief_system;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.model.Location;
import com.model.ReliefSystem;
import com.model.Shelter;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.web.WebView;

public class SheltersController {
    static final Map<UUID, Double> MILES = new ConcurrentHashMap<>();

    private final ReliefSystem facade = ReliefSystem.getInstance();
    private final ArrayList<Shelter> shelters = new ArrayList<>(facade.getShelters());

    @FXML
    private HBox nav;
    @FXML
    private NavController navController;
    @FXML
    private HBox volunteerNav;
    @FXML
    private VolunteerNavController volunteerNavController;
    @FXML
    private WebView map;
    @FXML
    private VBox shelterList;

    @FXML
    private void initialize() {
        boolean volunteer = facade.getCurrentUser().isResponder();
        Ui.show(nav, !volunteer);
        Ui.show(volunteerNav, volunteer);
        navController.setActive(NavController.ALERTS);
        volunteerNavController.setActive(VolunteerNavController.SHELTERS);
        map.getEngine().setOnAlert(event -> open(UUID.fromString(event.getData())));
        map.getEngine().loadContent(mapPage());
        showList();
        Thread thread = new Thread(this::findDistances);
        thread.setDaemon(true);
        thread.start();
    }

    private void findDistances() {
        for (Shelter shelter : shelters) {
            if (!MILES.containsKey(shelter.getId())) {
                MILES.put(shelter.getId(), facade.milesToShelter(shelter));
                Platform.runLater(this::showList);
            }
        }
    }

    private void showList() {
        shelters.sort(Comparator.comparingDouble(shelter -> {
            double miles = MILES.getOrDefault(shelter.getId(), -1.0);
            return miles < 0 ? Double.MAX_VALUE : miles;
        }));
        shelterList.getChildren().clear();
        for (Shelter shelter : shelters) {
            shelterList.getChildren().add(card(shelter));
        }
    }

    private HBox card(Shelter shelter) {
        Double miles = MILES.get(shelter.getId());
        String distance = miles == null ? "Finding distance…" : miles < 0 ? "Distance unavailable" : String.format("%.1f mi", miles);
        HBox status = new HBox(8, status(shelter), Ui.label(distance, "hint"));
        status.setAlignment(Pos.CENTER_LEFT);
        VBox text = new VBox(6, Ui.label(shelter.getName(), "field-heading"),
                Ui.label(shelter.getLocation().formatAddress(), "hint"), status);
        HBox.setHgrow(text, Priority.ALWAYS);
        SVGPath chevron = new SVGPath();
        chevron.setContent("M1 1 L6 6 L1 11");
        chevron.getStyleClass().add("chevron");
        HBox card = new HBox(12, text, chevron);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().addAll("white-card", "request-card");
        card.setOnMouseClicked(event -> open(shelter.getId()));
        return card;
    }

    static Label status(Shelter shelter) {
        String[] look = switch (String.valueOf(shelter.getOperationalStatus())) {
            case "OPEN" -> new String[] { shelter.getAvailableSpace() + " spots open", "shelter-open" };
            case "AT_CAPACITY" -> new String[] { "Full", "shelter-full" };
            default -> new String[] { "Closed", "shelter-closed" };
        };
        Label chip = new Label(look[0]);
        chip.getStyleClass().addAll("info-chip", look[1]);
        return chip;
    }

    private void open(UUID id) {
        facade.selectShelter(id);
        App.setRoot("shelter-detail");
    }

    private String mapPage() {
        StringBuilder pins = new StringBuilder();
        for (Shelter shelter : shelters) {
            Location place = shelter.getLocation();
            pins.append("pin(").append(place.getLatitude()).append(",").append(place.getLongitude())
                    .append(",'").append(shelter.getId()).append("','")
                    .append(shelter.getName().replace("'", "\\'")).append("');");
        }
        Location home = facade.getCurrentUser().getLocation();
        if (home != null && home.getLatitude() != 0) {
            pins.append("me(").append(home.getLatitude()).append(",").append(home.getLongitude()).append(");");
        }
        return """
                <html><head>
                <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
                <script>L_DISABLE_3D = true;</script>
                <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                <style>html, body, #map { margin: 0; height: 100%; }</style>
                </head><body><div id="map"></div><script>
                var map = L.map('map', { zoomControl: false, zoomAnimation: false, fadeAnimation: false, markerZoomAnimation: false });
                L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}',
                    { attribution: 'Tiles &copy; Esri' }).addTo(map);
                var bounds = [];
                function pin(lat, lng, id, name) {
                    L.circleMarker([lat, lng], { radius: 9, color: '#ffffff', weight: 2, fillColor: '#c62828', fillOpacity: 1 })
                        .addTo(map).bindTooltip(name).on('click', function () { alert(id); });
                    bounds.push([lat, lng]);
                }
                function me(lat, lng) {
                    L.circleMarker([lat, lng], { radius: 7, color: '#ffffff', weight: 2, fillColor: '#1f4e9c', fillOpacity: 1 })
                        .addTo(map).bindTooltip('You');
                    bounds.push([lat, lng]);
                }
                PINS
                map.fitBounds(bounds, { padding: [24, 24] });
                setTimeout(function () { map.invalidateSize(); map.fitBounds(bounds, { padding: [24, 24] }); }, 300);
                </script></body></html>
                """.replace("PINS", pins);
    }
}
