package com.example.taskflow.utils;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.taskflow.dao.TareaDao;
import com.example.taskflow.dao.UsuarioDao;
import com.example.taskflow.models.Tarea;
import com.example.taskflow.models.Usuario;

@Database(entities = {Tarea.class, Usuario.class}, version = 1, exportSchema = false)
public abstract class TareaDB extends RoomDatabase {

    private static volatile TareaDB INSTANCE;

    public abstract TareaDao tareaDao();
    public abstract UsuarioDao usuarioDao();

    public static TareaDB getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (TareaDB.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    TareaDB.class,
                                    "tarea_database"
                            )
                            .allowMainThreadQueries() // 👈 solo para pruebas
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
