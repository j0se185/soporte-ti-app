package com.soporteti.app.dto;

import com.google.gson.annotations.SerializedName;

public class TicketSummary {
    public Long id;
    public String title;

    public String status;
    public String priority;

    @SerializedName("updated_at")
    public String updatedAt;

    // NUEVOS (coinciden con el backend)
    @SerializedName("created_at")
    public String createdAt;

    @SerializedName("user_name")
    public String userName;

    @SerializedName("assignee_name")
    public String assigneeName;

    public String location;
}
