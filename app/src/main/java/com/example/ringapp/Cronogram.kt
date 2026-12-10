package com.example.ringapp

class Cronogram(
    val id: Long,
    val name: String,
    val days: Set<Int>,
    val startMinutes: Int,
    val endMinutes: Int,
    val active: Boolean
)