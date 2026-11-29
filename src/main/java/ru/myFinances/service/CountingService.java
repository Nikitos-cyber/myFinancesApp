package ru.myFinances.service;


import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.myFinances.dao.BudgetDao;
import ru.myFinances.dao.UserDao;
import ru.myFinances.entity.Budget;
import ru.myFinances.entity.Card;
import ru.myFinances.entity.dto.BudgetDto;
import ru.myFinances.exceptions.BudgetLimitException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CountingService {

    private final UserDao dao;
    private final BudgetDao budgetDao;
    private final AuthorizationService authorizationService;

    @Autowired
    public CountingService(UserDao dao, BudgetDao budgetDao, AuthorizationService authorizationService) {
        this.dao = dao;
        this.budgetDao = budgetDao;
        this.authorizationService = authorizationService;
    }

    public void addIncomeBudget(String userLogin, long amountNumber, String category, String type) {
        dao.getCardUser(userLogin).plusBalance(amountNumber); //можно вынести в OperationService (Обязательно при удалении сервиса)
        Budget newBudget = new Budget(category, type, 0, amountNumber);
        Budget oldBudget = budgetDao.findBudget(userLogin, newBudget);
        if (oldBudget == null)
            budgetDao.addBudgetCategory(userLogin, newBudget);
        else {
            newBudget.plusAmount(oldBudget.getAmount());
            budgetDao.updateBudget(userLogin, newBudget);
        }
    }

    public void addExpendBudget(String userLogin, String category, String type, long amountNumber, String budget) throws Exception {
        long budgetNumber = 0;
        try {
            budgetNumber = Long.parseLong(budget);
        } catch (NumberFormatException e) {
            return;
        }

        Card cardUser = dao.getCardUser(userLogin);
        cardUser.minusBalance(amountNumber); //можно вынести в OperationService (Обязательно при удалении сервиса)

        Budget newBudget = new Budget(category, type, budgetNumber, amountNumber);
        Budget oldBudget = budgetDao.findBudget(userLogin, newBudget);
        if (oldBudget == null)
            budgetDao.addBudgetCategory(userLogin, new Budget(category, type, budgetNumber, amountNumber));
        else {
            newBudget.setBudget(oldBudget.getBudgetCategory());
            newBudget.plusAmount(oldBudget.getAmount());
            budgetDao.updateBudget(userLogin, newBudget);
            if (newBudget.getLimit() < 0)
                throw new BudgetLimitException("Превышен бюджет категории «" + category + "»");
        }
    }

    public void addBudget(String userLogin, String type, String category, String budget, long amountNumber) throws Exception {
        if ((budget == null || budget.isBlank()) && !type.equals("расход")) {
            addIncomeBudget(userLogin, amountNumber, category, type);
        } else if (budget != null && type.equals("расход")) {
            addExpendBudget(userLogin, category, type, amountNumber, budget);
        }
    }

    private List<Budget> find(HttpSession session, String searchAttr) {
        String userLogin = (String) session.getAttribute("login");
        return budgetDao.getAllBudgetCategoryUser(userLogin)
                .stream()
                .filter(e -> e.getType().equalsIgnoreCase(searchAttr))
                .collect(Collectors.toList());
    }

    private List<Budget> findIncomeAll(HttpSession session) {
        return find(session, "доход");
    }

    private List<Budget> findExpendAll(HttpSession session) {
        return find(session, "расход");
    }


    public BudgetDto findAllBudgets(HttpSession session) {
        List<Budget> income = findIncomeAll(session);
        List<Budget> expend = findExpendAll(session);
        long amountIncome = countingCategories(income);
        long amountExpend = countingCategories(expend);

        String userLogin = authorizationService.getCredentialsLogin(session);

        long balance = 0;

        if (userLogin != null)
            balance = dao.getCardUser(userLogin).getBalance();

        return new BudgetDto(income, expend, amountIncome, amountExpend, balance);
    }

    private long countingCategories(List<Budget> list) {
        return list.stream()
                .mapToLong(Budget::getAmount)
                .sum();
    }


}
