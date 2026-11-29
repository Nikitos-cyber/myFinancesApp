package ru.myFinances.exceptions;

public class BudgetLimitException extends Exception{
    public BudgetLimitException(String message){
        super(message);
    }
}
