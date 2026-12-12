package com.sportsclub.ui;

import com.sportsclub.exceptions.DuplicateIdException;
import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.exceptions.ScheduleConflictException;
import com.sportsclub.model.Coach;
import com.sportsclub.model.Schedule;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.service.ClubManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * JavaFX screen for creating training schedules, checking conflicts,
 * sorting chronologically, and removing sessions via {@link ClubManager}.
 */
public class SchedulesView {

    private final ClubManager clubManager;
    private final ObservableList<Schedule> rows = FXCollections.observableArrayList();
    private final ObservableList<SportsActivity> activityOptions = FXCollections.observableArrayList();
    private final ObservableList<Coach> coachOptions = FXCollections.observableArrayList();
    private final VBox root;

    private final TextField scheduleIdField = new TextField();
    private final ComboBox<SportsActivity> activityPicker = new ComboBox<>(activityOptions);
    private final ComboBox<Coach> coachPicker = new ComboBox<>(coachOptions);
    private final ComboBox<String> dayBox = new ComboBox<>();
    private final TextField startTimeField = new TextField("14:00");
    private final TextField endTimeField = new TextField("16:00");
    private final TextField locationField = new TextField();

    private final Label statusLabel = new Label();
    private final TableView<Schedule> table = new TableView<>();

    public SchedulesView(ClubManager clubManager) {
        if (clubManager == null) {
            throw new IllegalArgumentException("ClubManager cannot be null.");
        }
        this.clubManager = clubManager;
        this.root = buildView();
        refresh();
    }

    public Node getView() {
        return root;
    }

    public final void refresh() {
        rows.setAll(clubManager.getSchedules());
        activityOptions.setAll(clubManager.getActivities());
        coachOptions.setAll(clubManager.getCoaches());
    }

    private VBox buildView() {
        Label heading = new Label("Training Schedules");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label("Schedule sessions with automatic overlap checks for venues and coaches.");
        subtitle.getStyleClass().add("page-subtitle");

        VBox formCard = buildFormCard();
        VBox tableCard = buildTableCard();

        HBox body = new HBox(16, formCard, tableCard);
        HBox.setHgrow(tableCard, Priority.ALWAYS);
        formCard.setPrefWidth(430);

        VBox content = new VBox(16, heading, subtitle, body);
        content.setPadding(new Insets(26));
        content.setFillWidth(true);
        content.getStyleClass().add("content-area");
        VBox.setVgrow(body, Priority.ALWAYS);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("content-area");

        VBox wrapper = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        return wrapper;
    }

    private VBox buildFormCard() {
        Label title = new Label("New session");
        title.getStyleClass().add("section-title");

        scheduleIdField.setPromptText("e.g. 307");

        activityPicker.setPromptText("Select activity");
        activityPicker.setMaxWidth(Double.MAX_VALUE);
        activityPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(SportsActivity a) {
                return a == null ? "" : "#" + a.getActivityId() + " - " + a.getName();
            }

            @Override
            public SportsActivity fromString(String string) {
                return null;
            }
        });

        coachPicker.setPromptText("Select coach");
        coachPicker.setMaxWidth(Double.MAX_VALUE);
        coachPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(Coach c) {
                return c == null ? "" : "#" + c.getId() + " - " + c.getName();
            }

            @Override
            public Coach fromString(String string) {
                return null;
            }
        });

        dayBox.getItems().addAll("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
        dayBox.setValue("Saturday");
        dayBox.setMaxWidth(Double.MAX_VALUE);

        startTimeField.setPromptText("HH:mm (e.g. 14:00)");
        endTimeField.setPromptText("HH:mm (e.g. 16:00)");
        locationField.setPromptText("Venue, court, or studio");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        addRow(grid, 0, "Schedule ID", scheduleIdField);
        addRow(grid, 1, "Activity", activityPicker);
        addRow(grid, 2, "Coach", coachPicker);
        addRow(grid, 3, "Day", dayBox);
        addRow(grid, 4, "Start time", startTimeField);
        addRow(grid, 5, "End time", endTimeField);
        addRow(grid, 6, "Location", locationField);

        Button addBtn = new Button("Add schedule");
        addBtn.getStyleClass().add("primary-btn");
        addBtn.setPadding(new Insets(9, 16, 9, 16));
        addBtn.setOnAction(e -> handleAdd());

        Button clearBtn = new Button("Clear");
        clearBtn.getStyleClass().add("secondary-btn");
        clearBtn.setPadding(new Insets(9, 16, 9, 16));
        clearBtn.setOnAction(e -> clearForm());

        HBox btns = new HBox(10, addBtn, clearBtn);
        btns.setAlignment(Pos.CENTER_LEFT);

        statusLabel.setWrapText(true);
        statusLabel.getStyleClass().add("msg-error");

        VBox card = new VBox(12, title, grid, btns, statusLabel);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }

    private VBox buildTableCard() {
        Label title = new Label("Weekly sessions");
        title.getStyleClass().add("section-title");

        Button sortBtn = new Button("Sort chronologically");
        sortBtn.getStyleClass().add("secondary-btn");
        sortBtn.setPadding(new Insets(6, 12, 6, 12));
        sortBtn.setOnAction(e -> {
            clubManager.sortSchedules();
            refresh();
            showMessage("Schedules sorted chronologically.", "msg-info");
        });

        Button deleteBtn = new Button("Delete selected");
        deleteBtn.getStyleClass().add("secondary-btn");
        deleteBtn.setPadding(new Insets(6, 12, 6, 12));
        deleteBtn.setOnAction(e -> handleDelete());

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10, title, spacer, sortBtn, deleteBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Schedule, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getScheduleId())));

        TableColumn<Schedule, String> dayCol = new TableColumn<>("Day");
        dayCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDayOfWeek()));

        TableColumn<Schedule, String> timeCol = new TableColumn<>("Time Slot");
        timeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTimeSlot()));

        TableColumn<Schedule, String> locCol = new TableColumn<>("Location");
        locCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLocation()));

        TableColumn<Schedule, String> actCol = new TableColumn<>("Activity ID");
        actCol.setCellValueFactory(data -> new SimpleStringProperty("#" + data.getValue().getActivityId()));

        TableColumn<Schedule, String> coachCol = new TableColumn<>("Coach ID");
        coachCol.setCellValueFactory(data -> new SimpleStringProperty("#" + data.getValue().getCoachId()));

        table.getColumns().addAll(idCol, dayCol, timeCol, locCol, actCol, coachCol);
        table.getStyleClass().add("club-table");
        table.setItems(rows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox card = new VBox(12, header, table);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        VBox.setVgrow(card, Priority.ALWAYS);
        return card;
    }

    private void addRow(GridPane grid, int row, String labelText, Node field) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        grid.add(label, 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
        if (field instanceof TextField tf) {
            tf.setMaxWidth(Double.MAX_VALUE);
        }
    }

    private void handleAdd() {
        try {
            int scheduleId = Integer.parseInt(scheduleIdField.getText().trim());
            SportsActivity activity = activityPicker.getValue();
            Coach coach = coachPicker.getValue();
            if (activity == null || coach == null) {
                showMessage("Select both an activity and a coach.", "msg-error");
                return;
            }

            Schedule schedule = new Schedule(
                    scheduleId,
                    activity.getActivityId(),
                    coach.getId(),
                    dayBox.getValue(),
                    startTimeField.getText().trim(),
                    endTimeField.getText().trim(),
                    locationField.getText().trim());

            clubManager.addSchedule(schedule);
            refresh();
            clearForm();
            showMessage("Schedule added without conflicts.", "msg-success");
        } catch (NumberFormatException ex) {
            showMessage("Enter a valid numeric Schedule ID.", "msg-error");
        } catch (InvalidInputException | DuplicateIdException
                | EntityNotFoundException | ScheduleConflictException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void handleDelete() {
        Schedule selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Select a schedule row first.", "msg-error");
            return;
        }
        try {
            clubManager.removeSchedule(selected.getScheduleId());
            refresh();
            showMessage("Schedule removed.", "msg-success");
        } catch (EntityNotFoundException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void clearForm() {
        scheduleIdField.clear();
        activityPicker.setValue(null);
        coachPicker.setValue(null);
        startTimeField.setText("14:00");
        endTimeField.setText("16:00");
        locationField.clear();
        statusLabel.setText("");
    }

    private void showMessage(String msg, String styleClass) {
        statusLabel.getStyleClass().setAll(styleClass);
        statusLabel.setText(msg);
    }
}