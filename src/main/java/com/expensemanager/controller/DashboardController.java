package com.expensemanager.controller;

import com.expensemanager.MainApp;
import com.expensemanager.model.Transaction;
import com.expensemanager.model.User;
import com.expensemanager.service.AuthService;
import com.expensemanager.service.FinanceAnalyzerService;
import com.expensemanager.service.TransactionService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label dashboardWelcomeLabel;
    @FXML private Label balanceLabel;
    @FXML private Label incomeLabel;
    @FXML private Label expenseLabel;
    @FXML private Label insightLabel;

    @FXML private PieChart expensePieChart;
    @FXML private BarChart<String, Number> expenseBarChart;

    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, String> dateColumn;
    @FXML private TableColumn<Transaction, String> typeColumn;
    @FXML private TableColumn<Transaction, String> categoryColumn;
    @FXML private TableColumn<Transaction, Double> amountColumn;
    @FXML private TableColumn<Transaction, Void> actionColumn;
    @FXML private javafx.scene.control.ComboBox<String> sortComboBox;

    private TransactionService transactionService;
    private FinanceAnalyzerService analyzerService;
    private User currentUser;

    public void initialize() {
        try {
            transactionService = new TransactionService();
            analyzerService = new FinanceAnalyzerService();
            currentUser = AuthService.getCurrentUser();

            if (currentUser == null) {
                System.err.println("DashboardController: Current user is null. Redirecting to login.");
                // Use runLater to safely modify UI if called from background, though initialize is usually FX thread.
                javafx.application.Platform.runLater(() -> {
                    try {
                        MainApp.setRoot("view/login");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
                return;
            }

            if (welcomeLabel != null) {
                welcomeLabel.setText(currentUser.getName());
            }
            if (dashboardWelcomeLabel != null) {
                dashboardWelcomeLabel.setText("Welcome to Your Dashboard, " + currentUser.getName());
                dashboardWelcomeLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #22C55E;");
            }

            setupTable();
            setupSorting();

            try {
                loadData();
            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("DashboardController: Error loading data.");
                if (insightLabel != null) {
                    insightLabel.setText("Error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("DashboardController: Critical error in initialize.");
        }
    }

    private void setupTable() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountColumn.setCellFactory(column -> new javafx.scene.control.TableCell<Transaction, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("৳%.2f", amount));
                    // Optional: Color code rows? For now just format.
                }
            }
        });

        // Auto-sizing columns
        // Action Column
        actionColumn.setCellFactory(param -> new javafx.scene.control.TableCell<>() {
            private final javafx.scene.control.Button editBtn = new javafx.scene.control.Button("Edit");
            private final javafx.scene.control.Button deleteBtn = new javafx.scene.control.Button("Delete");
            private final javafx.scene.layout.HBox pane = new javafx.scene.layout.HBox(editBtn, deleteBtn);

            {
                pane.setSpacing(10);
                editBtn.getStyleClass().add("btn-action");
                deleteBtn.getStyleClass().add("btn-delete");

                editBtn.setOnAction(event -> {
                    Transaction transaction = getTableView().getItems().get(getIndex());
                    handleEditTransaction(transaction);
                });

                deleteBtn.setOnAction(event -> {
                    Transaction transaction = getTableView().getItems().get(getIndex());
                    handleDeleteTransaction(transaction);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });
    }

    private void setupSorting() {
        sortComboBox.setItems(FXCollections.observableArrayList(
            "Date (Newest)", "Date (Oldest)",
            "Amount (High -> Low)", "Amount (Low -> High)"
        ));
        sortComboBox.getSelectionModel().selectFirst();
        sortComboBox.valueProperty().addListener((obs, oldVal, newVal) -> loadData());
    }

    private void loadData() {
        List<Transaction> transactions = transactionService.getTransactionsByUser(currentUser.getId());

        // Sorting Logic
        String sortType = sortComboBox.getValue();
        if (sortType != null) {
            switch (sortType) {
                case "Date (Newest)":
                    transactions.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));
                    break;
                case "Date (Oldest)":
                    transactions.sort((t1, t2) -> t1.getDate().compareTo(t2.getDate()));
                    break;
                case "Amount (High -> Low)":
                    transactions.sort((t1, t2) -> Double.compare(t2.getAmount(), t1.getAmount()));
                    break;
                case "Amount (Low -> High)":
                    transactions.sort((t1, t2) -> Double.compare(t1.getAmount(), t2.getAmount()));
                    break;
            }
        }

        ObservableList<Transaction> observableTransactions = FXCollections.observableArrayList(transactions);
        transactionTable.setItems(observableTransactions);

        double income = transactionService.getTotalIncome(transactions);
        double expense = transactionService.getTotalExpense(transactions);
        double balance = income - expense;

        incomeLabel.setText(String.format("+৳%.2f", income));
        expenseLabel.setText(String.format("-৳%.2f", expense));

        if (balance >= 0) {
            balanceLabel.setText(String.format("+৳%.2f", balance));
            balanceLabel.setStyle("-fx-text-fill: -fx-success; -fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 10 0 0 0;");
        } else {
            balanceLabel.setText(String.format("-৳%.2f", Math.abs(balance)));
            balanceLabel.setStyle("-fx-text-fill: -fx-danger; -fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 10 0 0 0;");
        }

        // Insights
        List<String> insights = analyzerService.generateInsights(transactions);
        if (!insights.isEmpty()) {
            insightLabel.setText(insights.get(0)); // Show top insight
        } else {
            insightLabel.setText("No insights yet.");
        }

        loadCharts(transactions);
    }

    private void loadCharts(List<Transaction> transactions) {
        // Pie Chart
        if (expensePieChart != null) {
            Map<String, Double> expensesByCategory = transactionService.getExpenseByCategory(transactions);
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            expensesByCategory.forEach((category, amount) -> {
                pieData.add(new PieChart.Data(category, amount));
            });
            expensePieChart.setData(pieData);
        }

        // Bar Chart (Income vs Expense)
        if (expenseBarChart != null) {
            XYChart.Series<String, Number> incomeSeries = new XYChart.Series<>();
            incomeSeries.setName("Income");
            incomeSeries.getData().add(new XYChart.Data<>("Total", transactionService.getTotalIncome(transactions)));

            XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
            expenseSeries.setName("Expense");
            expenseSeries.getData().add(new XYChart.Data<>("Total", transactionService.getTotalExpense(transactions)));

            expenseBarChart.getData().clear();
            expenseBarChart.getData().addAll(incomeSeries, expenseSeries);
        }
    }

    private void handleEditTransaction(Transaction transaction) {
        try {
            // Pass transaction to ExpenseController via a static holder or session service
            // For simplicity, we can use a static field in ExpenseController
            ExpenseController.setEditingTransaction(transaction);
            MainApp.setRoot("view/expense_form");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleDeleteTransaction(Transaction transaction) {
        if (transactionService.deleteTransaction(transaction.getId())) {
            loadData(); // Refresh table
        }
    }

    @FXML
    private void handleAddTransaction() throws IOException {
        ExpenseController.setEditingTransaction(null); // Clear editing state
        MainApp.setRoot("view/expense_form");
    }

    @FXML
    private void handleViewReports() throws IOException {
        MainApp.setRoot("view/reports");
    }

    @FXML
    private void handleLogout() throws IOException {
        AuthService.logout();
        MainApp.setRoot("view/login");
    }


}

