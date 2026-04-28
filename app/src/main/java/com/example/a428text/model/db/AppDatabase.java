package com.example.a428text.model.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.a428text.model.dao.AlbumDao;
import com.example.a428text.model.dao.AnniversaryDao;
import com.example.a428text.model.dao.DiaryDao;
import com.example.a428text.model.dao.HealthDao;
import com.example.a428text.model.dao.UserDao;
import com.example.a428text.model.entity.AlbumPhoto;
import com.example.a428text.model.entity.Anniversary;
import com.example.a428text.model.entity.DiaryEntry;
import com.example.a428text.model.entity.HealthRecord;
import com.example.a428text.model.entity.User;

@Database(
        entities = {User.class, Anniversary.class, DiaryEntry.class, AlbumPhoto.class, HealthRecord.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract UserDao userDao();

    public abstract AnniversaryDao anniversaryDao();

    public abstract DiaryDao diaryDao();

    public abstract AlbumDao albumDao();

    public abstract HealthDao healthDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "lovestation.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
