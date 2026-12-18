package com.sportsclub.ui;

import com.sportsclub.exceptions.DuplicateIdException;
import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.model.FitnessClass;
import com.sportsclub.model.IndividualSport;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.TeamSport;
import com.sportsclub.service.ClubManager;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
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

/**
 * JavaFX screen for managing sports activities, subclasses, and capacity
 * integrated with {@link ClubManager}.
 */
public class ActivitiesView {

    private final ClubManager clubManager;
    private final ObservableList<SportsActivity> rows = FXCollections.observableArrayList();
    private final VBox root;

    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField baseFeeField = new TextField();
    private final TextField capacityField = new TextField();
    private final ComboBox<String> typeBox = new ComboBox<>();

    // TeamSport fields
    private final TextField playersField = new TextField();
    private final TextField fieldNameField = new TextField();

    // IndividualSport fields
    private final CheckBox equipmentRequiredBox = new CheckBox("Equipment required");
    private final TextField equipmentFeeField = new TextField("0");

    // FitnessClass fields
    private final ComboBox<String> intensityBox = new ComboBox<>();
    private final TextField sessionsField = new TextField();

    private final VBox teamFieldsBox = new VBox(8);
    private final VBox individualFieldsBox = new VBox(8);
    private final VBox fitnessFieldsBox = new VBox(8);

    private final Label statusLabel = new Label();
    private final TableView<SportsActivity> table = new TableView<>();

    public ActivitiesView(ClubManager clubManager) {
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
        rows.setAll(clubManager.getActivities());
    }

    private VBox buildView() {
        Label heading = new Label("Sports Activities");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label("Add, sort, and remove team sports, individual sports, and fitness classes.");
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
        Label title = new Label("New activity");
        title.getStyleClass().add("section-title");

        idField.setPromptText("e.g. 107");
        nameField.setPromptText("e.g. Volleyball");
        baseFeeField.setPromptText("Base fee in EGP");
        capacityField.setPromptText("Max capacity");

        typeBox.getItems().addAll("Team Sport", "Individual Sport", "Fitness Class");
        typeBox.setValue("Team Sport");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        playersField.setPromptText("Players per team");
        fieldNameField.setPromptText("Pitch or court name");
        teamFieldsBox.getChildren().addAll(playersField, fieldNameField);

        equipmentFeeField.setPromptText("Equipment fee (EGP)");
        individualFieldsBox.getChildren().addAll(equipmentRequiredBox, equipmentFeeField);

        intensityBox.getItems().addAll("Low", "Medium", "High");
        intensityBox.setValue("Medium");
        intensityBox.setMaxWidth(Double.MAX_VALUE);
        sessionsField.setPromptText("Sessions per week");
        fitnessFieldsBox.getChildren().addAll(intensityBox, sessionsField);

        typeBox.valueProperty().addListener((obs, oldVal, newVal) -> updateSubtypeFields());
        updateSubtypeFields();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        addRow(grid, 0, "Activity ID", idField);
        addRow(grid, 1, "Name", nameField);
        addRow(grid, 2, "Base fee (EGP)", baseFeeField);
        addRow(grid, 3, "Max capacity", capacityField);
        addRow(grid, 4, "Category", typeBox);

        Button addBtn = new Button("Add activity");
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

        VBox subtypeContainer = new VBox(teamFieldsBox, individualFieldsBox, fitnessFieldsBox);

        VBox card = new VBox(12, title, grid, subtypeContainer, btns, statusLabel);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }

    private VBox buildTableCard() {
        Label title = new Label("Activities directory");
        title.getStyleClass().add("section-title");

        Button sortBtn = new Button("Sort by fee");
        sortBtn.getStyleClass().add("secondary-btn");
        sortBtn.setPadding(new Insets(6, 12, 6, 12));
        sortBtn.setOnAction(e -> {
            clubManager.sortActivities();
            refresh();
            showMessage("Activities sorted by monthly fee.", "msg-info");
        });

        Button deleteBtn = new Button("Delete selected");
        deleteBtn.getStyleClass().add("secondary-btn");
        deleteBtn.setPadding(new Insets(6, 12, 6, 12));
        deleteBtn.setOnAction(e -> handleDeleteSelected());

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10, title, spacer, sortBtn, deleteBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        TableColumn<SportsActivity, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getActivityId())));

        TableColumn<SportsActivity, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<SportsActivity, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getActivityType()));

        TableColumn<SportsActivity, String> feeCol = new TableColumn<>("Monthly Fee");
        feeCol.setCellValueFactory(data -> new SimpleStringProperty(
                String.format(Locale.US, "%.2f EGP", data.getValue().calculateMonthlyFee())));

        TableColumn<SportsActivity, String> spotsCol = new TableColumn<>("Spots");
        spotsCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getAvailableSpots() + "/" + data.getValue().getMaxCapacity()));

        table.getColumns().addAll(idCol, nameCol, typeCol, feeCol, spotsCol);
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

    private void updateSubtypeFields() {
        String selected = typeBox.getValue();
        boolean isTeam = "Team Sport".equals(selected);
        boolean isIndividual = "Individual Sport".equals(selected);
        boolean isFitness = "Fitness Class".equals(selected);

        teamFieldsBox.setVisible(isTeam);
        teamFieldsBox.setManaged(isTeam);

        individualFieldsBox.setVisible(isIndividual);
        individualFieldsBox.setManaged(isIndividual);

        fitnessFieldsBox.setVisible(isFitness);
        fitnessFieldsBox.setManaged(isFitness);
    }

    private void handleAdd() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            double baseFee = Double.parseDouble(baseFeeField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());

            SportsActivity activity = switch (typeBox.getValue()) {
                case "Team Sport" -> new TeamSport(
                        id, name, baseFee, capacity,
                        Integer.parseInt(playersField.getText().trim()),
                        fieldNameField.getText().trim());
                case "Individual Sport" -> new IndividualSport(
                        id, name, baseFee, capacity,
                        equipmentRequiredBox.isSelected(),
                        Double.parseDouble(equipmentFeeField.getText().trim()));
                case "Fitness Class" -> new FitnessClass(
                        id, name, baseFee, capacity,
                        intensityBox.getValue(),
                        Integer.parseInt(sessionsField.getText().trim()));
                default -> throw new InvalidInputException("Unknown activity category.");
            };

            clubManager.addActivity(activity);
            refresh();
            clearForm();
            showMessage("Activity added successfully.", "msg-success");
        } catch (NumberFormatException ex) {
            showMessage("Enter valid numeric values for ID, fee, capacity, and subtype numbers.", "msg-error");
        } catch (InvalidInputException | DuplicateIdException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void handleDeleteSelected() {
        SportsActivity selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Select an activity row first.", "msg-error");
            return;
        }
        try {
            clubManager.removeActivity(selected.getActivityId());
            refresh();
            showMessage("Activity removed and related enrollments/schedules cleaned up.", "msg-success");
        } catch (EntityNotFoundException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void clearForm() {
        idField.clear();
        nameField.clear();
        baseFeeField.clear();
        capacityField.clear();
        playersField.clear();
        fieldNameField.clear();
        equipmentRequiredBox.setSelected(false);
        equipmentFeeField.setText("0");
        sessionsField.clear();
        statusLabel.setText("");
    }

    private void showMessage(String msg, String styleClass) {
        statusLabel.getStyleClass().setAll(styleClass);
        statusLabel.setText(msg);
    }
}