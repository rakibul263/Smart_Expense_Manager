package com.expensemanager.service;

import com.expensemanager.dao.TransactionDAO;
import com.expensemanager.model.Transaction;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TransactionService {
    private TransactionDAO transactionDAO;

    public TransactionService() {
        this.transactionDAO = new TransactionDAO();
    }

    public boolean addTransaction(Transaction transaction) {
        return transactionDAO.addTransaction(transaction);
    }

    public List<Transaction> getTransactionsByUser(int userId) {
        return transactionDAO.getTransactionsByUserId(userId);
    }

    public double getTotalIncome(List<Transaction> transactions) {
        return transactions.stream()
            .filter(t -> "INCOME".equals(t.getType()))
            .mapToDouble(Transaction::getAmount)
            .sum();
    }

    public double getTotalExpense(List<Transaction> transactions) {
        return transactions.stream()
            .filter(t -> "EXPENSE".equals(t.getType()))
            .mapToDouble(Transaction::getAmount)
            .sum();
    }

    public double getBalance(List<Transaction> transactions) {
        return getTotalIncome(transactions) - getTotalExpense(transactions);
    }

    public boolean updateTransaction(Transaction transaction) {
        return transactionDAO.updateTransaction(transaction);
    }

    public boolean deleteTransaction(int id) {
        return transactionDAO.deleteTransaction(id);
    }

    // For charts
    public Map<String, Double> getExpenseByCategory(List<Transaction> transactions) {
        return transactions.stream()
            .filter(t -> "EXPENSE".equals(t.getType()))
            .collect(Collectors.groupingBy(
                Transaction::getCategoryName,
                Collectors.summingDouble(Transaction::getAmount)
            ));
    }
}
