package ru.myFinances.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.myFinances.component.Crypt;
import ru.myFinances.dao.UserDao;
import ru.myFinances.entity.User;


@Service
public class AuthorizationService {
    private final UserDao dao;
    private final Crypt crypt;

    @Autowired
    public AuthorizationService(UserDao dao, Crypt crypt) {
        this.dao = dao;
        this.crypt = crypt;
    }

    public boolean checkUser(String login, String password) {
        if (!isValidUserData(login, password))
            return false;

        User user = dao.getUserAll()
                .stream()
                .filter(e -> e.getLogin().equals(login))
                .findFirst()
                .orElse(null);

        if (user == null)
            return false;

        return crypt.verification(password, user.getPassword());
    }

    public boolean checkUserSession(String login, String password, HttpSession session, RedirectAttributes attr) {

        if (!checkUser(login, password)) {
            attr.addFlashAttribute("hasUser", false);
            return false;
        }

        setSessionAuth(session, login);
        return true;
    }

    public boolean addUser(String login, String password, String passwordRepeat,
                           HttpSession session, RedirectAttributes attr) {

        if (!password.equals(passwordRepeat)) {
            attr.addFlashAttribute("passwordsCorrect", false);
            return false;
        }
        if (checkUser(login, password)) {
            attr.addFlashAttribute("hasUser", true);
            return false;
        }

        String passwordHash = crypt.hash(password);

        dao.addUser(new User(login, passwordHash));

        setSessionAuth(session, login);
        return true;
    }

    public void setSessionAuth(HttpSession sessionAuth, String login) {
        sessionAuth.setAttribute("auth", true);
        sessionAuth.setAttribute("login", login);
        sessionAuth.setMaxInactiveInterval(60 * 60);
    }

    public boolean isValidUserData(String login, String password) {
        return !(login.isBlank() || password.isBlank());
    }

    public boolean checkSession(HttpSession session) {
        return session.getAttribute("auth") == null || !(Boolean) session.getAttribute("auth");
    }
    public void endOfTheSession(HttpSession session){
        session.invalidate();
    }


    public String getCredentialsLogin(HttpSession session){
        return (String) session.getAttribute("login");
    }

}
