package com.example.timefood;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.MediaController;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class MainActivity extends AppCompatActivity {

    // UI компоненты
    private TextView titleView, ingredientsView, stepsView;
    private VideoView videoView;
    private ImageButton btnVoice;
    private RadioGroup filterGroup;

    // Таймеры
    private EditText etTime1;
    private TextView tv1, tv2, tv3;
    private Button btnStart1, btnPause1, btnReset1;
    private Button btnStart2, btnPause2, btnReset2;
    private Button btnStart3, btnPause3, btnReset3;

    private CountDownTimer timer1, timer2, timer3;
    private long timeLeft1 = 0, timeLeft2 = 70_000, timeLeft3 = 45_000;
    private boolean isRunning1=false, isRunning2=false, isRunning3=false;

    // Звуки
    private MediaPlayer sound1, sound2, sound3;
    private MediaPlayer end1, end2, end3;
    private MediaPlayer voicePlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация UI
        titleView = findViewById(R.id.recipeTitle);
        ingredientsView = findViewById(R.id.recipeIngredients);
        stepsView = findViewById(R.id.recipeSteps);
        filterGroup = findViewById(R.id.filterGroup);
        videoView = findViewById(R.id.recipeVideo);
        btnVoice = findViewById(R.id.btnVoice);

        etTime1 = findViewById(R.id.etTime1);
        tv1 = findViewById(R.id.tvDisplay1);
        tv2 = findViewById(R.id.tvDisplay2);
        tv3 = findViewById(R.id.tvDisplay3);

        btnStart1 = findViewById(R.id.btnStart1);
        btnPause1 = findViewById(R.id.btnPause1);
        btnReset1 = findViewById(R.id.btnReset1);

        btnStart2 = findViewById(R.id.btnStart2);
        btnPause2 = findViewById(R.id.btnPause2);
        btnReset2 = findViewById(R.id.btnReset2);

        btnStart3 = findViewById(R.id.btnStart3);
        btnPause3 = findViewById(R.id.btnPause3);
        btnReset3 = findViewById(R.id.btnReset3);

        // Звуки таймеров
        sound1 = MediaPlayer.create(this, R.raw.timer1_sound);
        sound2 = MediaPlayer.create(this, R.raw.timer2_sound);
        sound3 = MediaPlayer.create(this, R.raw.timer3_sound);

        end1 = MediaPlayer.create(this, R.raw.end1);
        end2 = MediaPlayer.create(this, R.raw.end2);
        end3 = MediaPlayer.create(this, R.raw.end3);

        // Кнопки языков
        findViewById(R.id.btnRu).setOnClickListener(v -> changeLanguage("ru"));
        findViewById(R.id.btnEn).setOnClickListener(v -> changeLanguage("en"));
        findViewById(R.id.btnFr).setOnClickListener(v -> changeLanguage("fr"));

        // Озвучка
        btnVoice.setOnClickListener(v -> playLocalizedVoice());

        // Категории
        filterGroup.setOnCheckedChangeListener((group, checkedId) -> updateRecipeContent(checkedId));
        updateRecipeContent(filterGroup.getCheckedRadioButtonId());

        // Таймеры
        setupTimerButtons();

        // Отобразим текущие значения
        updateTimerText(tv1,timeLeft1);
        updateTimerText(tv2,timeLeft2);
        updateTimerText(tv3,timeLeft3);
    }

    private void setupTimerButtons() {
        btnStart1.setOnClickListener(v -> startTimer1());
        btnPause1.setOnClickListener(v -> pauseTimer1());
        btnReset1.setOnClickListener(v -> resetTimer1());

        btnStart2.setOnClickListener(v -> startTimer2());
        btnPause2.setOnClickListener(v -> pauseTimer2());
        btnReset2.setOnClickListener(v -> resetTimer2());

        btnStart3.setOnClickListener(v -> startTimer3());
        btnPause3.setOnClickListener(v -> pauseTimer3());
        btnReset3.setOnClickListener(v -> resetTimer3());
    }

    // ---------------- Рецепты ----------------
    private void updateRecipeContent(int checkedId){
        stopAllMedia();

        if(checkedId == R.id.radioBreakfast){
            titleView.setText(R.string.recipe_breakfast);
            ingredientsView.setText(R.string.ingredients_breakfast);
            stepsView.setText(R.string.steps_breakfast);
            showVideo(R.raw.video_breakfast);
            btnVoice.setVisibility(View.VISIBLE);
        } else if(checkedId == R.id.radioLunch){
            titleView.setText(R.string.recipe_lunch);
            ingredientsView.setText(R.string.ingredients_lunch);
            stepsView.setText(R.string.steps_lunch);
            videoView.setVisibility(View.GONE);
            btnVoice.setVisibility(View.GONE);
        } else if(checkedId == R.id.radioDinner){
            titleView.setText(R.string.recipe_dinner);
            ingredientsView.setText(R.string.ingredients_dinner);
            stepsView.setText(R.string.steps_dinner);
            videoView.setVisibility(View.GONE);
            btnVoice.setVisibility(View.GONE);
        }
    }

    private void showVideo(int resId){
        videoView.setVisibility(View.VISIBLE);
        Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + resId);
        videoView.setVideoURI(uri);
        MediaController mc = new MediaController(this);
        videoView.setMediaController(mc);
        mc.setAnchorView(videoView);
    }

    private void playLocalizedVoice(){
        if(voicePlayer != null){ voicePlayer.stop(); voicePlayer.release(); }
        String lang = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        int voiceRes;
        if(lang.contains("en")) voiceRes = R.raw.breakfastvoice_eng;
        else if(lang.contains("fr")) voiceRes = R.raw.breakfastvoice_fr;
        else voiceRes = R.raw.breakfastvoice_ru;

        voicePlayer = MediaPlayer.create(this, voiceRes);
        voicePlayer.start();
    }

    private void changeLanguage(String langCode){
        LocaleListCompat appLocale = LocaleListCompat.forLanguageTags(langCode);
        AppCompatDelegate.setApplicationLocales(appLocale);
    }

    private void stopAllMedia(){
        stopMedia(sound1); stopMedia(sound2); stopMedia(sound3);
        stopMedia(end1); stopMedia(end2); stopMedia(end3);
        if(videoView!=null) videoView.stopPlayback();
        if(voicePlayer!=null){ voicePlayer.stop(); voicePlayer.release(); voicePlayer=null; }
    }

    private void stopMedia(MediaPlayer mp){
        if(mp!=null && mp.isPlaying()) mp.pause();
        if(mp!=null) mp.seekTo(0);
    }

    private void updateTimerText(TextView tv, long millis){
        int sec = (int)(millis/1000);
        int min = sec/60;
        int s = sec%60;
        tv.setText(String.format("%02d:%02d", min,s));
    }

    private CountDownTimer createCountDownTimer(long millis, TextView tv, MediaPlayer sound, MediaPlayer gong, int timerNumber){
        return new CountDownTimer(millis,1000){
            @Override
            public void onTick(long l){
                if(l<60_000) tv.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                else tv.setTextColor(getResources().getColor(android.R.color.black));
                updateTimerText(tv,l);
                if(!sound.isPlaying()) sound.start();
            }
            @Override
            public void onFinish(){
                stopMedia(sound);
                updateTimerText(tv,0);
                tv.setTextColor(getResources().getColor(android.R.color.black));
                gong.start();
                switch(timerNumber){
                    case 1: isRunning1=false; break;
                    case 2: isRunning2=false; break;
                    case 3: isRunning3=false; break;
                }
            }
        };
    }

    // ---------------- Таймер 1 ----------------
    private void startTimer1(){
        if(isRunning1) return;
        String input = etTime1.getText().toString();
        if(TextUtils.isEmpty(input)||Long.parseLong(input)<=0){ etTime1.setError("Введите секунды"); return; }
        timeLeft1 = Long.parseLong(input)*1000;
        timer1 = createCountDownTimer(timeLeft1,tv1,sound1,end1,1);
        timer1.start(); isRunning1=true;
    }
    private void pauseTimer1(){ if(timer1!=null) timer1.cancel(); stopMedia(sound1); isRunning1=false; }
    private void resetTimer1(){
        if(timer1!=null) timer1.cancel(); stopMedia(sound1);
        String input = etTime1.getText().toString();
        if(TextUtils.isEmpty(input)||Long.parseLong(input)<=0) timeLeft1=0;
        else timeLeft1=Long.parseLong(input)*1000;
        updateTimerText(tv1,timeLeft1); tv1.setTextColor(getResources().getColor(android.R.color.black));
        isRunning1=false;
    }

    // ---------------- Таймер 2 ----------------
    private void startTimer2(){ if(isRunning2) return; timer2=createCountDownTimer(timeLeft2,tv2,sound2,end2,2); timer2.start(); isRunning2=true; }
    private void pauseTimer2(){ if(timer2!=null) timer2.cancel(); stopMedia(sound2); isRunning2=false; }
    private void resetTimer2(){ if(timer2!=null) timer2.cancel(); stopMedia(sound2); updateTimerText(tv2,timeLeft2); tv2.setTextColor(getResources().getColor(android.R.color.black)); isRunning2=false; }

    // ---------------- Таймер 3 ----------------
    private void startTimer3(){ if(isRunning3) return; timer3=createCountDownTimer(timeLeft3,tv3,sound3,end3,3); timer3.start(); isRunning3=true; }
    private void pauseTimer3(){ if(timer3!=null) timer3.cancel(); stopMedia(sound3); isRunning3=false; }
    private void resetTimer3(){ if(timer3!=null) timer3.cancel(); stopMedia(sound3); updateTimerText(tv3,timeLeft3); tv3.setTextColor(getResources().getColor(android.R.color.black)); isRunning3=false; }

    @Override
    protected void onDestroy(){ super.onDestroy(); stopAllMedia(); }
}