package com.example.carecircleparentapp.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class PreferenceHelper(context: Context) {
    val preferenceName = "CareCircleParent"
   private val KEY_ROLE = "selected_role"
    val sharedPreferences: SharedPreferences = context.getSharedPreferences(preferenceName, Context.MODE_PRIVATE)

    fun saveRole(role : String){
        sharedPreferences.edit { putString(KEY_ROLE, role) }
    }
    fun getRole(): String?{
        return sharedPreferences.getString(KEY_ROLE,null)
    }
    fun removeRole(){
        sharedPreferences.edit { remove(KEY_ROLE) }
    }
}