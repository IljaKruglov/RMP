package com.example.kr.network.responses;

import com.example.kr.models.User;
import com.google.gson.annotations.SerializedName;

public class RegisterResponse {
    @SerializedName("status")
    public boolean status;
    @SerializedName("message")
    public String message;
    @SerializedName("token")
    public String token;
    @SerializedName("user")
    public User user;
}
