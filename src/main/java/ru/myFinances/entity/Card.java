package ru.myFinances.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Card implements Serializable {

    private List<Operations> operations;
    private long balance;

    public Card() {
        operations = new ArrayList<>();
        balance = 0;
    }

    public void addOperation(Operations operation) {
        operations.add(operation);
    }

    public void removeOperation(long id) {
        Iterator<Operations> iterator = operations.iterator();
        while (iterator.hasNext()) {
            Operations item = iterator.next();
            if (item.getId() == id)
                iterator.remove();
        }
    }

    public long getBalance() {
        return balance;
    }

    public void updateOperation(Operations operation) {
        removeOperation(operation.getId());
        addOperation(operation);
    }

    public List<Operations> getAllOperations() {
        return new ArrayList<>(operations);
    }

    public void clearOperations() {
        operations.clear();
    }

    public void plusBalance(long balance) {
        this.balance += balance;
    }

    public void minusBalance(long balance) {
        this.balance -= balance;
    }

}
