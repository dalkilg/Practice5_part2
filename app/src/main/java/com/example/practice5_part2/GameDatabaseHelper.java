package com.example.practice5_part2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class GameDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "games.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "games";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_GENRE = "genre";
    private static final String COLUMN_YEAR = "year";
    private static final String COLUMN_STUDIO = "studio";
    private static final String COLUMN_RATING = "rating";

    public GameDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_GENRE + " TEXT, " +
                COLUMN_YEAR + " INTEGER, " +
                COLUMN_STUDIO + " TEXT, " +
                COLUMN_RATING + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public boolean addGame(Game game) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, game.getTitle());
        cv.put(COLUMN_GENRE, game.getGenre());
        cv.put(COLUMN_YEAR, game.getYear());
        cv.put(COLUMN_STUDIO, game.getStudio());
        cv.put(COLUMN_RATING, game.getRating());
        long result = db.insert(TABLE_NAME, null, cv);
        db.close();
        return result != -1;
    }

    public boolean deleteGameByTitle(String title) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, COLUMN_TITLE + " = ?",
                new String[]{title});
        db.close();
        return result > 0;
    }

    public Game findGameByTitle(String title) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_NAME,
                new String[]{COLUMN_ID, COLUMN_TITLE, COLUMN_GENRE, COLUMN_YEAR, COLUMN_STUDIO, COLUMN_RATING},
                COLUMN_TITLE + " = ?",
                new String[]{title},
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            Game game = new Game(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(4),
                    cursor.getInt(3),
                    cursor.getString(2),
                    cursor.getFloat(5)
            );
            cursor.close();
            db.close();
            return game;
        }

        cursor.close();
        db.close();
        return null;
    }

    public boolean updateGameByTitle(String oldTitle, Game newGameData) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, newGameData.getTitle());
        cv.put(COLUMN_GENRE, newGameData.getGenre());
        cv.put(COLUMN_YEAR, newGameData.getYear());
        cv.put(COLUMN_STUDIO, newGameData.getStudio());
        cv.put(COLUMN_RATING, newGameData.getRating());

        int result = db.update(TABLE_NAME, cv, COLUMN_TITLE + " = ?", new String[]{oldTitle});
        db.close();
        return result > 0;
    }

    public List<Game> getAllGames() {
        List<Game> games = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME, null);

        if (cursor.moveToFirst()) {
            do {
                Game game = new Game(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(4),
                        cursor.getInt(3),
                        cursor.getString(2),
                        cursor.getFloat(5)
                );
                games.add(game);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return games;
    }
}
