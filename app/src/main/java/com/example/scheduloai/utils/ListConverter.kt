package com.example.scheduloai.utils

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ListConverter {

    @TypeConverter
    fun fromStringList(list: Set<String>?): String {
        return Gson().toJson(list)
    }

    @TypeConverter
    fun toStringList(data: String): Set<String> {
        val listType = object : TypeToken<Set<String>>() {}.type
        return Gson().fromJson(data, listType)
    }
}
