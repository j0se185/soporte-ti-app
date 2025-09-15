package com.soporteti.app.dto;

import com.google.gson.annotations.SerializedName;

public class UpdateUserRequest {
    public String username;          // opcional
    @SerializedName("full_name")
    public String full_name;         // opcional
    public String email;             // opcional
    public String role;              // opcional -> "ADMIN" | "TECH" | "USER"
    public String phone;             // opcional (si tu backend lo maneja)
    public Boolean active;           // opcional
}
