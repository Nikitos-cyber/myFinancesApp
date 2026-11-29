package ru.myFinances.component;


import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import ru.myFinances.dao.BudgetDao;
import ru.myFinances.dao.UserDao;
import ru.myFinances.entity.Budget;
import ru.myFinances.entity.Card;
import ru.myFinances.entity.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SavingDaoToFile {
    private BudgetDao budgetDao;
    private UserDao userDao;

    @Value("${path.database.key}")
    private String dir;
    @Value("${file.database.name}")
    private String fileName;

    public SavingDaoToFile(BudgetDao budgetDao, UserDao userDao) {
        this.budgetDao = budgetDao;
        this.userDao = userDao;
    }

    @SuppressWarnings("unchecked")
    @PostConstruct
    public void init() {
        Path path = getPath();
        if(!Files.exists(path))
            return;
        try (ObjectInputStream objectInputStream = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(path)))){
            Object objectBudgetDao = objectInputStream.readObject();
            Object objectUserDao = objectInputStream.readObject();

            if(!(objectBudgetDao instanceof ConcurrentHashMap<?,?>) || !(objectUserDao instanceof ConcurrentHashMap<?,?>) )
                throw new IllegalStateException();

            budgetDao.setBudgetDao((ConcurrentHashMap<String, Set<Budget>>) objectBudgetDao);
            userDao.setUserDao((ConcurrentHashMap<User, Card>)objectUserDao);

        } catch (Exception e) {
            System.err.println("[ERROR] " + e.getMessage());
        }
    }

    @PreDestroy
    public void destroy() {
        try(ObjectOutputStream outputStream = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(getPath())))){
            outputStream.writeObject(budgetDao.getBudgetDao());
            outputStream.writeObject(userDao.getUserDao());
            outputStream.flush();
        } catch (IOException e) {
            System.err.print("[ERROR]" + e.getMessage());
        }
    }

    public Path getPath(){
        Path pathDir = Paths.get(System.getProperty(dir));
        return pathDir.resolve(fileName);
    }
}
