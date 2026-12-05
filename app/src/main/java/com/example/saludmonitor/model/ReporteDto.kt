package com.example.saludmonitor.model

data class ReporteDto(
    val userId: Int = 1,
    val id: Int? = null,
    val title: String,
    val body: String
)
