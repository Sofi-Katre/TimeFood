package com.example.timefood;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton; // Добавлено
import android.widget.MediaController;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private TextView titleView, ingredientsView, stepsView;
    private RadioGroup filterGroup;
    private VideoView videoView;
    private ImageButton btnVoice; // Добавлено: иконка озвучки
    private MediaPlayer voicePlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Инициализация UI
        titleView = findViewById(R.id.recipeTitle);
        ingredientsView = findViewById(R.id.recipeIngredients);
        stepsView = findViewById(R.id.recipeSteps);
        filterGroup = findViewById(R.id.filterGroup);
        videoView = findViewById(R.id.recipeVideo);
        btnVoice = findViewById(R.id.btnVoice); // Инициализация кнопки

        // 1. Звук при запуске
        playShortEffect(R.raw.start_sound);

        // Слушатель для кнопки озвучки
        btnVoice.setOnClickListener(v -> playLocalizedVoice());

        // Слушатели для смены категорий
        filterGroup.setOnCheckedChangeListener((group, checkedId) -> updateRecipeContent(checkedId));

        // Кнопки смены языка
        findViewById(R.id.btnRu).setOnClickListener(v -> changeLanguage("ru"));
        findViewById(R.id.btnEn).setOnClickListener(v -> changeLanguage("en"));
        findViewById(R.id.btnFr).setOnClickListener(v -> changeLanguage("fr"));

        updateRecipeContent(filterGroup.getCheckedRadioButtonId());
    }

    private void updateRecipeContent(int checkedId) {
        // 2. Звук при переходе (клик по категории)
        playShortEffect(R.raw.click_sound);

        stopMultimedia();

        if (checkedId == R.id.radioBreakfast) {
            titleView.setText(R.string.cat_breakfast);
            ingredientsView.setText(R.string.ingredients_breakfast);
            stepsView.setText(R.string.steps_breakfast);

            // Показываем видео и кнопку голоса только для завтрака
            showVideo(R.raw.video_breakfast);
            btnVoice.setVisibility(View.VISIBLE);

        } else if (checkedId == R.id.radioLunch) {
            titleView.setText(R.string.cat_lunch);
            ingredientsView.setText(R.string.ingredients_lunch);
            stepsView.setText(R.string.steps_lunch);
            btnVoice.setVisibility(View.GONE);
        } else if (checkedId == R.id.radioDinner) {
            titleView.setText(R.string.cat_dinner);
            ingredientsView.setText(R.string.ingredients_dinner);
            stepsView.setText(R.string.steps_dinner);
            btnVoice.setVisibility(View.GONE);
        }
    }

    private void playShortEffect(int resId) {
        MediaPlayer mp = MediaPlayer.create(this, resId);
        if (mp != null) {
            mp.setOnCompletionListener(MediaPlayer::release);
            mp.start();
        }
    }

    private void playLocalizedVoice() {
        // Останавливаем, если уже играет, чтобы не накладывалось
        if (voicePlayer != null) {
            voicePlayer.stop();
            voicePlayer.release();
            voicePlayer = null;
        }

        String lang = AppCompatDelegate.getApplicationLocales().toLanguageTags();

        int voiceRes;
        if (lang.contains("en")) {
            voiceRes = R.raw.breakfastvoice_eng;
        } else if (lang.contains("fr")) {
            voiceRes = R.raw.breakfastvoice_fr;
        } else {
            voiceRes = R.raw.breakfastvoice_ru;
        }

        voicePlayer = MediaPlayer.create(this, voiceRes);
        if (voicePlayer != null) {
            voicePlayer.start();
        }
    }

    private void showVideo(int resId) {
        videoView.setVisibility(View.VISIBLE);
        Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + resId);
        videoView.setVideoURI(uri);

        MediaController mc = new MediaController(this);
        videoView.setMediaController(mc);
        mc.setAnchorView(videoView);
        // Видео НЕ запускается автоматически (start() удален)
    }

    private void stopMultimedia() {
        if (voicePlayer != null) {
            voicePlayer.stop();
            voicePlayer.release();
            voicePlayer = null;
        }
        videoView.stopPlayback();
        videoView.setVisibility(View.GONE);
    }

    private void changeLanguage(String langCode) {
        LocaleListCompat appLocale = LocaleListCompat.forLanguageTags(langCode);
        AppCompatDelegate.setApplicationLocales(appLocale);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopMultimedia();
    }
}
