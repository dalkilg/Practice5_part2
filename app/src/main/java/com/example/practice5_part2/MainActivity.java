package com.example.practice5_part2;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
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

        EditText etName = findViewById(R.id.etName);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnDelete = findViewById(R.id.btnDelete);
        TextView tvOutput = findViewById(R.id.tvOutput);

        SharedPreferences sp = getSharedPreferences("settings", MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        String savedName = sp.getString("firstname", "");
        tvOutput.setText(savedName);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            editor.putString("firstname", name);
            editor.apply();
            tvOutput.setText(name);
            Toast.makeText(this, "Имя сохранено", Toast.LENGTH_SHORT).show();
        });

        btnDelete.setOnClickListener(v -> {
            editor.remove("firstname");
            editor.apply();
            tvOutput.setText("");
            Toast.makeText(this, "Имя удалено", Toast.LENGTH_SHORT).show();
        });

        EditText etTitle = findViewById(R.id.etTitle);
        EditText etStudio = findViewById(R.id.etStudio);
        EditText etYear = findViewById(R.id.etYear);
        EditText etGenre = findViewById(R.id.etGenre);
        EditText etRating = findViewById(R.id.etRating);
        TextView tvGameOutput = findViewById(R.id.tvGameOutput);

        Button btnAddGame = findViewById(R.id.btnAddGame);
        Button btnFindGame = findViewById(R.id.btnFindGame);
        Button btnUpdateGame = findViewById(R.id.btnUpdateGame);
        Button btnDeleteGame = findViewById(R.id.btnDeleteGame);

        GameDatabaseHelper dbHelper = new GameDatabaseHelper(this);

        btnAddGame.setOnClickListener(v -> {
            Game game = buildGameFromInputs(etTitle, etStudio, etYear, etGenre, etRating);
            if (game == null) {
                Toast.makeText(this, "Проверьте введенные данные", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.addGame(game)) {
                tvGameOutput.setText("Игра добавлена: " + game.getTitle());
            } else {
                tvGameOutput.setText("Не удалось добавить игру");
            }
        });

        btnFindGame.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(this, "Введите название для поиска", Toast.LENGTH_SHORT).show();
                return;
            }

            Game foundGame = dbHelper.findGameByTitle(title);
            if (foundGame != null) {
                fillGameInputs(foundGame, etTitle, etStudio, etYear, etGenre, etRating);
                tvGameOutput.setText(formatGame(foundGame));
            } else {
                tvGameOutput.setText("Игра не найдена");
            }
        });

        btnUpdateGame.setOnClickListener(v -> {
            String oldTitle = etTitle.getText().toString().trim();
            if (oldTitle.isEmpty()) {
                Toast.makeText(this, "Введите название игры для изменения", Toast.LENGTH_SHORT).show();
                return;
            }

            Game updatedGame = buildGameFromInputs(etTitle, etStudio, etYear, etGenre, etRating);
            if (updatedGame == null) {
                Toast.makeText(this, "Проверьте введенные данные", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.updateGameByTitle(oldTitle, updatedGame)) {
                tvGameOutput.setText("Игра обновлена: " + updatedGame.getTitle());
            } else {
                tvGameOutput.setText("Не удалось обновить игру");
            }
        });

        btnDeleteGame.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(this, "Введите название для удаления", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.deleteGameByTitle(title)) {
                tvGameOutput.setText("Игра удалена: " + title);
            } else {
                tvGameOutput.setText("Игра не удалена (не найдена)");
            }
        });
    }

    private Game buildGameFromInputs(
            EditText etTitle,
            EditText etStudio,
            EditText etYear,
            EditText etGenre,
            EditText etRating
    ) {
        String title = etTitle.getText().toString().trim();
        String studio = etStudio.getText().toString().trim();
        String yearText = etYear.getText().toString().trim();
        String genre = etGenre.getText().toString().trim();
        String ratingText = etRating.getText().toString().trim();

        if (title.isEmpty() || studio.isEmpty() || yearText.isEmpty() || genre.isEmpty() || ratingText.isEmpty()) {
            return null;
        }

        try {
            int year = Integer.parseInt(yearText);
            float rating = Float.parseFloat(ratingText);
            return new Game(0, title, studio, year, genre, rating);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void fillGameInputs(
            Game game,
            EditText etTitle,
            EditText etStudio,
            EditText etYear,
            EditText etGenre,
            EditText etRating
    ) {
        etTitle.setText(game.getTitle());
        etStudio.setText(game.getStudio());
        etYear.setText(String.valueOf(game.getYear()));
        etGenre.setText(game.getGenre());
        etRating.setText(String.valueOf(game.getRating()));
    }

    private String formatGame(Game game) {
        return "Найдена игра:\n"
                + "Название: " + game.getTitle() + "\n"
                + "Студия: " + game.getStudio() + "\n"
                + "Год: " + game.getYear() + "\n"
                + "Жанр: " + game.getGenre() + "\n"
                + "Рейтинг: " + game.getRating();
    }
}