package com.example.taskflow.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.taskflow.models.Tarea;

import java.util.List;

@Dao
public interface TareaDao {

    @Insert
    void insertarTarea(Tarea tarea);
    // 👈 ahora inserta solo una tarea


    @Query("SELECT * FROM tareas WHERE completada = 0")
    List<Tarea> obtenerPendientes();

    @Query("SELECT * FROM tareas WHERE completada = 1")
    List<Tarea> obtenerCompletadas();

    @Update
    void actualizarTarea(Tarea tarea);

    @Delete
    void eliminarTarea(Tarea tarea); // 👈 ahora elimina solo una

    @Query("SELECT * FROM tareas WHERE id = :id LIMIT 1")
    Tarea obtenerPorId(int id);
}
