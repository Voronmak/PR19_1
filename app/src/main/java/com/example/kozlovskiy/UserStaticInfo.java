package com.example.kozlovskiy;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    public static final String POSITION = "position";
    public static final String USERS_SIGN_IN_INFO = "UsersSignInInfo";
    public static final String USERS_PROFILE_INFO = "UsersProfileInfo";
    public static final String PASSWORD = "password";
    public static final String PROFILE_ID = "profileId";
    public static final String NAME = "name";
    public static final String AGE = "age";
    public static final String STATE = "state";
    public static final String APP_PREFERENCES = "mysettings";
    public static final String LOGIN = "login";
    public static final String PROFILE_ID_EXTRA = "profile_id";
    public static String profileId;
    public static String currentLogin;
    public static String currentName;
    public static int currentAge;
    public static String currentState;

    public static final List<User> users = new ArrayList<>();

    public UserStaticInfo() {
        if (users.isEmpty()) {
            users.add(new User("Иван", "Я устал", 19, 0));
            users.add(new User("Анна", "На связи", 20, 1));
            users.add(new User("Пётр", "Отошёл", 21, 2));
            users.add(new User("Мария", "Работаю", 18, 0));
        }
    }
}
