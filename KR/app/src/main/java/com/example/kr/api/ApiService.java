package com.example.kr.api;

import com.example.kr.models.*;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    @POST("login.php")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("registration.php")
    Call<RegisterResponse> register(@Body RegisterRequest request);

    @POST("update_profile.php")
    Call<UpdateProfileResponse> updateProfile(@Body UpdateProfileRequest request);

    @Multipart
    @POST("upload_avatar.php")
    Call<UpdateProfileResponse> uploadAvatar(
            @Part("user_id") RequestBody userId,
            @Part MultipartBody.Part avatar
    );

    @POST("save_test_progress.php")
    Call<TestProgressResponse> saveTestProgress(@Body TestProgressRequest request);

    @GET("get_lessons.php")
    Call<LessonsResponse> getLessons(@Query("user_id") int userId);

    @GET("get_test_results.php")
    Call<TestResultsResponse> getTestResults(@Query("user_id") int userId);
}