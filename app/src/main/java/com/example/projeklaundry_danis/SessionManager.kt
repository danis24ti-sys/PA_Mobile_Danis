package com.example.projeklaundry_danis

import android.content.Context
import androidx.core.content.edit
import com.example.projeklaundry_danis.data.model.UserModel

object SessionManager {
    private const val PREFS = "LaundryPrefs"

    fun save(context: Context, user: UserModel) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            putBoolean("isLogin", true)
            putInt("user_id", user.id ?: -1)
            putString("user_name", user.nama)
            putString("user_email", user.email)
            putString("user_phone", user.no_hp)
        }
    }

    fun saveDemo(context: Context) {
        save(
            context,
            UserModel(
                nama = "Pengguna Demo",
                email = "demo@bersih.app",
                password = "",
                no_hp = ""
            )
        )
    }

    fun isLoggedIn(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("isLogin", false)

    fun name(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("user_name", "Pelanggan") ?: "Pelanggan"

    fun email(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("user_email", "").orEmpty()

    fun phone(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("user_phone", "").orEmpty()

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            clear()
        }
    }
}
