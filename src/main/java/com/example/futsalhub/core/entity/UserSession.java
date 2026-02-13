package com.example.futsalhub.core.entity;

public class UserSession {
    private static UserSession instance;
    private User loggedUser;

    private UserSession( ) { }

    public static synchronized UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void setLoggedUser(User user) {
        this.loggedUser = user;
    }

    public User getLoggedUser() {
        return loggedUser;
    }

    public void cleanUserSession() {
        loggedUser = null;
    }
}
