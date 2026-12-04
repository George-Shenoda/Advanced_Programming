package com.sportsclub.ui;

import java.net.URL;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Utility class for displaying borderless, rounded modal alert dialogs
 * (Error, Warning, and Success) styled via {@code style.css}.
 */
public class AlertHelper {

    private AlertHelper() {
    }

    /**
     * Displays an application-modal error dialog.
     *
     * @param title the bold header text of the alert
     * @param msg   the detailed error message to display
     */
    public static void showError(String title, String msg) {
        showError(null, title, msg);
    }

    /**
     * Displays an application-modal warning dialog.
     *
     * @param title the bold header text of the alert
     * @param msg   the detailed warning message to display
     */
    public static void showWarning(String title, String msg) {
        showWarning(null, title, msg);
    }

    /**
     * Displays an application-modal success dialog.
     *
     * @param title the bold header text of the alert
     * @param msg   the confirmation message to display
     */
    public static void showSuccess(String title, String msg) {
        showSuccess(null, title, msg);
    }

    /**
     * Displays an error dialog owned by a specific {@link Stage}.
     *
     * @param owner the parent stage, or {@code null} for application-level modality
     * @param title the bold header text of the alert
     * @param msg   the detailed error message to display
     */
    public static void showError(Stage owner, String title, String msg) {
        showDialog(owner, title, msg, "alert-error", "\u2715");
    }

    /**
     * Displays a warning dialog owned by a specific {@link Stage}.
     *
     * @param owner the parent stage, or {@code null} for application-level modality
     * @param title the bold header text of the alert
     * @param msg   the detailed warning message to display
     */
    public static void showWarning(Stage owner, String title, String msg) {
        showDialog(owner, title, msg, "alert-warning", "i");
    }

    /**
     * Displays a success dialog owned by a specific {@link Stage}.
     *
     * @param owner the parent stage, or {@code null} for application-level modality
     * @param title the bold header text of the alert
     * @param msg   the confirmation message to display
     */
    public static void showSuccess(Stage owner, String title, String msg) {
        showDialog(owner, title, msg, "alert-success", "\u2713");
    }

    private static void showDialog(Stage owner, String title, String msg,
                                   String variantClass, String iconSymbol) {
        Stage dialog = new Stage();
        dialog.initStyle(StageStyle.TRANSPARENT);
        dialog.setResizable(false);

        if (owner != null) {
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
        } else {
            dialog.initModality(Modality.APPLICATION_MODAL);
        }

        // Circular icon badge
        Circle circle = new Circle(18);
        circle.getStyleClass().add("alert-icon-circle");

        Label iconLb = new Label(iconSymbol);
        iconLb.getStyleClass().add("alert-icon-symbol");

        StackPane iconPane = new StackPane(circle, iconLb);
        iconPane.setMinSize(36, 36);
        iconPane.setMaxSize(36, 36);

        // Title and message
        Label titleLb = new Label(title);
        titleLb.getStyleClass().add("alert-title");

        Label msgLb = new Label(msg);
        msgLb.setWrapText(true);
        msgLb.getStyleClass().add("alert-message");

        VBox textBox = new VBox(5, titleLb, msgLb);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        // Close button
        Button closeBtn = new Button("\u2715");
        closeBtn.setMinSize(Button.USE_PREF_SIZE, Button.USE_PREF_SIZE);
        closeBtn.setCancelButton(true);
        closeBtn.setFocusTraversable(false);
        closeBtn.getStyleClass().add("alert-close-btn");
        closeBtn.setOnAction(e -> dialog.close());

        HBox contentBox = new HBox(14, iconPane, textBox, closeBtn);
        contentBox.setAlignment(Pos.TOP_LEFT);

        // Dismiss button
        Button okBtn = new Button("OK");
        okBtn.setDefaultButton(true);
        okBtn.getStyleClass().add("alert-ok-btn");
        okBtn.setOnAction(e -> dialog.close());

        HBox btnBox = new HBox(okBtn);
        btnBox.setAlignment(Pos.CENTER_RIGHT);

        // Card container
        VBox card = new VBox(16, contentBox, btnBox);
        card.setPadding(new Insets(18, 18, 18, 20));
        card.setPrefWidth(400);
        card.getStyleClass().addAll("alert-card", variantClass);

        // Drag support for borderless window
        double[] dragOffset = new double[2];
        card.setOnMousePressed(e -> {
            dragOffset[0] = e.getSceneX();
            dragOffset[1] = e.getSceneY();
        });
        card.setOnMouseDragged(e -> {
            dialog.setX(e.getScreenX() - dragOffset[0]);
            dialog.setY(e.getScreenY() - dragOffset[1]);
        });

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(16));
        wrapper.getStyleClass().add("alert-wrapper");

        Scene scene = new Scene(wrapper);
        scene.setFill(Color.TRANSPARENT);

        URL cssUrl = AlertHelper.class.getResource("style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        dialog.setScene(scene);
        dialog.showAndWait();
    }
}