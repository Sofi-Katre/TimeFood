package com.example.timefood;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private TextView titleView;
    private TextView ingredientsView; // Добавили поле для ингредиентов
    private TextView stepsView;       // Добавили поле для шагов
    private RadioGroup filterGroup;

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

        // 1. Инициализация всех полей из XML
        titleView = findViewById(R.id.recipeTitle);
        ingredientsView = findViewById(R.id.recipeIngredients);
        stepsView = findViewById(R.id.recipeSteps);
        filterGroup = findViewById(R.id.filterGroup);

        Button btnRu = findViewById(R.id.btnRu);
        Button btnEn = findViewById(R.id.btnEn);
        Button btnFr = findViewById(R.id.btnFr);

        // 2. Слушатель переключения категорий
        filterGroup.setOnCheckedChangeListener((group, checkedId) -> updateRecipeContent(checkedId));

        // Вызов при старте
        updateRecipeContent(filterGroup.getCheckedRadioButtonId());

        // 3. Кнопки смены языка
        btnRu.setOnClickListener(v -> changeLanguage("ru"));
        btnEn.setOnClickListener(v -> changeLanguage("en"));
        btnFr.setOnClickListener(v -> changeLanguage("fr"));
    }

    /**
     * Метод для обновления контента (название, ингредиенты, шаги)
     */
    private void updateRecipeContent(int checkedId) {
        if (checkedId == R.id.radioBreakfast) {
            titleView.setText(R.string.cat_breakfast);
            ingredientsView.setText(R.string.ingredients_breakfast);
            stepsView.setText(R.string.steps_breakfast);
        } else if (checkedId == R.id.radioLunch) {
            titleView.setText(R.string.cat_lunch);
            ingredientsView.setText(R.string.ingredients_lunch);
            stepsView.setText(R.string.steps_lunch);
        } else if (checkedId == R.id.radioDinner) {
            titleView.setText(R.string.cat_dinner);
            ingredientsView.setText(R.string.ingredients_dinner);
            stepsView.setText(R.string.steps_dinner);
        } else {
            titleView.setText(R.string.recipe_placeholder_title);
            ingredientsView.setText("");
            stepsView.setText(R.string.recipe_placeholder_text);
        }
    }

    private void changeLanguage(String langCode) {
        LocaleListCompat appLocale = LocaleListCompat.forLanguageTags(langCode);
        AppCompatDelegate.setApplicationLocales(appLocale);
    }
}
