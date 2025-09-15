package com.soporteti.app.dto;

public class LoginResponse {
    public boolean ok;
    public String token;
    public com.soporteti.app.dto.ApiUser user; // <- necesario para leer role
}
