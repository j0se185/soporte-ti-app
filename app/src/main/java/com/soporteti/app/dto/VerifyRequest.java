package com.soporteti.app.dto;

public class VerifyRequest {
    public Boolean approve;
    public String message;

    public VerifyRequest(Boolean approve, String message) {
        this.approve = approve;
        this.message = message;
    }
}
