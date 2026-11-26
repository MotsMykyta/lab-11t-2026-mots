package model;

import exceptions.DailyLimitExceededException;
import exceptions.InsufficientFundsException;
import exceptions.InvalidAmountException;

public class CheckingAccount extends BankAccount {
    private double dailyWithdrawalLimit = 300.0;

    public CheckingAccount(String customerName, Long accountNumber, Long userId, String userPassword) {
        super(customerName, accountNumber, userId, userPassword);
    }

    public double getDailyWithdrawalLimit() {
        return dailyWithdrawalLimit;
    }

    public void setDailyWithdrawalLimit(double dailyWithdrawalLimit) {
        this.dailyWithdrawalLimit = dailyWithdrawalLimit;
    }

    @Override
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new InvalidAmountException("Сума внеску повинна бути більше 0");
        }
        setAccountBalance(getAccountBalance() + amount);
    }

    @Override
    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new InvalidAmountException("Сума зняття повинна бути більше 0");
        }
        if (amount > dailyWithdrawalLimit) {
            throw new DailyLimitExceededException("Сума перевищує денний ліміт зняття (" + dailyWithdrawalLimit + ")");
        }
        if (amount > getAccountBalance()) {
            throw new InsufficientFundsException("Недостатньо коштів на рахунку");
        }
        setAccountBalance(getAccountBalance() - amount);
    }
}
