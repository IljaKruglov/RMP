package com.example.kr.network;

import com.google.gson.Gson;

public class GsonWrapper {
    private static final Gson gson = new Gson();

    public static <T> T fromObject(Object obj, Class<T> cls) {
        if (obj == null) return null;
        String json = gson.toJson(obj);
        return gson.fromJson(json, cls);
    }
}
