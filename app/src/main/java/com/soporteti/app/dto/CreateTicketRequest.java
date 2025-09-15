package com.soporteti.app.dto;

public class CreateTicketRequest {
    public String title;
    public String description;
    public String priority;     // "LOW|MEDIUM|HIGH"
    public Long   assignee_id;  // opcional
    public String location;     // NUEVO (lugar)
}
