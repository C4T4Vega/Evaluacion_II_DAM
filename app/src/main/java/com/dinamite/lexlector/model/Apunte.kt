package com.dinamite.lexlector.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

// Molde para las notas y apuntes de estudio
@Entity(tableName = "apuntes")
data class Apunte(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val contenido: String,
    val leyNombre: String = "General",
    val conceptoPrincipal: String = "",
    @SerializedName(value = "subConcepto1", alternate = ["subconcepto1"])
    val subconcepto1: String = "",
    @SerializedName(value = "subConcepto2", alternate = ["subconcepto2"])
    val subconcepto2: String = "",
    val usuarioCorreo: String = ""
)
