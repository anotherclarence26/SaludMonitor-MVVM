package com.example.saludmonitor.data.remote

import com.example.saludmonitor.model.ReporteDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("posts")
    suspend fun obtenerReportes(): List<ReporteDto>

    @POST("posts")
    suspend fun publicarReporte(@Body reporte: ReporteDto): ReporteDto
}
