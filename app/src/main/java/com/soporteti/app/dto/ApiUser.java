package com.soporteti.app.dto;

import com.google.gson.annotations.SerializedName;


public class ApiUser {
    public Long id;
    public String username;

    // asegura el mismo nombre que envía la API
    @SerializedName("full_name")
    public String full_name;

    public String email;
    public String role; // "ADMIN" | "TECH" | "USER"
}
