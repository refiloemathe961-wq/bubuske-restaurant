package com.example.restaurant.controller;

import com.example.restaurant.app.App;
import com.example.restaurant.database.DatabaseManager;
import com.example.restaurant.Model.MenuItem;
import com.example.restaurant.Model.Order;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.util.Duration;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    // ── Checkboxes — Main Dishes ──────────────────────────────────────────────
    @FXML private CheckBox cbPap;
    @FXML private CheckBox cbBraai;
    @FXML private CheckBox cbBunny;
    @FXML private CheckBox cbKota;
    @FXML private CheckBox cbSmiley;

    // ── Radio Buttons — Desserts ──────────────────────────────────────────────
    @FXML private RadioButton rbChocCake;
    @FXML private RadioButton rbIceCream;
    @FXML private RadioButton rbMelktert;
    @FXML private RadioButton rbMalva;
    @FXML private RadioButton rbWaffle;

    // ── ComboBox — Drinks ─────────────────────────────────────────────────────
    @FXML private ComboBox<String> cboDrink;

    // ── Payment ───────────────────────────────────────────────────────────────
    @FXML private TextField tfTotal;
    @FXML private TextField tfTendered;
    @FXML private TextField tfChange;

    // ── Header ────────────────────────────────────────────────────────────────
    @FXML private Label welcomeLabel;
    @FXML private Label clockLabel;
    @FXML private Label dateLabel;

    // ── Model ─────────────────────────────────────────────────────────────────
    private final Order order = new Order();

    // ── Menu Items ────────────────────────────────────────────────────────────
    private static final MenuItem PAP       =
            new MenuItem("Main Dish", "Pap & Boerewors",        55.0);
    private static final MenuItem BRAAI     =
            new MenuItem("Main Dish", "Braai Chops",            85.0);
    private static final MenuItem BUNNY     =
            new MenuItem("Main Dish", "Bunny Chow",             60.0);
    private static final MenuItem KOTA      =
            new MenuItem("Main Dish", "Kota Loaded",            45.0);
    private static final MenuItem SMILEY    =
            new MenuItem("Main Dish", "Smiley Special",         70.0);
    private static final MenuItem CHOCCAKE  =
            new MenuItem("Dessert",   "Chocolate Fudge Cake",   38.0);
    private static final MenuItem ICECREAM  =
            new MenuItem("Dessert",   "Triple Scoop Ice Cream", 30.0);
    private static final MenuItem MELKTERT  =
            new MenuItem("Dessert",   "Melktert",               28.0);
    private static final MenuItem MALVA     =
            new MenuItem("Dessert",   "Malva Pudding",          32.0);
    private static final MenuItem WAFFLE    =
            new MenuItem("Dessert",   "Belgian Waffle",         35.0);
    private static final MenuItem AMARULA   =
            new MenuItem("Drink",     "Amarula Cream",          55.0);
    private static final MenuItem SAVANNA   =
            new MenuItem("Drink",     "Savanna Cider",          30.0);
    private static final MenuItem ROOIBOS   =
            new MenuItem("Drink",     "Rooibos Iced Tea",       20.0);
    private static final MenuItem MAHEWU    =
            new MenuItem("Drink",     "Mahewu",                 15.0);
    private static final MenuItem MAGEU     =
            new MenuItem("Drink",     "Mageu Shake",            18.0);
    private static final MenuItem CREAMSODA =
            new MenuItem("Drink",     "Cream Soda Float",       22.0);

    // ── Formatters ────────────────────────────────────────────────────────────
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");

    // ─── Initialize ───────────────────────────────────────────────────────────

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        startLiveClock();
    }

    private void startLiveClock() {
        Timeline clock = new Timeline(
                new KeyFrame(Duration.ZERO, e -> {
                    clockLabel.setText(
                            LocalTime.now().format(TIME_FMT));
                    dateLabel.setText(
                            LocalDate.now().format(DATE_FMT));
                }),
                new KeyFrame(Duration.seconds(1))
        );
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    // ─── Set username from login ──────────────────────────────────────────────

    public void setUsername(String username) {
        order.setCashierName(username);
        if (welcomeLabel != null)
            welcomeLabel.setText("Welcome, " + username);
    }

    // ─── Update total ─────────────────────────────────────────────────────────

    @FXML
    public void updateTotal() {
        order.clearItems();

        if (cbPap.isSelected())    order.addItem(PAP);
        if (cbBraai.isSelected())  order.addItem(BRAAI);
        if (cbBunny.isSelected())  order.addItem(BUNNY);
        if (cbKota.isSelected())   order.addItem(KOTA);
        if (cbSmiley.isSelected()) order.addItem(SMILEY);

        if (rbChocCake.isSelected()) order.addItem(CHOCCAKE);
        if (rbIceCream.isSelected()) order.addItem(ICECREAM);
        if (rbMelktert.isSelected()) order.addItem(MELKTERT);
        if (rbMalva.isSelected())    order.addItem(MALVA);
        if (rbWaffle.isSelected())   order.addItem(WAFFLE);

        String drink = cboDrink.getValue();
        if (drink != null) {
            switch (drink) {
                case "Amarula Cream (M 55.00)"    ->
                        order.addItem(AMARULA);
                case "Savanna Cider (M 30.00)"    ->
                        order.addItem(SAVANNA);
                case "Rooibos Iced Tea (M 20.00)" ->
                        order.addItem(ROOIBOS);
                case "Mahewu (M 15.00)"           ->
                        order.addItem(MAHEWU);
                case "Mageu Shake (M 18.00)"      ->
                        order.addItem(MAGEU);
                case "Cream Soda Float (M 22.00)" ->
                        order.addItem(CREAMSODA);
            }
        }

        tfTotal.setText(
                String.format("M %.2f", order.getTotal()));
    }

    // ─── Show Total popup ─────────────────────────────────────────────────────

    @FXML
    public void handleShowTotal() {
        updateTotal();

        if (order.getItems().isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION,
                    "Nothing Selected",
                    "Please select at least one item.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("  YOUR ORDER BREAKDOWN\n");
        sb.append("  ════════════════════════════════════\n\n");

        String lastCat = "";
        for (MenuItem item : order.getItems()) {
            if (!item.getCategory().equals(lastCat)) {
                sb.append(String.format(
                        "  — %s —%n", item.getCategory()));
                lastCat = item.getCategory();
            }
            sb.append(String.format(
                    "   %-30s M %7.2f%n",
                    item.getName(), item.getPrice()));
        }

        sb.append("\n  ════════════════════════════════════\n");
        sb.append(String.format(
                "  %-30s M %7.2f%n",
                "TOTAL DUE:", order.getTotal()));

        TextArea ta = new TextArea(sb.toString());
        ta.setEditable(false);
        ta.setWrapText(false);
        ta.setStyle(
                "-fx-font-family: 'Courier New';" +
                        "-fx-font-size: 13px;");
        ta.setPrefSize(440, 320);

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Your Total — Kasi Kota");
        dialog.setHeaderText(String.format(
                "Total Due:  M %.2f", order.getTotal()));
        dialog.getDialogPane().setContent(ta);
        dialog.getDialogPane().setPrefWidth(480);
        dialog.showAndWait();
    }

    // ─── Confirm purchase ─────────────────────────────────────────────────────

    @FXML
    public void handlePurchase() {
        if (order.getItems().isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "No Items Selected",
                    "Please select at least one item.");
            return;
        }

        double tendered;
        try {
            tendered = Double.parseDouble(
                    tfTendered.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING,
                    "Invalid Input",
                    "Please enter a valid number " +
                            "in Amount Tendered.");
            return;
        }

        order.setAmountTendered(tendered);

        if (!order.isSufficient()) {
            showAlert(Alert.AlertType.WARNING,
                    "Insufficient Funds",
                    String.format(
                            "M %.2f is less than total M %.2f.",
                            tendered, order.getTotal()));
            return;
        }

        tfChange.setText(
                String.format("M %.2f", order.getChange()));

        // Save to MySQL database
        DatabaseManager.saveOrder(
                order.getCashierName(),
                order.getTotal(),
                order.getAmountTendered(),
                order.getChange(),
                order.getItems()
        );

        // Also save to text log
        saveToTextLog();

        // Show receipt
        showReceiptDialog();
    }

    // ─── Save to text file ────────────────────────────────────────────────────

    private void saveToTextLog() {
        try (BufferedWriter w = new BufferedWriter(
                new FileWriter(
                        "transaction_log.txt", true))) {
            w.write(order.generateLogEntry());
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "File Error",
                    "Could not save log:\n" + e.getMessage());
        }
    }

    // ─── Receipt dialog ───────────────────────────────────────────────────────

    private void showReceiptDialog() {
        TextArea ta = new TextArea(order.generateReceipt());
        ta.setEditable(false);
        ta.setWrapText(false);
        ta.setStyle(
                "-fx-font-family: 'Courier New';" +
                        "-fx-font-size: 13px;");
        ta.setPrefSize(460, 440);

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Receipt — Kasi Kota");
        dialog.setHeaderText("Transaction Complete");
        dialog.getDialogPane().setContent(ta);
        dialog.getDialogPane().setPrefWidth(500);
        dialog.showAndWait();
    }

    // ─── Reset ────────────────────────────────────────────────────────────────

    @FXML
    public void handleReset() {
        cbPap.setSelected(false);
        cbBraai.setSelected(false);
        cbBunny.setSelected(false);
        cbKota.setSelected(false);
        cbSmiley.setSelected(false);
        rbChocCake.setSelected(false);
        rbIceCream.setSelected(false);
        rbMelktert.setSelected(false);
        rbMalva.setSelected(false);
        rbWaffle.setSelected(false);
        cboDrink.getSelectionModel().clearSelection();
        tfTotal.clear();
        tfTendered.clear();
        tfChange.clear();
        order.clearItems();
        order.setAmountTendered(0);
    }

    // ─── Logout / Exit ────────────────────────────────────────────────────────

    @FXML public void handleLogout() { App.showLoginView(); }
    @FXML public void handleExit()   { System.exit(0);      }

    // ─── Alert helper ─────────────────────────────────────────────────────────

    private void showAlert(Alert.AlertType type,
                           String title,
                           String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}