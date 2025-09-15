package com.soporteti.app.dto;

public class CommentDTO {
    public Long id;

    // autor del comentario (opcionales, según tu API)
    public Long userId;
    public String authorName;
    public String username;

    // cuerpo del comentario (dejamos varios alias para ser compatibles)
    public String text;      // <- el que usa la app
    public String comment;
    public String body;
    public String content;
    public String message;

    // fecha/hora
    public String createdAt;
    public String updatedAt;
}
