package com.sportsclub.ui;

import com.sportsclub.exceptions.ActivityFullException;
import com.sportsclub.exceptions.DuplicateIdException;
import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.model.Coach;
import com.sportsclub.model.Member;
import com.sportsclub.model.RegularMember;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.VIPMember;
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
import javafx.util.StringConverter;

/**
 * JavaFX screen for managing members, VIP perks, activity enrollments, and coaches
 * integrated with {@link ClubManager}.
 */
public class MembersCoachesView {

    private final ClubManager clubManager;
    private final ObservableList<Member> memberRows = FXCollections.observableArrayList();
    private final ObservableList<Coach> coachRows = FXCollections.observableArrayList();
    private final ObservableList<SportsActivity> activityOptions = FXCollections.observableArrayList();
    private final VBox root;

    // Member form fields
    private final TextField memberIdField = new TextField();
    private final TextField memberNameField = new TextField();
    private final TextField memberEmailField = new TextField();
    private final TextField memberPhoneField = new TextField();
    private final ComboBox<String> tierBox = new ComboBox<>();
    private final TextField vipDiscountField = new TextField("15");
    private final CheckBox lockerBox = new CheckBox("Personal locker included");
    private final VBox vipFieldsBox = new VBox(8);

    // Enrollment controls
    private final ComboBox<SportsActivity> enrollActivityPicker = new ComboBox<>(activityOptions);

    // Coach form fields
    private final TextField coachIdField = new TextField();
    private final TextField coachNameField = new TextField();
    private final TextField coachEmailField = new TextField();
    private final TextField coachPhoneField = new TextField();
    private final TextField specializationField = new TextField();
    private final TextField salaryField = new TextField();
    private final TextField experienceField = new TextField();

    private final Label statusLabel = new Label();
    private final TableView<Member> membersTable = new TableView<>();
    private final TableView<Coach> coachesTable = new TableView<>();

    public MembersCoachesView(ClubManager clubManager) {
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
        memberRows.setAll(clubManager.getMembers());
        coachRows.setAll(clubManager.getCoaches());
        activityOptions.setAll(clubManager.getActivities());
    }

    private VBox buildView() {
        Label heading = new Label("Members & Coaches");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label("Register members and coaches, manage activity enrollments, and sort records.");
        subtitle.getStyleClass().add("page-subtitle");

        VBox memberFormCard = buildMemberFormCard();
        VBox coachFormCard = buildCoachFormCard();
        HBox formsRow = new HBox(16, memberFormCard, coachFormCard);
        HBox.setHgrow(memberFormCard, Priority.ALWAYS);
        HBox.setHgrow(coachFormCard, Priority.ALWAYS);

        statusLabel.setWrapText(true);
        statusLabel.getStyleClass().add("msg-error");

        VBox membersTableCard = buildMembersTableCard();
        VBox coachesTableCard = buildCoachesTableCard();

        VBox content = new VBox(16, heading, subtitle, formsRow, statusLabel, membersTableCard, coachesTableCard);
        content.setPadding(new Insets(26));
        content.setFillWidth(true);
        content.getStyleClass().add("content-area");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("content-area");

        VBox wrapper = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        return wrapper;
    }

    private VBox buildMemberFormCard() {
        Label title = new Label("Add member");
        title.getStyleClass().add("section-title");

        memberIdField.setPromptText("e.g. 6");
        memberNameField.setPromptText("Full name");
        memberEmailField.setPromptText("name@example.com");
        memberPhoneField.setPromptText("01012345678");

        tierBox.getItems().addAll("Regular", "VIP");
        tierBox.setValue("Regular");
        tierBox.setMaxWidth(Double.MAX_VALUE);

        vipDiscountField.setPromptText("Discount % (5 to 50)");
        lockerBox.setSelected(true);
        vipFieldsBox.getChildren().addAll(vipDiscountField, lockerBox);

        tierBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isVip = "VIP".equals(newVal);
            vipFieldsBox.setVisible(isVip);
            vipFieldsBox.setManaged(isVip);
        });
        vipFieldsBox.setVisible(false);
        vipFieldsBox.setManaged(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        addRow(grid, 0, "ID", memberIdField);
        addRow(grid, 1, "Name", memberNameField);
        addRow(grid, 2, "Email", memberEmailField);
        addRow(grid, 3, "Phone", memberPhoneField);
        addRow(grid, 4, "Tier", tierBox);

        Button addBtn = new Button("Add member");
        addBtn.getStyleClass().add("primary-btn");
        addBtn.setPadding(new Insets(8, 16, 8, 16));
        addBtn.setOnAction(e -> handleAddMember());

        VBox card = new VBox(10, title, grid, vipFieldsBox, addBtn);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }

    private VBox buildCoachFormCard() {
        Label title = new Label("Add coach");
        title.getStyleClass().add("section-title");

        coachIdField.setPromptText("e.g. 205");
        coachNameField.setPromptText("Full name");
        coachEmailField.setPromptText("coach@sportsclub.com");
        coachPhoneField.setPromptText("01012345678");
        specializationField.setPromptText("e.g. Football");
        salaryField.setPromptText("Monthly salary (EGP)");
        experienceField.setPromptText("Years of experience");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        addRow(grid, 0, "ID", coachIdField);
        addRow(grid, 1, "Name", coachNameField);
        addRow(grid, 2, "Email", coachEmailField);
        addRow(grid, 3, "Phone", coachPhoneField);
        addRow(grid, 4, "Sport", specializationField);
        addRow(grid, 5, "Salary", salaryField);
        addRow(grid, 6, "Experience", experienceField);

        Button addBtn = new Button("Add coach");
        addBtn.getStyleClass().add("primary-btn");
        addBtn.setPadding(new Insets(8, 16, 8, 16));
        addBtn.setOnAction(e -> handleAddCoach());

        VBox card = new VBox(10, title, grid, addBtn);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }

    private VBox buildMembersTableCard() {
        Label title = new Label("Members & Enrollments");
        title.getStyleClass().add("section-title");

        enrollActivityPicker.setPromptText("Select activity to enroll/cancel");
        enrollActivityPicker.setPrefWidth(230);
        enrollActivityPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(SportsActivity a) {
                return a == null ? "" : "#" + a.getActivityId() + " - " + a.getName();
            }

            @Override
            public SportsActivity fromString(String string) {
                return null;
            }
        });

        Button enrollBtn = new Button("Enroll");
        enrollBtn.getStyleClass().add("primary-btn");
        enrollBtn.setPadding(new Insets(6, 12, 6, 12));
        enrollBtn.setOnAction(e -> handleEnroll(true));

        Button cancelEnrollBtn = new Button("Cancel enroll");
        cancelEnrollBtn.getStyleClass().add("secondary-btn");
        cancelEnrollBtn.setPadding(new Insets(6, 12, 6, 12));
        cancelEnrollBtn.setOnAction(e -> handleEnroll(false));

        Button sortBtn = new Button("Sort A-Z");
        sortBtn.getStyleClass().add("secondary-btn");
        sortBtn.setPadding(new Insets(6, 12, 6, 12));
        sortBtn.setOnAction(e -> {
            clubManager.sortMembers();
            refresh();
            showMessage("Members sorted alphabetically.", "msg-info");
        });

        Button deleteBtn = new Button("Remove member");
        deleteBtn.getStyleClass().add("secondary-btn");
        deleteBtn.setPadding(new Insets(6, 12, 6, 12));
        deleteBtn.setOnAction(e -> handleRemoveMember());

        HBox toolbar = new HBox(8, title, enrollActivityPicker, enrollBtn, cancelEnrollBtn, sortBtn, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Member, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));

        TableColumn<Member, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Member, String> tierCol = new TableColumn<>("Tier");
        tierCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMembershipTier()));

        TableColumn<Member, String> discountCol = new TableColumn<>("Discount");
        discountCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDiscountDisplay()));

        TableColumn<Member, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhone()));

        TableColumn<Member, String> activitiesCol = new TableColumn<>("Activities");
        activitiesCol.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().getActivitiesCount())));

        membersTable.getColumns().addAll(idCol, nameCol, tierCol, discountCol, phoneCol, activitiesCol);
        membersTable.getStyleClass().add("club-table");
        membersTable.setItems(memberRows);
        membersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        membersTable.setPrefHeight(190);

        VBox card = new VBox(12, toolbar, membersTable);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }

    private VBox buildCoachesTableCard() {
        Label title = new Label("Coaches");
        title.getStyleClass().add("section-title");

        Button sortBtn = new Button("Sort A-Z");
        sortBtn.getStyleClass().add("secondary-btn");
        sortBtn.setPadding(new Insets(6, 12, 6, 12));
        sortBtn.setOnAction(e -> {
            clubManager.sortCoaches();
            refresh();
            showMessage("Coaches sorted alphabetically.", "msg-info");
        });

        Button deleteBtn = new Button("Remove coach");
        deleteBtn.getStyleClass().add("secondary-btn");
        deleteBtn.setPadding(new Insets(6, 12, 6, 12));
        deleteBtn.setOnAction(e -> handleRemoveCoach());

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10, title, spacer, sortBtn, deleteBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Coach, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));

        TableColumn<Coach, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Coach, String> specCol = new TableColumn<>("Specialization");
        specCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSpecialization()));

        TableColumn<Coach, String> expCol = new TableColumn<>("Experience");
        expCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getYearsOfExperience() + " yrs"));

        TableColumn<Coach, String> salaryCol = new TableColumn<>("Salary");
        salaryCol.setCellValueFactory(data -> new SimpleStringProperty(
                String.format(Locale.US, "%.2f EGP", data.getValue().getSalary())));

        coachesTable.getColumns().addAll(idCol, nameCol, specCol, expCol, salaryCol);
        coachesTable.getStyleClass().add("club-table");
        coachesTable.setItems(coachRows);
        coachesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        coachesTable.setPrefHeight(175);

        VBox card = new VBox(12, header, coachesTable);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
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

    private void handleAddMember() {
        try {
            int id = Integer.parseInt(memberIdField.getText().trim());
            String name = memberNameField.getText().trim();
            String email = memberEmailField.getText().trim();
            String phone = memberPhoneField.getText().trim();

            Member member;
            if ("VIP".equals(tierBox.getValue())) {
                double discountRate = Double.parseDouble(vipDiscountField.getText().trim()) / 100.0;
                member = new VIPMember(id, name, email, phone, discountRate, lockerBox.isSelected());
            } else {
                member = new RegularMember(id, name, email, phone);
            }

            clubManager.addMember(member);
            refresh();
            memberIdField.clear();
            memberNameField.clear();
            memberEmailField.clear();
            memberPhoneField.clear();
            showMessage("Member added successfully.", "msg-success");
        } catch (NumberFormatException ex) {
            showMessage("Enter valid numbers for Member ID and VIP discount.", "msg-error");
        } catch (InvalidInputException | DuplicateIdException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void handleAddCoach() {
        try {
            int id = Integer.parseInt(coachIdField.getText().trim());
            String name = coachNameField.getText().trim();
            String email = coachEmailField.getText().trim();
            String phone = coachPhoneField.getText().trim();
            String spec = specializationField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText().trim());
            int exp = Integer.parseInt(experienceField.getText().trim());

            Coach coach = new Coach(id, name, email, phone, spec, salary, exp);
            clubManager.addCoach(coach);
            refresh();
            coachIdField.clear();
            coachNameField.clear();
            coachEmailField.clear();
            coachPhoneField.clear();
            specializationField.clear();
            salaryField.clear();
            experienceField.clear();
            showMessage("Coach added successfully.", "msg-success");
        } catch (NumberFormatException ex) {
            showMessage("Enter valid numbers for Coach ID, salary, and experience.", "msg-error");
        } catch (InvalidInputException | DuplicateIdException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void handleEnroll(boolean enroll) {
        Member member = membersTable.getSelectionModel().getSelectedItem();
        SportsActivity activity = enrollActivityPicker.getValue();
        if (member == null || activity == null) {
            showMessage("Select both a member row and an activity.", "msg-error");
            return;
        }
        try {
            if (enroll) {
                clubManager.enrollMemberInActivity(member.getId(), activity.getActivityId());
                showMessage("Enrolled " + member.getName() + " in " + activity.getName() + ".", "msg-success");
            } else {
                clubManager.cancelMemberEnrollment(member.getId(), activity.getActivityId());
                showMessage("Cancelled enrollment for " + member.getName() + ".", "msg-success");
            }
            refresh();
        } catch (EntityNotFoundException | ActivityFullException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void handleRemoveMember() {
        Member selected = membersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Select a member row first.", "msg-error");
            return;
        }
        try {
            clubManager.removeMember(selected.getId());
            refresh();
            showMessage("Member removed and bookings released.", "msg-success");
        } catch (EntityNotFoundException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void handleRemoveCoach() {
        Coach selected = coachesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Select a coach row first.", "msg-error");
            return;
        }
        try {
            clubManager.removeCoach(selected.getId());
            refresh();
            showMessage("Coach removed and assigned schedules cleaned up.", "msg-success");
        } catch (EntityNotFoundException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void showMessage(String msg, String styleClass) {
        statusLabel.getStyleClass().setAll(styleClass);
        statusLabel.setText(msg);
    }
}