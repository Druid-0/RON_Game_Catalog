package com.ron.gamecatalog.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.ui.auth.LoginActivity;
import com.ron.gamecatalog.ui.main.MainActivity;
import com.ron.gamecatalog.utils.PreferenceManager;

/**
 * SplashActivity - Загрузочный экран приложения
 * Проверяет авторизацию пользователя и перенаправляет на соответствующий экран
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 секунды
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        preferenceManager = new PreferenceManager(this);

        // Задержка для отображения splash screen
        new Handler(Looper.getMainLooper()).postDelayed(this::checkAuthAndNavigate, SPLASH_DELAY);
    }

    /**
     * Проверяет авторизацию и переходит на соответствующий экран
     */
    private void checkAuthAndNavigate() {
        // Всегда переходим на главный экран (регистрация необязательна)
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish(); // Закрываем SplashActivity, чтобы нельзя было вернуться назад
    }

    @Override
    public void onBackPressed() {
        // Блокируем кнопку "Назад" на splash screen
        // Ничего не делаем
    }
}
