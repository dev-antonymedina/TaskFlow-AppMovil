package com.example.taskflow.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

public class Utils {

    // Metodo para mostrar un Toast en cualquier Activity
    public static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    // Metodo para guardar un valor en SharedPreferences
    public static void savePreference(Context context, String key, String value) {
        SharedPreferences prefs = context.getSharedPreferences("TaskFlowPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(key, value);
        editor.apply();
    }

    // Metodo para obtener un valor de SharedPreferences
    public static String getPreference(Context context, String key) {
        SharedPreferences prefs = context.getSharedPreferences("TaskFlowPrefs", Context.MODE_PRIVATE);
        return prefs.getString(key, null);
    }

    // Metodo para validar email
    public static boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    // Saber si hay un usuario logueado
    public static boolean isUserLoggedIn(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("TaskFlowPrefs", Context.MODE_PRIVATE);
        return prefs.getString("usuario_email", null) != null;
    }

    // Guardar sesión del usuario
    public static void login(Context context, String email) {
        SharedPreferences prefs = context.getSharedPreferences("TaskFlowPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("usuario_email", email);
        editor.apply();
    }

    // Cerrar sesión
    public static void logout(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("TaskFlowPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("usuario_email");
        editor.apply();
    }

    // Obtener usuario actual
    public static String getLoggedUser(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("TaskFlowPrefs", Context.MODE_PRIVATE);
        return prefs.getString("usuario_email", null);
    }

}
