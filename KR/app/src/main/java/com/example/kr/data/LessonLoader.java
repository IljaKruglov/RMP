package com.example.kr.data;

import android.content.Context;
import android.util.Log;

import com.example.kr.models.Lesson;
import com.example.kr.models.Paragraph;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class LessonLoader {

    public static Lesson load(Context context, String assetPath) {
        try {

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(context.getAssets().open(assetPath))
            );

            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
            reader.close();

            JSONObject root = new JSONObject(json.toString());

            String lessonTitle = root.getString("title");
            JSONArray arr = root.getJSONArray("paragraphs");

            List<Paragraph> paragraphs = new ArrayList<>();

            for (int i = 0; i < arr.length(); i++) {
                JSONObject p = arr.getJSONObject(i);
                paragraphs.add(
                        new Paragraph(
                                p.getString("title"),
                                p.getString("text")
                        )
                );
            }

            return new Lesson(lessonTitle, paragraphs);

        } catch (Exception e) {
            Log.e("LessonLoader", "Ошибка загрузки урока", e);
            return null;
        }
    }
}
