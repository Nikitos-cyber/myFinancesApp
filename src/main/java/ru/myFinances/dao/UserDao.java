package ru.myFinances.dao;

import org.springframework.stereotype.Repository;
import ru.myFinances.entity.Card;
import ru.myFinances.entity.Operations;
import ru.myFinances.entity.User;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserDao {
    private ConcurrentHashMap<User, Card> dao;


    public UserDao(){
        dao = new ConcurrentHashMap<>();
    }

    public void addUser(User user){

        dao.put(user,new Card());

    }

    public void setUserDao(ConcurrentHashMap<User, Card> dao){
        this.dao = new ConcurrentHashMap<>(dao);
    }

    public ConcurrentHashMap<User, Card> getUserDao(){
       return new ConcurrentHashMap<>(dao);
    }

    public Card getCardUser(String login){

       Map.Entry<User, Card> entry = dao.entrySet()
                .stream()
                .filter(e-> e.getKey().getLogin().equals(login))
                .findFirst()
                .orElse(null);

        if(entry == null)
            return null;

        return entry.getValue();

    }

    public void addOperation(String login, String type, String category, long amount ){
        Operations operation = new Operations(type,category,amount);
        Iterator<Map.Entry<User, Card>> entryIterator = dao.entrySet().iterator();
        while(entryIterator.hasNext()){
            Map.Entry<User, Card> entry = entryIterator.next();
            if(entry.getKey().getLogin().equals(login)){
                entry.getValue().addOperation(operation);
            }
        }
    }

    public Set<User> getUserAll(){
        if(dao.isEmpty())
            return new HashSet<>();
        return new HashSet<>(dao.keySet());
    }

}
