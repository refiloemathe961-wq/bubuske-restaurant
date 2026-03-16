package com.example.restaurant.controller;

import com.example.restaurant.app.App;
import com.example.restaurant.database.DatabaseManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginController {

    // ── Login tab ─────────────────────────────────────────────────────────────
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         loginError;

    // ── Register tab ──────────────────────────────────────────────────────────
    @FXML private TextField     regNameField;
    @FXML private TextField     regEmailField;
    @FXML private PasswordField regPasswordField;
    @FXML private PasswordField regConfirmField;
    @FXML private Label         registerError;
    @FXML private Label         registerSuccess;

    // ── Tab controls ──────────────────────────────────────────────────────────
    @FXML private VBox   loginPanel;
    @FXML private VBox   registerPanel;
    @FXML private Button btnTabLogin;
    @FXML private Button btnTabRegister;

    // ─── Tab switching ────────────────────────────────────────────────────────

    @FXML
    public void showLoginTab() {
        loginPanel.setVisible(true);
        loginPanel.setManaged(true);
        registerPanel.setVisible(false);
        registerPanel.setManaged(false);

        btnTabLogin.setStyle(
                "-fx-background-color: #f5c842;" +
                        "-fx-text-fill: #3a2a1a;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 0;" +
                        "-fx-cursor: hand;");
        btnTabRegister.setStyle(
                "-fx-background-color: #e8e0d8;" +
                        "-fx-text-fill: #8a7a6a;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 0;" +
                        "-fx-cursor: hand;");
    }

    @FXML
    public void showRegisterTab() {
        registerPanel.setVisible(true);
        registerPanel.setManaged(true);
        loginPanel.setVisible(false);
        loginPanel.setManaged(false);

        btnTabRegister.setStyle(
                "-fx-background-color: #f5c842;" +
                        "-fx-text-fill: #3a2a1a;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 0;" +
                        "-fx-cursor: hand;");
        btnTabLogin.setStyle(
                "-fx-background-color: #e8e0d8;" +
                        "-fx-text-fill: #8a7a6a;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 0;" +
                        "-fx-cursor: hand;");
    }

    // ─── LOGIN ────────────────────────────────────────────────────────────────

    @FXML
    public void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        // Validation
        if (email.isEmpty()) {
            showLoginError("Please enter your email address.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showLoginError(
                    "Please enter a valid email address.");
            return;
        }
        if (password.isEmpty()) {
            showLoginError("Please enter your password.");
            return;
        }

        // Check against MySQL database
        String fullName = DatabaseManager.loginUser(
                email, password);

        if (fullName == null) {
            showLoginError(
                    "Incorrect email or password. Please try again.");
            return;
        }

        hideLoginError();
        App.showMainView(fullName);
    }

    // ─── REGISTER ─────────────────────────────────────────────────────────────

    @FXML
    public void handleRegister() {
        String name     = regNameField.getText().trim();
        String email    = regEmailField.getText().trim();
        String password = regPasswordField.getText();
        String confirm  = regConfirmField.getText();

        // Validation
        if (name.isEmpty()) {
            showRegisterError("Please enter your full name.");
            return;
        }
        if (email.isEmpty()) {
            showRegisterError(
                    "Please enter your email address.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showRegisterError(
                    "Please enter a valid email address.");
            return;
        }
        if (password.isEmpty()) {
            showRegisterError("Please create a password.");
            return;
        }
        if (password.length() < 4) {
            showRegisterError(
                    "Password must be at least 4 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            showRegisterError(
                    "Passwords do not match. Please try again.");
            return;
        }

        // Check if email already registered in MySQL
        if (DatabaseManager.emailExists(email)) {
            showRegisterError(
                    "That email is already registered. " +
                            "Please sign in.");
            return;
        }

        // Save new user to MySQL
        boolean ok = DatabaseManager.registerUser(
                name, email, password);

        if (!ok) {
            showRegisterError(
                    "Registration failed. Please try again.");
            return;
        }

        // Success — switch to login tab
        hideRegisterError();
        showRegisterSuccess(
                "Account created! You can now sign in, "
                        + name + ".");
        regNameField.clear();
        regEmailField.clear();
        regPasswordField.clear();
        regConfirmField.clear();
        emailField.setText(email);
        showLoginTab();
    }

    // ─── UI helpers ───────────────────────────────────────────────────────────

    private void showLoginError(String msg) {
        loginError.setText("⚠  " + msg);
        loginError.setVisible(true);
        loginError.setManaged(true);
    }

    private void hideLoginError() {
        loginError.setVisible(false);
        loginError.setManaged(false);
    }

    private void showRegisterError(String msg) {
        registerError.setText("⚠  " + msg);
        registerError.setVisible(true);
        registerError.setManaged(true);
        registerSuccess.setVisible(false);
        registerSuccess.setManaged(false);
    }

    private void showRegisterSuccess(String msg) {
        registerSuccess.setText("✔  " + msg);
        registerSuccess.setVisible(true);
        registerSuccess.setManaged(true);
        registerError.setVisible(false);
        registerError.setManaged(false);
    }

    private void hideRegisterError() {
        registerError.setVisible(false);
        registerError.setManaged(false);
    }
}