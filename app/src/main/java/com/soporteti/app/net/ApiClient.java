package com.soporteti.app.net;

import android.content.Context;
import com.soporteti.app.util.TokenStore;
import java.util.concurrent.TimeUnit;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Emulador de Android Studio -> localhost del PC
    private static final String BASE_URL = "http://10.0.2.2:8080/api/"; // <- con /api/ y BARRA FINAL

    public static ApiService service(Context ctx){
        HttpLoggingInterceptor log = new HttpLoggingInterceptor();
        log.setLevel(HttpLoggingInterceptor.Level.BODY);

        Interceptor auth = chain -> {
            Request original = chain.request();
            String token = TokenStore.getToken(ctx);
            Request.Builder b = original.newBuilder();
            if (token != null && !token.isEmpty()) {
                b.header("Authorization", "Bearer " + token);
            }
            return chain.proceed(b.build());
        };

        OkHttpClient http = new OkHttpClient.Builder()
                .addInterceptor(auth)
                .addInterceptor(log)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL) // <- importante
                .client(http)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }
}
