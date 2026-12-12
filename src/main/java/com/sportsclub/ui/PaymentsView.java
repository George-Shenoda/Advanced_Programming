package com.sportsclub.ui;

import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.exceptions.PaymentFailedException;
import com.sportsclub.model.CardPayment;
import com.sportsclub.model.CashPayment;
import com.sportsclub.model.Member;
import javafx.scene.layout.Region;
import com.sportsclub.model.Payment;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.service.ClubManager;
import com.sportsclub.service.DataSeeder;
import com.sportsclub.service.PaymentManager;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.Window;
import javafx.util.StringConverter;

/**
 * JavaFX screen for taking payments and viewing successful payment receipts/history
 * integrated with {@link ClubManager}.
 */
public class PaymentsView {

    private static final DateTimeFormatter TABLE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ClubManager clubManager;
    private final PaymentManager paymentManager;
    private final ObservableList<Payment> rows;
    private final ObservableList<Member> memberOptions = FXCollections.observableArrayList();
    private final ObservableList<SportsActivity> activityOptions = FXCollections.observableArrayList();
    private final VBox root;

    private final ComboBox<Member> memberPicker = new ComboBox<>(memberOptions);
    private final TextField memberIdField = new TextField();
    private final TextField memberNameField = new TextField();
    private final ComboBox<SportsActivity> activityPicker = new ComboBox<>(activityOptions);
    private final TextField itemField = new TextField();
    private final TextField amountField = new TextField();
    private final TextField discountField = new TextField("0");
    private final ComboBox<String> methodBox = new ComboBox<>();
    private final TextField cashReceivedField = new TextField();
    private final TextField cardHolderField = new TextField();
    private final TextField cardNumberField = new TextField();
    private final TextField cvvField = new TextField();
    private final Label finalAmountLabel = new Label("0.00 EGP");
    private final Label formMessage = new Label();
    private final VBox receiptContainer = new VBox(12);
    private final TableView<Payment> historyTable = new TableView<>();

    private Payment lastReceiptPayment;
    private String lastAutoFilledItem = "";

    public PaymentsView() {
        this(createDefaultClubManager());
    }

    public PaymentsView(ClubManager clubManager) {
        if (clubManager == null) {
            throw new IllegalArgumentException("ClubManager cannot be null.");
        }
        this.clubManager = clubManager;
        this.paymentManager = clubManager.getPaymentManager();
        this.rows = FXCollections.observableArrayList(paymentManager.getPaymentHistory());
        this.root = buildView();
        refresh();
    }

    private static ClubManager createDefaultClubManager() {
        ClubManager manager = new ClubManager();
        DataSeeder.seed(manager);
        return manager;
    }

    public Node getView() {
        return root;
    }

    /**
     * Refreshes the member selector, activity selector, and payment history table
     * from {@link ClubManager}.
     */
    public final void refresh() {
        Member previouslySelectedMember = memberPicker.getValue();
        memberOptions.setAll(clubManager.getMembers());
        if (previouslySelectedMember != null) {
            for (Member m : memberOptions) {
                if (m.getId() == previouslySelectedMember.getId()) {
                    memberPicker.setValue(m);
                    break;
                }
            }
        }

        SportsActivity previouslySelectedActivity = activityPicker.getValue();
        activityOptions.setAll(clubManager.getActivities());
        if (previouslySelectedActivity != null) {
            for (SportsActivity a : activityOptions) {
                if (a.getActivityId() == previouslySelectedActivity.getActivityId()) {
                    activityPicker.setValue(a);
                    break;
                }
            }
        }

        rows.setAll(clubManager.getPaymentHistory());
    }

    private VBox buildView() {
        Label heading = new Label("Payments & Receipts");
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label("Record member payments, issue receipts and review payment history.");
        subtitle.getStyleClass().add("page-subtitle");

        VBox formCard = buildPaymentForm();
        VBox receiptCard = buildReceiptCard();
        VBox historyCard = buildHistoryCard();

        HBox topContent = new HBox(16, formCard, receiptCard);
        HBox.setHgrow(formCard, Priority.ALWAYS);
        HBox.setHgrow(receiptCard, Priority.ALWAYS);
        formCard.setMinWidth(460);
        receiptCard.setMinWidth(380);

        VBox content = new VBox(16, heading, subtitle, topContent, historyCard);
        content.setPadding(new Insets(26));
        content.setFillWidth(true);
        content.getStyleClass().add("content-area");
        VBox.setVgrow(historyCard, Priority.ALWAYS);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("content-area");

        VBox wrapper = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        return wrapper;
    }

    private VBox buildPaymentForm() {
        Label title = sectionTitle("New payment");

        memberPicker.setPromptText("Select registered member (optional)");
        memberPicker.setMaxWidth(Double.MAX_VALUE);
        memberPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(Member m) {
                if (m == null) {
                    return "";
                }
                return "#" + m.getId() + " - " + m.getName() + " (" + m.getMembershipTier() + ")";
            }

            @Override
            public Member fromString(String string) {
                return null;
            }
        });
        memberPicker.valueProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                memberIdField.setText(String.valueOf(selected.getId()));
                memberNameField.setText(selected.getName());
                discountField.setText(String.format(Locale.US, "%.2f", selected.getDiscountRate() * 100.0));
                if ("Card".equals(methodBox.getValue()) && cardHolderField.getText().isBlank()) {
                    cardHolderField.setText(selected.getName());
                }
            }
        });

        activityPicker.setPromptText("Select activity to auto-fill fee (optional)");
        activityPicker.setMaxWidth(Double.MAX_VALUE);
        activityPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(SportsActivity a) {
                if (a == null) {
                    return "";
                }
                return "#" + a.getActivityId() + " - " + a.getName()
                        + " (" + String.format(Locale.US, "%.2f", a.calculateMonthlyFee()) + " EGP)";
            }

            @Override
            public SportsActivity fromString(String string) {
                return null;
            }
        });
        activityPicker.valueProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                String generatedDesc = selected.getName() + " Monthly Subscription";
                if (itemField.getText().isBlank() || itemField.getText().equals(lastAutoFilledItem)) {
                    itemField.setText(generatedDesc);
                    lastAutoFilledItem = generatedDesc;
                }
                amountField.setText(String.format(Locale.US, "%.2f", selected.calculateMonthlyFee()));
                updateFinalAmount();
            }
        });

        memberIdField.setPromptText("e.g. 1");
        memberNameField.setPromptText("Member full name");
        itemField.setPromptText("e.g. Swimming monthly subscription");
        amountField.setPromptText("0.00");
        discountField.setPromptText("0");
        cashReceivedField.setPromptText("Amount received in EGP");
        cardHolderField.setPromptText("Name on card");
        cardNumberField.setPromptText("Card number (12-19 digits)");
        cvvField.setPromptText("CVV");
        cvvField.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,4}") ? change : null));

        methodBox.getItems().addAll("Cash", "Card");
        methodBox.setValue("Cash");
        methodBox.setMaxWidth(Double.MAX_VALUE);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        addField(grid, 0, "Registered member", memberPicker);
        addField(grid, 1, "Member ID", memberIdField);
        addField(grid, 2, "Member name", memberNameField);
        addField(grid, 3, "Activity", activityPicker);
        addField(grid, 4, "Activity / subscription", itemField);
        addField(grid, 5, "Original amount (EGP)", amountField);
        addField(grid, 6, "Discount (%)", discountField);
        addField(grid, 7, "Payment method", methodBox);

        Label amountCaption = new Label("AMOUNT TO PAY");
        amountCaption.getStyleClass().add("stat-caption");

        finalAmountLabel.getStyleClass().add("total-amount-label");

        VBox totalBox = new VBox(4, amountCaption, finalAmountLabel);
        totalBox.setPadding(new Insets(12));
        totalBox.getStyleClass().add("total-box");

        VBox methodDetails = new VBox(8, cashReceivedField, cardHolderField, cardNumberField, cvvField);
        methodDetails.setPadding(new Insets(2, 0, 0, 0));
        methodBox.valueProperty().addListener((obs, oldValue, newValue) -> updateMethodFields());
        amountField.textProperty().addListener((obs, oldValue, newValue) -> updateFinalAmount());
        discountField.textProperty().addListener((obs, oldValue, newValue) -> updateFinalAmount());
        updateMethodFields();
        updateFinalAmount();

        Button payButton = new Button("Process payment");
        payButton.setDefaultButton(true);
        payButton.getStyleClass().add("primary-btn");
        payButton.setPadding(new Insets(10, 20, 10, 20));
        payButton.setOnAction(e -> processPayment());

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("secondary-btn");
        clearButton.setPadding(new Insets(10, 20, 10, 20));
        clearButton.setOnAction(e -> clearForm());

        HBox buttons = new HBox(10, payButton, clearButton);
        buttons.setAlignment(Pos.CENTER_LEFT);

        formMessage.setWrapText(true);
        formMessage.getStyleClass().add("msg-error");

        VBox card = new VBox(14, title, grid, totalBox, methodDetails, buttons, formMessage);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }

    private void printReceipt() {
        if (lastReceiptPayment == null) {
            showMessage("Process a payment first to print or save a PDF receipt.", "msg-info");
            return;
        }

        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            showMessage("No printer or PDF print service is available on this system.", "msg-error");
            return;
        }

        Window owner = (root.getScene() != null) ? root.getScene().getWindow() : null;
        if (!job.showPrintDialog(owner)) {
            showMessage("Print / Save PDF cancelled.", "msg-info");
            return;
        }

        PageLayout pageLayout = job.getJobSettings().getPageLayout();
        double width = receiptContainer.getBoundsInLocal().getWidth();
        double height = receiptContainer.getBoundsInLocal().getHeight();
        if (width <= 0) {
            width = receiptContainer.prefWidth(-1);
        }
        if (height <= 0) {
            height = receiptContainer.prefHeight(width > 0 ? width : 340);
        }

        double scaleX = (width > 0) ? pageLayout.getPrintableWidth() / width : 1.0;
        double scaleY = (height > 0) ? pageLayout.getPrintableHeight() / height : 1.0;
        double scale = Math.min(1.0, Math.min(scaleX, scaleY));

        Scale printScale = new Scale(scale, scale);
        receiptContainer.getTransforms().add(printScale);

        try {
            boolean printed = job.printPage(pageLayout, receiptContainer);
            if (printed && job.endJob()) {
                showMessage("Receipt sent to printer / PDF output successfully.", "msg-success");
            } else {
                job.cancelJob();
                showMessage("Failed to print or save PDF receipt.", "msg-error");
            }
        } finally {
            receiptContainer.getTransforms().remove(printScale);
        }
    }

    private VBox buildReceiptCard() {
        Label title = sectionTitle("Receipt preview");

        receiptContainer.setPadding(new Insets(14));
        receiptContainer.setMaxWidth(Double.MAX_VALUE);
        receiptContainer.getStyleClass().add("receipt-sheet");
        VBox.setVgrow(receiptContainer, Priority.ALWAYS);
        renderReceipt(null);

        Button printButton = new Button("Print / Save PDF");
        printButton.getStyleClass().add("primary-btn");
        printButton.setPadding(new Insets(8, 16, 8, 16));
        printButton.setOnAction(e -> printReceipt());

        VBox card = new VBox(12, title, receiptContainer, printButton);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }

    private void renderReceipt(Payment payment) {
        receiptContainer.getChildren().clear();

        if (payment == null) {
            receiptContainer.setAlignment(Pos.CENTER);
            Label emptyLbl = new Label("A receipt will appear here after a successful payment.");
            emptyLbl.setWrapText(true);
            emptyLbl.getStyleClass().add("receipt-empty-label");
            receiptContainer.getChildren().add(emptyLbl);
            return;
        }

        receiptContainer.setAlignment(Pos.TOP_LEFT);

        Label clubName = new Label("SPORTS CLUB");
        clubName.setMinWidth(Region.USE_PREF_SIZE);
        clubName.getStyleClass().add("receipt-club-name");

        Label badge = new Label(payment.getStatus());
        badge.setMinWidth(Region.USE_PREF_SIZE);
        badge.getStyleClass().add("receipt-badge-paid");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox topHeader = new HBox(8, clubName, headerSpacer, badge);
        topHeader.setAlignment(Pos.CENTER_LEFT);
        topHeader.setMaxWidth(Double.MAX_VALUE);

        VBox metaBlock = new VBox(6,
                receiptRow("Receipt ID", payment.getPaymentId()),
                receiptRow("Date", payment.getPaymentDate().format(TABLE_DATE_FORMAT)),
                receiptRow("Member", "#" + payment.getMemberId() + " · " + payment.getMemberName()),
                receiptRow("Item", payment.getItemDescription()),
                receiptRow("Method", payment.getPaymentMethod()));

        VBox dash1 = new VBox();
        dash1.getStyleClass().add("receipt-divider");

        double original = payment.getOriginalAmount();
        double discountPct = payment.getDiscountPercent();
        double discountVal = original - payment.getFinalAmount();

        VBox breakdownBlock = new VBox(6,
                receiptRow("Original amount", String.format(Locale.US, "%.2f EGP", original)),
                receiptRow(String.format(Locale.US, "Discount (%.2f%%)", discountPct),
                        String.format(Locale.US, "-%.2f EGP", discountVal)));

        if (payment instanceof CashPayment cash) {
            breakdownBlock.getChildren().addAll(
                    receiptRow("Cash received", String.format(Locale.US, "%.2f EGP", cash.getCashReceived())),
                    receiptRow("Change", String.format(Locale.US, "%.2f EGP", cash.getChange())));
        }

        VBox dash2 = new VBox();
        dash2.getStyleClass().add("receipt-divider");

        Label totalLbl = new Label("FINAL AMOUNT");
        totalLbl.setMinWidth(Region.USE_PREF_SIZE);
        totalLbl.getStyleClass().add("receipt-total-label");

        Label totalVal = new Label(String.format(Locale.US, "%.2f EGP", payment.getFinalAmount()));
        totalVal.setMinWidth(Region.USE_PREF_SIZE);
        totalVal.getStyleClass().add("receipt-total-value");

        Region totalSpacer = new Region();
        HBox.setHgrow(totalSpacer, Priority.ALWAYS);
        HBox totalRow = new HBox(8, totalLbl, totalSpacer, totalVal);
        totalRow.setAlignment(Pos.CENTER_LEFT);
        totalRow.setMaxWidth(Double.MAX_VALUE);

        Label thankYou = new Label("Thank you for choosing our sports club!");
        thankYou.setWrapText(true);
        thankYou.getStyleClass().add("receipt-footer-note");

        receiptContainer.getChildren().addAll(
                topHeader, metaBlock, dash1, breakdownBlock, dash2, totalRow, thankYou);
    }

    private HBox receiptRow(String key, String value) {
        Label k = new Label(key);
        k.setMinWidth(Region.USE_PREF_SIZE);
        k.getStyleClass().add("receipt-meta-label");

        Label v = new Label(value);
        v.setMinWidth(Region.USE_PREF_SIZE);
        v.setAlignment(Pos.CENTER_RIGHT);
        v.getStyleClass().add("receipt-meta-value");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10, k, spacer, v);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        return row;
    }

    private VBox buildHistoryCard() {
        Label title = sectionTitle("Payment history");

        TableColumn<Payment, String> id = new TableColumn<>("Receipt ID");
        id.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPaymentId()));

        TableColumn<Payment, String> member = new TableColumn<>("Member");
        member.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMemberName()));

        TableColumn<Payment, String> item = new TableColumn<>("Activity / subscription");
        item.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getItemDescription()));

        TableColumn<Payment, String> amount = new TableColumn<>("Amount (EGP)");
        amount.setCellValueFactory(data -> new SimpleStringProperty(
                String.format(Locale.US, "%.2f", data.getValue().getFinalAmount())));

        TableColumn<Payment, String> method = new TableColumn<>("Method");
        method.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPaymentMethod()));

        TableColumn<Payment, String> date = new TableColumn<>("Date");
        date.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getPaymentDate().format(TABLE_DATE_FORMAT)));

        TableColumn<Payment, String> status = new TableColumn<>("Status");
        status.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        historyTable.getColumns().addAll(id, member, item, amount, method, date, status);
        historyTable.getStyleClass().add("club-table");
        historyTable.setItems(rows);
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        historyTable.setPrefHeight(210);

        VBox card = new VBox(12, title, historyTable);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
    }

    private void addField(GridPane grid, int row, String labelText, Node field) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        grid.add(label, 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
        if (field instanceof TextField textField) {
            textField.setMaxWidth(Double.MAX_VALUE);
        }
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    private void updateMethodFields() {
        boolean cash = "Cash".equals(methodBox.getValue());
        cashReceivedField.setVisible(cash);
        cashReceivedField.setManaged(cash);
        cardHolderField.setVisible(!cash);
        cardHolderField.setManaged(!cash);
        cardNumberField.setVisible(!cash);
        cardNumberField.setManaged(!cash);
        cvvField.setVisible(!cash);
        cvvField.setManaged(!cash);
    }

    private void updateFinalAmount() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            double discount = discountField.getText().isBlank()
                    ? 0
                    : Double.parseDouble(discountField.getText().trim());
            if (amount > 0 && discount >= 0 && discount < 100) {
                finalAmountLabel.setText(String.format(Locale.US, "%.2f EGP",
                        amount * (1 - discount / 100)));
                return;
            }
        } catch (NumberFormatException ignored) {
        }
        finalAmountLabel.setText("-- EGP");
    }

    private void processPayment() {
        try {
            int memberId = Integer.parseInt(memberIdField.getText().trim());
            String memberName = memberNameField.getText().trim();
            String item = itemField.getText().trim();
            double amount = Double.parseDouble(amountField.getText().trim());
            double discount = discountField.getText().isBlank()
                    ? 0
                    : Double.parseDouble(discountField.getText().trim());

            Payment payment;
            if ("Cash".equals(methodBox.getValue())) {
                double received = Double.parseDouble(cashReceivedField.getText().trim());
                payment = new CashPayment(memberId, memberName, item, amount, discount, received);
            } else {
                payment = new CardPayment(memberId, memberName, item, amount, discount,
                        cardHolderField.getText(), cardNumberField.getText(), cvvField.getText());
            }

            clubManager.recordPayment(payment);
            rows.setAll(clubManager.getPaymentHistory());
            lastReceiptPayment = payment;
            renderReceipt(payment);
            showMessage("Payment completed successfully. "
                    + (payment instanceof CashPayment cash
                            ? String.format(Locale.US, "Change: %.2f EGP", cash.getChange())
                            : "Card payment simulated successfully."),
                    "msg-success");
            clearSensitiveCardFields();
        } catch (NumberFormatException ex) {
            showMessage("Enter valid numbers for Member ID, amount, discount and cash received.", "msg-error");
        } catch (InvalidInputException | EntityNotFoundException | PaymentFailedException ex) {
            showMessage(ex.getMessage(), "msg-error");
        }
    }

    private void clearSensitiveCardFields() {
        cardNumberField.clear();
        cvvField.clear();
    }

    private void clearForm() {
        memberPicker.setValue(null);
        activityPicker.setValue(null);
        lastAutoFilledItem = "";
        memberIdField.clear();
        memberNameField.clear();
        itemField.clear();
        amountField.clear();
        discountField.setText("0");
        cashReceivedField.clear();
        cardHolderField.clear();
        clearSensitiveCardFields();
        formMessage.setText("");
    }

    private void showMessage(String message, String styleClass) {
        formMessage.getStyleClass().setAll(styleClass);
        formMessage.setText(message);
    }
}