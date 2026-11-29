package ru.myFinances.dao;

import org.springframework.stereotype.Repository;
import ru.myFinances.entity.Budget;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class BudgetDao {
    private ConcurrentHashMap<String, Set<Budget>> budgetDao;

    public BudgetDao (){
        budgetDao = new ConcurrentHashMap<>();
    }

    public void setBudgetDao(ConcurrentHashMap<String, Set<Budget>> budgetDao){
        this.budgetDao = budgetDao;
    }

    public ConcurrentHashMap<String, Set<Budget>>  getBudgetDao(){
        return budgetDao;
    }

    public Set<Budget> getAllBudgetCategoryUser(String login){
        if(!budgetDao.containsKey(login))
            return new HashSet<>();
        return new HashSet<>(budgetDao.get(login));
    }

    public void addBudgetCategory(String login, Budget budget){
        if(!budgetDao.containsKey(login)) {
            budgetDao.put(login, new HashSet<>());
        }

        budgetDao.get(login).add(budget);
    }

    public Budget findBudget(String login, Budget budget){
        if(!budgetDao.containsKey(login))
            return null;
       return  budgetDao.get(login)
               .stream()
               .filter(e -> e.equals(budget))
               .findFirst()
               .orElse(null);
    }

    public void removeBudget(String login, Budget budget){
        if(budgetDao.containsKey(login)){
           budgetDao.get(login).removeIf(e-> e.equals(budget));
        }
    }


    public void updateBudget(String login, Budget budget){
        removeBudget(login,budget);
        addBudgetCategory(login,budget);
    }

}
