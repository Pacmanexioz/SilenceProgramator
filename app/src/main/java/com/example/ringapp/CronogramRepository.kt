package com.example.ringapp

import android.content.Context
import android.provider.Contacts.SettingsColumns.KEY
import org.json.JSONArray
import org.json.JSONObject

// This file is for the storage of the application

class CronogramRepository(context: Context){
    private val preferences = context.applicationContext.getSharedPreferences("cronograms", Context.MODE_PRIVATE)

    fun getAll(): List<Cronogram> {
        val array = JSONArray(preferences.getString(KEY, "[]") ?: "[]")
        return(0 until array.length()).map { fromJson(array.getJSONObject(it)) }
    }
    fun save(cronogram: Cronogram){
        val list = getAll().toMutableList()
        val index = list.indexOfFirst {
            it.id == cronogram.id
        }
        if (index >= 0) list[index] = cronogram else list.add(cronogram)
        write(list)
    }
    fun delete(id: Long){
        write(getAll().filter { it.id != id })
    }
       // = = = = = = = = = = = = = = = = =  //
      //  Declaration of private functions  //
     // = = = = = = = = = = = = = = = = =  //
    private fun write(list: List<Cronogram>){
        val array = JSONArray()
        list.forEach {
            array.put(toJson(it))
        }
        preferences.edit().putString(KEY, array.toString()).apply()
    }
    private fun toJson(cronogram: Cronogram) = JSONObject().apply{
        put("id", cronogram.id)
        put("name", cronogram.name)
        put("days", JSONArray(cronogram.days.sorted()))
        put("start", cronogram.startMinutes)
        put("end", cronogram.endMinutes)
        put("active", cronogram.active)
    }
    private fun fromJson(obJect: JSONObject): Cronogram{
        val d = obJect.getJSONArray("days")
        return Cronogram(
            id = obJect.getLong("id"),
            name = obJect.getString("name"),
            days = (0 until d.length()).map { d.getInt(it) }.toSet(),
            startMinutes = obJect.getInt("start"),
            endMinutes = obJect.getInt("end"),
            active = obJect.getBoolean("active")
        )
    }

    companion object{
        private const val KEY = "list"
    }

}