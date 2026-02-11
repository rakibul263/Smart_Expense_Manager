package com.expensemanager.controller;

import com.expensemanager.MainApp;
import com.expensemanager.dao.CategoryDAO;
import com.expensemanager.model.Category;
import com.expensemanager.model.Transaction;
import com.expensemanager.model.User;
import com.expensemanager.service.AuthService;
import com.expensemanager.service.TransactionService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ExpenseController {

    @FXML private ComboBox<String> typeComboBox;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private TextField customCategoryField;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private TextArea noteArea;
    @FXML private Label errorLabel;

    private TransactionService transactionService;
    private CategoryDAO categoryDAO;
    private User currentUser;

    private static Transaction editingTransaction;

    public static void setEditingTransaction(Transaction transaction) {
        editingTransaction = transaction;
    }

    public void initialize() {
        transactionService = new TransactionService();
        categoryDAO = new CategoryDAO();
        currentUser = AuthService.getCurrentUser();

        typeComboBox.setItems(FXCollections.observableArrayList("EXPENSE", "INCOME"));
        typeComboBox.getSelectionModel().selectFirst();

        updateCategories();
        typeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateCategories());

        // Listener for "Other" category selection
        categoryComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && "Other".equalsIgnoreCase(newVal.getName())) {
                customCategoryField.setVisible(true);
                customCategoryField.setManaged(true);
            } else {
                customCategoryField.setVisible(false);
                customCategoryField.setManaged(false);
                customCategoryField.clear();
            }
        });

        datePicker.setValue(LocalDate.now());

        if (editingTransaction != null) {
            prefillForm();
        }
    }

    private void prefillForm() {
        typeComboBox.setValue(editingTransaction.getType());
        amountField.setText(String.valueOf(editingTransaction.getAmount()));
        datePicker.setValue(editingTransaction.getDate());
        noteArea.setText(editingTransaction.getNote());

        // Select category
        for (Category c : categoryComboBox.getItems()) {
            if (c.getId() == editingTransaction.getCategoryId()) {
                categoryComboBox.setValue(c);
                break;
            }
        }
        // Handle if category is "Other" or custom not in list?
        // For now assuming existing categories.
    }

    private void updateCategories() {
        String type = typeComboBox.getValue();
        List<Category> allCategories = categoryDAO.getAllCategories();
        List<Category> filtered = allCategories.stream()
            .filter(c -> c.getType().equals(type))
            .collect(Collectors.toList());

        categoryComboBox.setItems(FXCollections.observableArrayList(filtered));
        if (!filtered.isEmpty()) {
            categoryComboBox.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void handleSave() {
        try {
            String type = typeComboBox.getValue();
            Category category = categoryComboBox.getValue();
            String customCategoryName = customCategoryField.getText().trim();

            // Handle Custom Category
            if (category != null && "Other".equalsIgnoreCase(category.getName())) {
                if (customCategoryName.isEmpty()) {
                    errorLabel.setText("Please enter a custom category name.");
                    return;
                }
                // Check if it already exists to avoid duplicates
                Category existing = categoryDAO.getCategoryByName(customCategoryName);
                if (existing != null) {
                    category = existing;
                } else {
                    // Create new category
                    Category newCategory = new Category(0, customCategoryName, type); // ID 0 is ignored on insert
                    int newId = categoryDAO.addCategory(newCategory);
                    if (newId != -1) {
                         newCategory.setId(newId);
                         category = newCategory;
                    } else {
                        errorLabel.setText("Failed to save custom category.");
                        return;
                    }
                }
            }

            double amount = Double.parseDouble(amountField.getText());
            LocalDate date = datePicker.getValue();
            String note = noteArea.getText();

            if (category == null || date == null) {
                errorLabel.setText("Please fill all fields.");
                return;
            }

            Transaction transaction = new Transaction(
                currentUser.getId(),
                category.getId(),
                amount,
                type,
                date,
                note
            );

            boolean success;
            if (editingTransaction != null) {
                transaction.setId(editingTransaction.getId());
                success = transactionService.updateTransaction(transaction);
            } else {
                success = transactionService.addTransaction(transaction);
            }

            if (success) {
                // Clear state
                editingTransaction = null;
                MainApp.setRoot("view/dashboard");
            } else {
                errorLabel.setText("Failed to save transaction.");
            }
        } catch (NumberFormatException e) {
            errorLabel.setText("Invalid amount.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancel() throws IOException {
        editingTransaction = null; // Clear state
        MainApp.setRoot("view/dashboard");
    }
}

