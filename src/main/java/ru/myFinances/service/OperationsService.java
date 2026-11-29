package ru.myFinances.service;


import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.myFinances.dao.BudgetDao;
import ru.myFinances.dao.UserDao;
import ru.myFinances.entity.Card;
import ru.myFinances.entity.dto.OperationDto;

@Service
public class OperationsService {

    private final UserDao dao;
    private final AuthorizationService authorizationService;
    private final BudgetDao budgetDao;
    private final CountingService countingService;
    @Autowired
    public OperationsService(UserDao dao, AuthorizationService authorizationService, BudgetDao budgetDao,CountingService countingService) {
        this.dao = dao;
        this.authorizationService = authorizationService;
        this.budgetDao = budgetDao;
        this.countingService = countingService;
    }

    public OperationDto findAllOperation(HttpSession session) {

        String userLogin = (String) session.getAttribute("login");

        if (userLogin == null)
            return new OperationDto(null);

        return new OperationDto(dao.getCardUser(userLogin).getAllOperations());
    }

    public long parseToLong(String str) {
        str = str.replaceAll("\\s+", "");
        return Long.parseLong(str);
    }

    public void validParam(String type, String category, String amount, String budget) throws Exception {

        if (category.isBlank() || amount.isBlank() || (budget.isBlank() && type.equals("расход")))
            throw new Exception("Не все поля были заполнены");

        long numberAmount = parseToLong(amount);

        long numberBudget = 0;

        if (!budget.isBlank()) {
            numberBudget = parseToLong(budget);
        }

        if (numberBudget < 0)
            throw new Exception("Бюджет не может быть отрицательным");

        if (numberAmount < 0)
            throw new Exception("Сумма не может быть отрицательной");

    }


    public void addOperation(HttpSession session, String type, String category, String amount, String budget) throws Exception {

        String userLogin;

        if ((userLogin = authorizationService.getCredentialsLogin(session)) == null)
            return;

        long amountNumber = 0;


        try {
            amountNumber = Long.parseLong(amount);
        } catch (NumberFormatException e) {
            return;
        }

        if(type.equalsIgnoreCase("расход")) {
            Card cardUser = dao.getCardUser(userLogin);
            if (cardUser.getBalance() - amountNumber < 0)
                throw new Exception("Недостаточно средств");
        }

        dao.addOperation(userLogin, type, category, amountNumber);
        countingService.addBudget(userLogin,type,category,budget,amountNumber);

    }


}
