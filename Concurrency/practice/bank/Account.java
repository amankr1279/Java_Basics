package practice.bank;

import java.util.concurrent.locks.ReentrantLock;

public class Account {
    public String userName;
    private final ReentrantLock lock = new ReentrantLock();
    private int balance;

    public Account(String name, int amount) {
        this.userName = name;
        this.balance = amount;
    }

    public ReentrantLock getLock() {
        return lock;
    }
    
    public int getBalance() {
        return balance;
    }
    public void setBalance(int balance) {
        this.balance = balance;
    }
}
