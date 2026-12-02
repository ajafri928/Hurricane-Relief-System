package com.relief_system;

import java.time.LocalDateTime;

import com.model.ReliefRequest;
import com.model.ReliefRequestStatus;
import com.model.ReliefSystem;
import com.model.UrgencyTier;
import com.model.User;
import com.model.UserRole;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

final class Ui {
    private Ui() {
    }

    static void show(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    static void error(Control field, boolean error) {
        field.getStyleClass().remove("field-error");
        if (error) {
            field.getStyleClass().add("field-error");
        }
    }

    static Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setWrapText(true);
        return label;
    }

    static HBox chip(ReliefRequestStatus status) {
        RequestFormat.StatusChip chip = RequestFormat.chipFor(status);
        SVGPath icon = new SVGPath();
        icon.setContent(chip.icon());
        icon.getStyleClass().add("chip-icon");
        Label text = new Label(chip.text());
        text.getStyleClass().add("chip-text");
        HBox box = new HBox(6, icon, text);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().addAll("status-chip", "chip-small", chip.styleClass());
        return box;
    }

    static String submitted(ReliefRequest request) {
        LocalDateTime time = RequestFormat.parse(request.getCreatedAt());
        return time == null ? "Submitted: not available" : "Submitted " + RequestFormat.shortTime(time);
    }

    static String homeFor(User user) {
        if (!user.isResponder()) {
            return "home";
        }
        return user.getRoles().contains(UserRole.VICTIM) ? "choose-role" : "volunteer-home";
    }

    static String initials(User user) {
        String initials = "";
        for (String part : RequestFormat.fullName(user).split("\\s+")) {
            if (!part.isEmpty()) {
                initials += part.charAt(0);
            }
        }
        return initials.toUpperCase();
    }

    static Label urgency(UrgencyTier urgency) {
        String[] look = switch (urgency == null ? UrgencyTier.STANDARD : urgency) {
            case LIFE_THREATENING -> new String[] { "Critical", "urgency-critical" };
            case URGENT -> new String[] { "High", "urgency-high" };
            case STANDARD -> new String[] { "Medium", "urgency-medium" };
        };
        Label chip = new Label(look[0]);
        chip.getStyleClass().addAll("urgency-chip", look[1]);
        return chip;
    }

    static HBox requestCard(ReliefRequest request) {
        String details = RequestFormat.peopleAndPets(request);
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            details = request.getDescription() + " · " + details;
        }
        VBox text = new VBox(6, urgency(request.getUrgency()), label(request.getAssistance(), "field-heading"),
                label(details, "hint"));
        HBox.setHgrow(text, Priority.ALWAYS);
        SVGPath chevron = new SVGPath();
        chevron.setContent("M1 1 L6 6 L1 11");
        chevron.getStyleClass().add("chevron");
        HBox card = new HBox(12, text, chevron);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().addAll("white-card", "request-card");
        card.setOnMouseClicked(event -> {
            ReliefSystem.getInstance().selectRequest(request.getId());
            App.setRoot("volunteer-request");
        });
        return card;
    }
}
