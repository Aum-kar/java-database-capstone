package com.project.back_end.DTO;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Login request body. The identifier is the email for doctors and patients
 * (the frontend sends it as "email"); "identifier" is accepted as an alias.
 */
public class Login {

    private String email;
    private String password;

    public Login() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @JsonIgnore
    public String getIdentifier() {
        return email;
    }

    public void setIdentifier(String identifier) {
        this.email = identifier;
    }
}
