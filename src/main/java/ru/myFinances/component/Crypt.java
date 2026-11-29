package ru.myFinances.component;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class Crypt {

    public String hash(String password){
        return BCrypt.withDefaults().hashToString(12, password.toCharArray());
    }

    public boolean verification(String password, String hash){
        return BCrypt.verifyer().verify(password.toCharArray(),hash).verified;
    }

}
