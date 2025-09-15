package com.soporteti.app.dto;

import java.util.List;

public class TicketDetail {

    public Long id;

    // Título (algunas APIs usan "name")
    public String title;
    public String name;

    // Descripción
    public String description;

    // Estado / prioridad
    public String status;
    public String priority;

    // Fechas (posibles alias)
    public String createdAt;
    public String updatedAt;
    public String created_at;
    public String updated_at;

    // Ubicación
    public String location;

    // --- Solicitante / Técnico como OBJETOS (lo que devuelve tu backend) ---
    public ApiUser user;      // solicitante
    public ApiUser assignee;  // técnico

    // --- Alternativas por compatibilidad (si vinieran como scalars) ---
    public Long userId;
    public Long requesterId;
    public String userName;
    public String requesterName;

    public Long assigneeId;
    public String assigneeName;

    // Comentarios (para extraer solución si hace falta)
    public List<CommentDTO> comments;

    public String displayTitle() {
        return (title != null && !title.isEmpty())
                ? title
                : (name != null ? name : "");
    }
}
