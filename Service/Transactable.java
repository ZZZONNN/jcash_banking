package jcash.service;

import jcash.model.User;

public interface Transactable {
    void cashIn(User user, double amount);
    void transfer(User sender, String receiverMobile, double amount);
    void showTransactionLogs(User user);
}
