package com.example.kr.network;

import com.example.kr.network.responses.LessonsResponse;
import com.example.kr.network.responses.LoginResponse;
import com.example.kr.network.responses.RegisterResponse;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {
    @POST("login.php")
    Call<LoginResponse> login(@Body Map<String, String> body);

    @POST("register.php")
    Call<RegisterResponse> register(@Body Map<String, String> body);

    @GET("lessons.php")
    Call<LessonsResponse> getLessons();
}
