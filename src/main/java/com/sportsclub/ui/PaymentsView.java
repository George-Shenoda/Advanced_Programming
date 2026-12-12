package com.sportsclub.ui;

import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.exceptions.PaymentFailedException;
import com.sportsclub.model.CardPayment;
import com.sportsclub.model.CashPayment;
import com.sportsclub.model.Member;
import com.sportsclub.model.Payment;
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
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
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
    private final VBox root;

    private final ComboBox<Member> memberPicker = new ComboBox<>(memberOptions);
    private final TextField memberIdField = new TextField();
    private final TextField memberNameField = new TextField();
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
    private final TextArea receiptArea = new TextArea();
    private final TableView<Payment> historyTable = new TableView<>();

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
     * Refreshes the member selector and payment history table from {@link ClubManager}.
     */
    public final void refresh() {
        Member previouslySelected = memberPicker.getValue();
        memberOptions.setAll(clubManager.getMembers());
        if (previouslySelected != null) {
            for (Member m : memberOptions) {
                if (m.getId() == previouslySelected.getId()) {
                    memberPicker.setValue(m);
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
        formCard.setPrefWidth(520);
        receiptCard.setPrefWidth(390);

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
        addField(grid, 3, "Activity / subscription", itemField);
        addField(grid, 4, "Original amount (EGP)", amountField);
        addField(grid, 5, "Discount (%)", discountField);
        addField(grid, 6, "Payment method", methodBox);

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

    private VBox buildReceiptCard() {
        Label title = sectionTitle("Receipt preview");
        receiptArea.setEditable(false);
        receiptArea.setWrapText(true);
        receiptArea.setPromptText("A receipt will appear here after a successful payment.");
        receiptArea.setPrefRowCount(19);
        receiptArea.getStyleClass().add("receipt-area");
        VBox.setVgrow(receiptArea, Priority.ALWAYS);

        Button copyButton = new Button("Copy receipt");
        copyButton.getStyleClass().add("secondary-btn");
        copyButton.setPadding(new Insets(8, 14, 8, 14));
        copyButton.setOnAction(e -> {
            if (receiptArea.getText().isBlank()) {
                showMessage("No receipt to copy yet.", "msg-info");
                return;
            }
            ClipboardContent clip = new ClipboardContent();
            clip.putString(receiptArea.getText());
            Clipboard.getSystemClipboard().setContent(clip);
            showMessage("Receipt copied to clipboard.", "msg-info");
        });

        VBox card = new VBox(12, title, receiptArea, copyButton);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("ui-card");
        return card;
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
            receiptArea.setText(payment.generateReceipt());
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