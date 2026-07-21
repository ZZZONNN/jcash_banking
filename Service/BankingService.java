package jcash.service;

import jcash.model.User;

public abstract class BankingService {
    public abstract User login(String mobileNumber, String pin);

    public double checkBalance(User user) {
        return user.getBalance();
    }
}
