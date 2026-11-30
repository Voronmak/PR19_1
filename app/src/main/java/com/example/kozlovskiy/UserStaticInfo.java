package com.example.kozlovskiy;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    public static final String POSITION = "position";

    public static final List<User> users = new ArrayList<>();

    public UserStaticInfo() {
        if (users.size() == 0) {
            AddUsersInList();
        }
    }

    private void AddUsersInList() {
        users.add(new User("Иван", "Я устал", 19, 0));
        users.add(new User("Анна", "На связи", 20, 1));
        users.add(new User("Пётр", "Отошёл", 21, 2));
        users.add(new User("Мария", "Работаю", 18, 0));
    }
}
