package ru.myFinances.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Operations implements Serializable {
    private final LocalDateTime time;
    private final String type;
    private final String category;
    private final long amount;
    private static long counterOperations = 0;
    private final long id;

    public Operations(String type,String category, long amount){
        time = LocalDateTime.now();
        this.type = type.substring(0,1).toUpperCase(Locale.ROOT) + type.substring(1).toLowerCase(Locale.ROOT);
        this.category = category.substring(0,1).toUpperCase(Locale.ROOT) + category.substring(1).toLowerCase(Locale.ROOT);
        this.amount = type.equalsIgnoreCase("расход") ? amount * -1 : amount;
        id = counterOperations++;
    }

    public String getTime(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return time.format(formatter);
    }

    public String getType(){
        return type;
    }

    public String getCategory(){
        return category;
    }

    public long getAmount(){
        return amount;
    }

    public long getId(){
        return id;
    }

}
