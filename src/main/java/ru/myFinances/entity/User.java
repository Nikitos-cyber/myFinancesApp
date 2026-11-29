package ru.myFinances.entity;

import java.io.Serializable;
import java.util.Objects;

public class User implements Serializable {
    private final String login;
    private final String password;

    public User (String login, String password){
        this.login = login;
        this.password = password;
    }

    @Override
    public boolean equals(Object o){
        if(this == o)
            return true;

        if(o == null || getClass() != o.getClass()) return false;

        User otherUser = (User) o;

        return Objects.equals(login,otherUser.login);

    }

    public String getLogin(){
        return login;
    }

    public String getPassword(){return password;}

    @Override
    public int hashCode(){
        int hash = 11;
        hash = 31 * hash + (login != null ? login.hashCode() : 0);
        return 31 * hash + (password != null ? password.hashCode() : 0);
    }

}
