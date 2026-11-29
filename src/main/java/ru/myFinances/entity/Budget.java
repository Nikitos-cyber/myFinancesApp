package ru.myFinances.entity;

import java.io.Serializable;
import java.util.Objects;

public class Budget implements Serializable {

    private final String nameCategory;
    private long budgetCategory;
    private final String type;
    private long amount;
    private long limit;

    public Budget(String nameCategory, String type, long budgetCategory, long amount) {
        this.nameCategory = nameCategory;
        this.budgetCategory = budgetCategory;
        this.type = type;
        this.amount = amount;
        if (type.equalsIgnoreCase("расход"))
            limit = budgetCategory - amount;
        else limit = 0;
    }

    public String getNameCategory() {
        return nameCategory;
    }

    public long getBudgetCategory() {
        return budgetCategory;
    }

    public String getType() {
        return type;
    }

    public void setBudget(long newBudget) {
        this.budgetCategory = newBudget;
    }
    public long getAmount(){return amount;}

    public void plusAmount(long amountNew) {
        this.amount += amountNew;
        this.limit = budgetCategory - amount;
    }

    public long getLimit() {
        return limit;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object)
            return true;
        if (object == null || getClass() != object.getClass())
            return false;

        Budget budgetOther = (Budget) object;

        return Objects.equals(nameCategory, budgetOther.nameCategory);
    }

    @Override
    public int hashCode() {
        int hash = 1;
        return 31 * hash + (nameCategory != null ? nameCategory.hashCode() : 0);
    }

}
