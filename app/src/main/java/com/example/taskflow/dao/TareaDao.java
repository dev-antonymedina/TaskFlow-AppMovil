package com.example.taskflow.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.taskflow.models.Tarea;

import java.util.List;

@Dao
public interface TareaDao {

    @Insert
    void insertarTarea(Tarea tarea);

    @Query("SELECT * FROM tareas")
    List<Tarea> obtenerTodas();

    @Query("DELETE FROM tareas")
    void eliminarTodas();

    @Query("SELECT * FROM tareas WHERE completada = 0")
    List<Tarea> obtenerPendientes();

    @Query("SELECT * FROM tareas WHERE completada = 1")
    List<Tarea> obtenerCompletadas();

    @Update
    void actualizarTarea(Tarea tarea);
}
