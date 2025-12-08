package com.example.kr;

import com.example.kr.models.LoginRequest;
import com.example.kr.models.LoginResponse;
import com.example.kr.models.RegisterRequest;
import com.example.kr.models.RegisterResponse;
import com.example.kr.models.TestProgressRequest;
import com.example.kr.models.TestProgressResponse;
import com.example.kr.models.UpdateProfileRequest;
import com.example.kr.models.UpdateProfileResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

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
}
