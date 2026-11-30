package ru.myFinances.entity.dto;

import ru.myFinances.entity.Budget;

import java.util.List;

public class BudgetDto {
    private final List<Budget> listIncome;
    private final List<Budget> listExpend;
    private final long amountIncome;
    private final long amountExpend;
    private final long balance;

    public BudgetDto(List<Budget> listIncome,List<Budget> listExpend, long amountIncome, long amountExpend, long balance){
        this.listIncome = List.copyOf(listIncome);
        this.listExpend = List.copyOf(listExpend);
        this.amountIncome = amountIncome;
        this.amountExpend = amountExpend;
        this.balance = balance;
    }

    public List<Budget> getIncome(){
        return listIncome;
    }
    public List<Budget> getExpend(){
        return listExpend;
    }

    public long getAmountIncome(){
        return amountIncome;
    }
    public long getAmountExpend(){
        return amountExpend;
    }

    public long getBalance(){
        return balance;
    }

}
