package ru.cad.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import java.util.*;
import okhttp3.Credentials;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.*;

public class MainActivity extends Activity {
    static class Task { String title; String description; boolean completed; }
    interface TaskApi {
        @GET("api") Call<List<Task>> list(@Header("Authorization") String authorization);
    }

    private Call<List<Task>> pending;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.main);
        EditText user = findViewById(R.id.user);
        EditText password = findViewById(R.id.password);
        Button load = findViewById(R.id.load);
        TextView status = findViewById(R.id.status);
        ListView list = findViewById(R.id.tasks);
        ArrayAdapter<String> rows = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        list.setAdapter(rows);
        TaskApi api = new Retrofit.Builder().baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create()).build().create(TaskApi.class);
        load.setOnClickListener(v -> {
            rows.clear();
            load.setEnabled(false);
            status.setText("Загрузка…");
            pending = api.list(Credentials.basic(user.getText().toString(), password.getText().toString()));
            pending.enqueue(new Callback<List<Task>>() {
                public void onResponse(Call<List<Task>> call, Response<List<Task>> response) {
                    if (call.isCanceled()) return;
                    load.setEnabled(true);
                    if (!response.isSuccessful() || response.body() == null) {
                        status.setText(response.code() == 401 ? "Проверьте логин и пароль" : "Ошибка HTTP " + response.code());
                        return;
                    }
                    for (Task task : response.body()) {
                        rows.add((task.completed ? "✓ " : "• ") + task.title + " — " + task.description);
                    }
                    status.setText("Задач: " + rows.getCount());
                }
                public void onFailure(Call<List<Task>> call, Throwable error) {
                    if (call.isCanceled()) return;
                    load.setEnabled(true);
                    status.setText("Не удалось получить задачи: " + error.getLocalizedMessage());
                }
            });
        });
    }

    @Override protected void onDestroy() {
        if (pending != null) pending.cancel();
        super.onDestroy();
    }
}
