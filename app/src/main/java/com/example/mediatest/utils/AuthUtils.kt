package com.example.mediatest.utils
import android.content.Context

object AuthUtils {
    fun isLoggedIn(context: Context): Boolean {
        val sharedPreferences = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean("isLoggedIn", false)
    }
}
