package com.tms.model;

import com.tms.util.Guard;

public abstract class Person {

    private final String firstName;
    private final String lastName;
    private final String email;

    protected Person(String firstName, String lastName, String email) {
        this.firstName = Guard.requireText(firstName, "firstName", Guard.MAX_NAME_LENGTH);
        this.lastName = Guard.requireText(lastName, "lastName", Guard.MAX_NAME_LENGTH);
        if(email == null || !email.contains("@")){
            throw new IllegalArgumentException("email must contain '@'");
        }
        this.email = Guard.requireEmail(email, "email");
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName(){
        return String.join(" ",firstName, lastName);
    }

    public abstract String role();
}
