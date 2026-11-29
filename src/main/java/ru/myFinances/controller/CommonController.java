package ru.myFinances.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.myFinances.entity.dto.BudgetDto;
import ru.myFinances.entity.dto.OperationDto;
import ru.myFinances.exceptions.BudgetLimitException;
import ru.myFinances.service.AuthorizationService;
import ru.myFinances.service.CountingService;
import ru.myFinances.service.OperationsService;

@Controller
public class CommonController {

    private final AuthorizationService authorizationService;
    private final OperationsService operationsService;
    private final CountingService countingService;

    @Autowired
    public CommonController(AuthorizationService service, OperationsService operationsService, CountingService countingService) {
        this.authorizationService = service;
        this.operationsService = operationsService;
        this.countingService = countingService;
    }

    @RequestMapping("/")
    public String redirectHomePage() {
        return "redirect:/home";
    }

    @RequestMapping("/home")
    public String getMainPage(HttpSession session, Model model) {

        if (authorizationService.checkSession(session))
            return "redirect:/login";

        BudgetDto dtoBudget = countingService.findAllBudgets(session);
        OperationDto operationDto = operationsService.findAllOperation(session);
        String userName = authorizationService.getCredentialsLogin(session);

        model.addAttribute("operations", operationDto.getAllOperations());
        model.addAttribute("incomes", dtoBudget.getIncome());
        model.addAttribute("expends", dtoBudget.getExpend());
        model.addAttribute("amountIncome", dtoBudget.getAmountIncome());
        model.addAttribute("amountExpend", dtoBudget.getAmountExpend());
        model.addAttribute("balance", dtoBudget.getBalance());
        model.addAttribute("userName", userName);

        return "main-page";
    }

    @RequestMapping(value = "/add-operation", method = RequestMethod.POST)
    public String addOperation(HttpSession session, @RequestParam String type
            , @RequestParam String category, @RequestParam String amount,
                               @RequestParam(name = "budget", required = false) String budget, RedirectAttributes attr) {

        if (authorizationService.checkSession(session))
            return "redirect:/login";

        try {
            operationsService.validParam(type, category, amount, budget);
            operationsService.addOperation(session, type, category, amount, budget);
        } catch (BudgetLimitException e) {
            attr.addFlashAttribute("budgetExceeded", e.getMessage());
            return "redirect:/home";
        }catch (NumberFormatException e) {
            attr.addFlashAttribute("addOperationFail", "Укажите число");
            return "redirect:/home";
        } catch (Exception e) {
            attr.addFlashAttribute("addOperationFail", e.getMessage());
            return "redirect:/home";
        }

        return "redirect:/home";
    }


    @RequestMapping("/login")
    public String getLoginPage() {
        return "login-page";
    }

    @RequestMapping(value = "/auth", method = RequestMethod.POST)
    public String authorisations(@RequestParam String login, @RequestParam String password, HttpSession session, RedirectAttributes attr) {

        if (!authorizationService.checkUserSession(login, password, session, attr))
            return "redirect:/login";

        return "redirect:/home";

    }

    @RequestMapping("/register")
    public String getRegisterPage() {
        return "register-page";
    }

    @RequestMapping("/add-user")
    public String addUser(@RequestParam String login, @RequestParam String password,
                          @RequestParam String passwordRepeat, HttpSession session, RedirectAttributes attr) {
        if (!authorizationService.addUser(login, password, passwordRepeat, session, attr))
            return "redirect:/register";

        return "redirect:/home";
    }

    @RequestMapping("/exit")
    public String exit(HttpSession session){
        authorizationService.endOfTheSession(session);
        return "redirect:/login";
    }

}
