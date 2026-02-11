package com.expensemanager.controller;

import com.expensemanager.MainApp;
import com.expensemanager.model.Transaction;
import com.expensemanager.model.User;
import com.expensemanager.service.AuthService;
import com.expensemanager.service.TransactionService;
import com.expensemanager.util.PDFGenerator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class ReportController {

    @FXML private Label statusLabel;

    private TransactionService transactionService;
    private User currentUser;

    public void initialize() {
        transactionService = new TransactionService();
        currentUser = AuthService.getCurrentUser();
    }

    @FXML
    private void handleMonthlyReport() {
        generateReport(true);
    }

    @FXML
    private void handleYearlyReport() {
        generateReport(false);
    }

    private void generateReport(boolean isMonthly) {
        FileChooser fileChooser = new FileChooser();
        String type = isMonthly ? "Monthly" : "Yearly";
        fileChooser.setTitle("Save " + type + " Report");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName(type + "ExpenseReport.pdf");

        File file = fileChooser.showSaveDialog(statusLabel.getScene().getWindow());

        if (file != null) {
            List<Transaction> transactions = transactionService.getTransactionsByUser(currentUser.getId());

            // Filter
            List<Transaction> filtered;
            int currentYear = java.time.LocalDate.now().getYear();
            int currentMonth = java.time.LocalDate.now().getMonthValue();

            if (isMonthly) {
                filtered = transactions.stream()
                    .filter(t -> t.getDate().getYear() == currentYear && t.getDate().getMonthValue() == currentMonth)
                    .toList();
            } else {
                filtered = transactions.stream()
                    .filter(t -> t.getDate().getYear() == currentYear)
                    .toList();
            }

            if (filtered.isEmpty()) {
                statusLabel.setText("No transactions found for this period.");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            PDFGenerator.generateReport(file.getAbsolutePath(), filtered);
            statusLabel.setText(type + " report saved: " + file.getName());
            statusLabel.setStyle("-fx-text-fill: green;");
        }
    }

    @FXML
    private void handleBack() throws IOException {
        MainApp.setRoot("view/dashboard");
    }
}
