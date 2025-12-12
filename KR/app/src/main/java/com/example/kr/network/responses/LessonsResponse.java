package com.example.kr.network.responses;

import com.example.kr.models.Lesson;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class LessonsResponse {
    @SerializedName("status")
    public boolean status;
    @SerializedName("message")
    public String message;
    @SerializedName("lessons")
    public List<Lesson> lessons;
}
