package com.example.kr.data;

import android.content.Context;

import com.example.kr.models.Test;
import com.example.kr.models.TestQuestion;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class TestLoader {

    public static Test load(Context context, String path) {
        try {
            BufferedReader r = new BufferedReader(
                    new InputStreamReader(context.getAssets().open(path))
            );

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            r.close();

            JSONObject root = new JSONObject(sb.toString());
            JSONArray arr = root.getJSONArray("questions");

            List<TestQuestion> qs = new ArrayList<>();

            for (int i = 0; i < arr.length(); i++) {
                JSONObject q = arr.getJSONObject(i);
                JSONArray ans = q.getJSONArray("answers");

                List<String> answers = new ArrayList<>();
                for (int j = 0; j < ans.length(); j++) {
                    answers.add(ans.getString(j));
                }

                qs.add(new TestQuestion(
                        q.getString("question"),
                        answers,
                        q.getString("correct")
                ));
            }

            return new Test(qs);

        } catch (Exception e) {
            return null;
        }
    }
}
