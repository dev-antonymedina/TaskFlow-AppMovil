package com.example.taskflow.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.taskflow.models.Usuario;

@Dao
public interface UsuarioDao {

    @Insert
    void registrarUsuario(Usuario usuario);

    @Query("SELECT * FROM usuarios WHERE email = :email AND password = :password LIMIT 1")
    Usuario login(String email, String password);

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    Usuario getUsuarioPorEmail(String email);
}
