package practice.bank;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class BankSystem {
    // people will transfer money to other people. This needs to happen correctly.

    private ConcurrentHashMap<String, Account> register = new ConcurrentHashMap<>();

    private boolean validateUser(String user) {
        return user != null && register.containsKey(user);
    }

    private boolean validateMoney(int amount) {
        return amount > 0;
    }
    
    public void sendMoney(String from, String to, int amount)  {
        try {
            if (!(validateUser(from) && validateUser(to)) || from.equals(to)) {
                throw new Exception("Invalid user ids");
            }
            if (!validateMoney(amount)) {
                throw new Exception("Invalid transfer amount");
            }

            ReentrantLock fromLock = register.get(from).getLock();
            ReentrantLock toLock = register.get(to).getLock();
            // take locks alphabetically to prevent deadlocks
            if (from.compareTo(to) < 0) {
                fromLock.lock();
                toLock.lock();
            } else {
                toLock.lock();
                fromLock.lock();
            }   
            
            try {
                int fromBalance = getBalance(from);
                if (fromBalance < amount) {
                    throw new Exception("Invalid transfer amount");
                }
                register.get(from).setBalance(fromBalance - amount);
                int toBalance = getBalance(to);
                register.get(to).setBalance(toBalance + amount);
            } finally {
                fromLock.unlock();
                toLock.unlock();
            }  

        } catch (Exception e) {
            System.err.printf("Transfer failed from %s to %s for %d: %s%n", from, to, amount, e.getMessage());
        }
    }

    public void deposit(String user, int amount) throws Exception {
        if (user == null ) {
            throw new Exception("Invalid user id");
        }
        if (!validateMoney(amount)) {
            throw new Exception("Invalid deposit amount");
        }
        if (register.putIfAbsent(user, new Account(user, amount)) != null) {
            throw new Exception("Account already exists for " + user);
        }
    }

    public int getBalance(String user) throws Exception {
        if (!validateUser(user)) {
            throw new Exception("Invalid user id");
        }
        ReentrantLock lock = register.get(user).getLock();
        lock.lock();
        int balance = 0;
        try {
            balance = register.get(user).getBalance();
        } catch (Exception ex) {
            throw new Exception(ex);
        } finally {
            lock.unlock();
        }
        return balance;
    }

    public static void main(String[] args) throws Exception {
        BankSystem bankSystem = new BankSystem();
        bankSystem.deposit("Alice", 100);
        bankSystem.deposit("Bob", 110);

        // alice and bob try to send money to each other
        Thread t1 = new Thread(() -> bankSystem.sendMoney("Alice", "Bob", 30), "Alice to Bob");

        Thread t2 = new Thread(() -> bankSystem.sendMoney("Bob", "Alice", 90), "Bob to Alice");

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println(bankSystem.getBalance("Alice"));
        System.out.println(bankSystem.getBalance("Bob"));
        
    }

}
