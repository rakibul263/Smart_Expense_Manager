package com.expensemanager.controller;

import com.expensemanager.MainApp;
import com.expensemanager.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private AuthService authService;

    public void initialize() {
        authService = new AuthService();
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill all fields.");
            return;
        }

        if (authService.login(email, password)) {
            try {
                if (AuthService.isAdmin()) {
                    MainApp.setRoot("view/admin_dashboard");
                } else {
                    MainApp.setRoot("view/dashboard");
                }
            } catch (IOException e) {
                e.printStackTrace();
                errorLabel.setText("Error loading dashboard.");
            }
        } else {
            errorLabel.setText("Invalid email or password.");
        }
    }

    @FXML
    private void goToRegister() throws IOException {
        MainApp.setRoot("view/register");
    }

    @FXML
    private void goToForgotPassword() throws IOException {
        MainApp.setRoot("view/forgot_password");
    }
}
