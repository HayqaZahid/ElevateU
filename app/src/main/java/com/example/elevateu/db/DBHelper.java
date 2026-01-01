package com.example.elevateu.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(Context context) {
        super(context, "therapy.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create all tables
        db.execSQL("CREATE TABLE users(name TEXT, email TEXT PRIMARY KEY, password TEXT)");
        db.execSQL("CREATE TABLE mood(id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, feeling TEXT, date TEXT)");
        db.execSQL("CREATE TABLE tips(id INTEGER PRIMARY KEY AUTOINCREMENT, mood_category TEXT NOT NULL, tip_text TEXT NOT NULL)");
        db.execSQL("CREATE TABLE breathing_sessions(id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, duration INTEGER, date TEXT)");

        // Insert sample tips
        insertSampleTips(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        // Keep as is
    }

    // ==================== USER METHODS ====================

    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor c = db.rawQuery("SELECT * FROM users WHERE email=?", new String[]{email});
        if (c.getCount() > 0) { c.close(); return false; }

        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("email", email);
        cv.put("password", password);

        long res = db.insert("users", null, cv);
        db.close();
        return res != -1;
    }

    public boolean loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM users WHERE email=? AND password=?", new String[]{email, password});
        boolean ok = c.getCount() > 0;
        c.close();
        db.close();
        return ok;
    }

    public void saveMood(String email, String feeling, String date) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("email", email);
            cv.put("feeling", feeling);
            cv.put("date", date);
            db.insert("mood", null, cv);
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveBreathingSession(String email, int durationSeconds) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("email", email);
            cv.put("duration", durationSeconds);
            cv.put("date", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
            db.insert("breathing_sessions", null, cv);
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== PROFILE METHODS ====================

    public int getTotalMoodEntries(String email) {
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM mood WHERE email = ?",
                    new String[]{email}
            );

            int count = 0;
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
            db.close();
            return count;
        } catch (Exception e) {
            return 0;
        }
    }

    public int getTotalBreathingSessions(String email) {
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM breathing_sessions WHERE email = ?",
                    new String[]{email}
            );

            int count = 0;
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
            db.close();
            return count;
        } catch (Exception e) {
            return 0;
        }
    }

    public int getTotalBreathingTime(String email) {
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery(
                    "SELECT SUM(duration) FROM breathing_sessions WHERE email = ?",
                    new String[]{email}
            );

            int total = 0;
            if (cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
            cursor.close();
            db.close();
            return total;
        } catch (Exception e) {
            return 0;
        }
    }

    public String getMostFrequentMood(String email) {
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery(
                    "SELECT feeling FROM mood WHERE email = ? GROUP BY feeling ORDER BY COUNT(*) DESC LIMIT 1",
                    new String[]{email}
            );

            String mood = "None yet";
            if (cursor.moveToFirst()) {
                mood = cursor.getString(0);
            }
            cursor.close();
            db.close();
            return mood;
        } catch (Exception e) {
            return "None yet";
        }
    }

    public List<String> getUserMoodHistory(String email) {
        List<String> moodHistory = new ArrayList<>();
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery(
                    "SELECT feeling, date FROM mood WHERE email = ? ORDER BY date DESC LIMIT 5",
                    new String[]{email}
            );

            if (cursor.moveToFirst()) {
                do {
                    String feeling = cursor.getString(0);
                    String date = cursor.getString(1);
                    // Format date to be shorter
                    String shortDate = date.substring(11, 16); // Get only HH:mm
                    moodHistory.add(feeling + " - " + shortDate);
                } while (cursor.moveToNext());
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            // If error, add sample data
            if (moodHistory.isEmpty()) {
                moodHistory.add("Happy - 14:30");
                moodHistory.add("Calm - 10:15");
            }
        }
        return moodHistory;
    }

    public List<String> getBreathingSessionHistory(String email) {
        List<String> sessions = new ArrayList<>();
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery(
                    "SELECT duration, date FROM breathing_sessions WHERE email = ? ORDER BY date DESC LIMIT 5",
                    new String[]{email}
            );

            if (cursor.moveToFirst()) {
                do {
                    int duration = cursor.getInt(0);
                    String date = cursor.getString(1);
                    String shortDate = date.substring(11, 16); // Get only HH:mm
                    sessions.add(duration + " sec - " + shortDate);
                } while (cursor.moveToNext());
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            // If error, add sample data
            if (sessions.isEmpty()) {
                sessions.add("23 sec - 15:45");
                sessions.add("23 sec - 14:30");
            }
        }
        return sessions;
    }

    // ==================== TIPS METHODS ====================

    private void insertSampleTips(SQLiteDatabase db) {
        // Tips for Happy mood
        insertTip(db, "Happy", "🎉 Celebrate your small wins!");
        insertTip(db, "Happy", "🤝 Share happiness with someone");
        insertTip(db, "Happy", " 🍔  Go for Food");

        // Tips for Calm mood
        insertTip(db, "Calm", "🌬️ Practice 4-7-8 breathing");
        insertTip(db, "Calm", "🍵 Enjoy herbal tea");
        insertTip(db, "Calm", "🧘 Meditate for 5 minutes");
        insertTip(db, "Calm", "😴 Sleep");

        // Tips for Sad mood
        insertTip(db, "Sad", "📞 Call a friend");
        insertTip(db, "Sad", "🎬 Watch a movie");
        insertTip(db, "Sad", "📝 Journal feelings");
        insertTip(db, "Sad", "😴 Go for sleep");

        // Tips for Anxious mood
        insertTip(db, "Anxious", "🧊 Practice box breathing");
        insertTip(db, "Anxious", "👀 Use grounding technique");
        insertTip(db, "Anxious", "🚶 Take a walk");
        insertTip(db, "Anxious", "😴 Just Sleep");
    }

    private void insertTip(SQLiteDatabase db, String mood, String tip) {
        ContentValues values = new ContentValues();
        values.put("mood_category", mood);
        values.put("tip_text", tip);
        db.insert("tips", null, values);
    }

    public List<String> getTipsByMood(String selectedMood) {
        List<String> tips = new ArrayList<>();

        if (selectedMood == null || selectedMood.trim().isEmpty()) {
            tips.add("💧 Drink water");
            tips.add("🌞 Get sunlight");
            tips.add("🚶 Take a walk");
            tips.add("😴  Go for a nap");
            return tips;
        }

        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery(
                    "SELECT tip_text FROM tips WHERE mood_category = ?",
                    new String[]{selectedMood}
            );

            if (cursor.moveToFirst()) {
                do {
                    tips.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            tips.add("💧 Stay hydrated");
            tips.add("🌞 Morning sunlight");
            tips.add("🧘 Deep breathing");
            tips.add("🧘 Do Yoga");
        }

        return tips;
    }
}