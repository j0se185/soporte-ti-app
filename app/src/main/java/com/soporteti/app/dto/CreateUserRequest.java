package com.soporteti.app.dto;

import com.google.gson.annotations.SerializedName;

public class CreateUserRequest {
    public String username;          // login (obligatorio)
    public String password;          // contraseña (obligatorio)

    @SerializedName("full_name")
    public String full_name;         // nombres + apellidos (obligatorio)

    // opcionales
    public String email;             // puede ser null
    public String role;              // "ADMIN" | "TECH" | "USER" (si no envías, el backend puede asumir por defecto)
    public String phone;             // si tu backend lo usa; si no, déjalo null
    public Boolean active;           // idem
}
