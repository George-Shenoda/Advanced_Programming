package com.sportsclub.ui;

import com.sportsclub.model.Payment;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.service.ClubManager;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Overview dashboard displaying live club statistics and quick snapshots
 * of sports activities and recent payments from {@link ClubManager}.
 */
public class DashboardView {

    private static final DateTimeFormatter PAYMENT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ClubManager clubManager;
    private final VBox root;

    private final Label membersCountLabel = new Label("0");
    private final Label coachesCountLabel = new Label("0");
    private final Label activitiesCountLabel = new Label("0");
    private final Label schedulesCountLabel = new Label("0");
    private final Label enrollmentsCountLabel = new Label("0");
    private final Label revenueLabel = new Label("0.00 EGP");

    private final ObservableList<SportsActivity> activityRows = FXCollections.observableArrayList();
    private final ObservableList<Payment> paymentRows = FXCollections.observableArrayList();
    private final TableView<SportsActivity> activitiesTable = new TableView<>();
    private final TableView<Payment> paymentsTable = new TableView<>();

    /**
     * Constructs a {@code DashboardView} backed by the given {@link ClubManager}.
     *
     * @param clubManager central club manager instance
     */
    public DashboardView(ClubManager clubManager) {
        if (clubManager == null) {
            throw new IllegalArgumentException("ClubManager cannot be null.");
        }
        this.clubManager = clubManager;
        this.root = buildView();
        refresh();
    }

    /**
     * Returns the root UI node for embedding inside {@link MainApp}.
     *
     * @return dashboard view node
     */
    public Node getView() {
        return root;
    }

    /**
     * Refreshes all metric cards and summary tables from {@link ClubManager}.
     */
    public final void refresh() {
        membersCountLabel.setText(String.valueOf(clubManager.getTotalMembersCount()));
        coachesCountLabel.setText(String.valueOf(clubManager.getTotalCoachesCount()));
        activitiesCountLabel.setText(String.valueOf(clubManager.getTotalActivitiesCount()));
        schedulesCountLabel.setText(String.valueOf(clubManager.getTotalSchedulesCount()));
        enrollmentsCountLabel.setText(String.valueOf(clubManager.getTotalEnrollmentsCount()));
        revenueLabel.setText(String.format(Locale.US, "%.2f EGP", clubManager.getTotalRevenue()));

        activityRows.setAll(clubManager.getActivities());
        paymentRows.setAll(clubManager.getPaymentHistory());
    }

    private VBox buildView() {
        Label heading = new Label("Club Dashboard");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label("Live overview of members, coaches, activities, schedules, and revenue.");
        subtitle.getStyleClass().add("page-subtitle");

        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("primary-btn");
        refreshBtn.setPadding(new Insets(8, 16, 8, 16));
        refreshBtn.setOnAction(e -> refresh());

        VBox titleGroup = new VBox(3, heading, subtitle);
        HBox.setHgrow(titleGroup, Priority.ALWAYS);

        HBox header = new HBox(12, titleGroup, refreshBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        GridPane statsGrid = buildStatsGrid();

        VBox activitiesCard = buildActivitiesSnapshotCard();
        VBox paymentsCard = buildPaymentsSnapshotCard();

        HBox tablesRow = new HBox(16, activitiesCard, paymentsCard);
        HBox.setHgrow(activitiesCard, Priority.ALWAYS);
        HBox.setHgrow(paymentsCard, Priority.ALWAYS);

        VBox content = new VBox(18, header, statsGrid, tablesRow);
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

    private GridPane buildStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);

        for (int col = 0; col < 3; col++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 3.0);
            cc.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(cc);
        }

        grid.add(createStatCard("Members", membersCountLabel, "stat-value-blue"), 0, 0);
        grid.add(createStatCard("Coaches", coachesCountLabel, "stat-value-cyan"), 1, 0);
        grid.add(createStatCard("Activities", activitiesCountLabel, "stat-value-indigo"), 2, 0);
        grid.add(createStatCard("Schedules", schedulesCountLabel, "stat-value-purple"), 0, 1);
        grid.add(createStatCard("Enrollments", enrollmentsCountLabel, "stat-value-amber"), 1, 1);
        grid.add(createStatCard("Total Revenue", revenueLabel, "stat-value-green"), 2, 1);

        return grid;
    }

    private VBox createStatCard(String title, Label valueLabel, String colorClass) {
        Label titleLbl = new Label(title.toUpperCase(Locale.ROOT));
        titleLbl.getStyleClass().add("stat-caption");

        valueLabel.getStyleClass().addAll("stat-value", colorClass);

        VBox card = new VBox(6, titleLbl, valueLabel);
        card.setPadding(new Insets(16));
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("ui-card");
        return card;
    }

    private VBox buildActivitiesSnapshotCard() {
        Label title = new Label("Activities & Capacity");
        title.getStyleClass().add("section-title");

        TableColumn<SportsActivity, String> nameCol = new TableColumn<>("Activity");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<SportsActivity, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getActivityType()));

        TableColumn<SportsActivity, String> feeCol = new TableColumn<>("Fee (EGP)");
        feeCol.setCellValueFactory(data -> new SimpleStringProperty(
                String.format(Locale.US, "%.2f", data.getValue().calculateMonthlyFee())));

        TableColumn<SportsActivity, String> spotsCol = new TableColumn<>("Spots Left");
        spotsCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getAvailableSpots() + "/" + data.getValue().getMaxCapacity()));

        activitiesTable.getColumns().addAll(nameCol, typeCol, feeCol, spotsCol);
        activitiesTable.getStyleClass().add("club-table");
        activitiesTable.setItems(activityRows);
        activitiesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        activitiesTable.setPrefHeight(220);

        VBox card = new VBox(12, title, activitiesTable);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }

    private VBox buildPaymentsSnapshotCard() {
        Label title = new Label("Recent Payments");
        title.getStyleClass().add("section-title");

        TableColumn<Payment, String> memberCol = new TableColumn<>("Member");
        memberCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMemberName()));

        TableColumn<Payment, String> amountCol = new TableColumn<>("Amount (EGP)");
        amountCol.setCellValueFactory(data -> new SimpleStringProperty(
                String.format(Locale.US, "%.2f", data.getValue().getFinalAmount())));

        TableColumn<Payment, String> methodCol = new TableColumn<>("Method");
        methodCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPaymentMethod()));

        TableColumn<Payment, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getPaymentDate().format(PAYMENT_DATE_FORMAT)));

        paymentsTable.getColumns().addAll(memberCol, amountCol, methodCol, dateCol);
        paymentsTable.getStyleClass().add("club-table");
        paymentsTable.setItems(paymentRows);
        paymentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        paymentsTable.setPrefHeight(220);

        VBox card = new VBox(12, title, paymentsTable);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }
}