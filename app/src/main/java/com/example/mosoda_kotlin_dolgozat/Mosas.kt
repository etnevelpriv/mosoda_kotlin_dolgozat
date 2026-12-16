package com.example.mosoda_kotlin_dolgozat

import java.time.LocalDateTime

data class Mosas(
    var id: Int,
    var costumer: String,
    var weight: Int,
    var startTime: LocalDateTime,
    var finishTime: LocalDateTime?,
    var fee: Int?
)
