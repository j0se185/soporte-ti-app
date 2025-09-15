package com.soporteti.app.net;

import com.soporteti.app.dto.AddCommentRequest;
import com.soporteti.app.dto.ApiUser;
import com.soporteti.app.dto.CreateTicketRequest;
import com.soporteti.app.dto.CreateUserRequest;
import com.soporteti.app.dto.LoginRequest;
import com.soporteti.app.dto.LoginResponse;
import com.soporteti.app.dto.SetPasswordRequest;
import com.soporteti.app.dto.TicketDetail;
import com.soporteti.app.dto.TicketSummary;
import com.soporteti.app.dto.UpdateUserRequest;
import com.soporteti.app.dto.VerifyRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ---------- AUTH ----------
    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest body);

    // ---------- TICKETS ----------
    @GET("tickets")
    Call<List<TicketSummary>> listTickets(@Query("trash") boolean trash);

    // Lista del técnico autenticado (según tu backend actual: /api/tech/tickets)
    @GET("tech/tickets")
    Call<List<TicketSummary>> myAssigned(
            @Query("status") String status,
            @Query("priority") String priority,
            @Query("q") String q,
            @Query("trash") boolean trash
    );

    @POST("tickets")
    Call<TicketDetail> createTicket(@Body CreateTicketRequest body);

    @GET("tickets/{id}")
    Call<TicketDetail> ticketDetail(@Path("id") long id);

    @POST("tickets/{id}/resolve")
    Call<TicketDetail> resolve(@Path("id") long id, @Body AddCommentRequest body);

    // Papelera / Restaurar (tu backend los expone como PUT)
    @PUT("tickets/{id}/trash")
    Call<Void> trash(@Path("id") long id);

    @PUT("tickets/{id}/restore")
    Call<Void> restore(@Path("id") long id);

    // Verificar (aprobar / no aprobar) — NUEVO
    @POST("tickets/{id}/verify")
    Call<TicketDetail> verify(@Path("id") long id, @Body VerifyRequest body);

    // ---------- ADMIN / USERS ----------
    @GET("admin/users")
    Call<List<ApiUser>> adminListUsers(@Query("q") String q);

    @GET("admin/techs")
    Call<List<ApiUser>> adminListTechs();

    @POST("admin/users")
    Call<ApiUser> adminCreateUser(@Body CreateUserRequest body);

    @GET("admin/users/{id}")
    Call<ApiUser> adminGetUser(@Path("id") long id);

    @PUT("admin/users/{id}")
    Call<ApiUser> adminUpdateUser(@Path("id") long id, @Body UpdateUserRequest body);

    @POST("admin/users/{id}/password")
    Call<ApiUser> adminSetPassword(@Path("id") long id, @Body SetPasswordRequest body);
}
