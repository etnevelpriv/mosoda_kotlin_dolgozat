package com.example.mosoda_kotlin_dolgozat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mosoda_kotlin_dolgozat.ui.theme.Mosoda_kotlin_dolgozatTheme

class Receipt : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val costumer = intent.getStringExtra("costumer")
        val weight = intent.getIntExtra("weight", 0)
        val fee = intent.getIntExtra("fee", 0)
        val startTime = intent.getStringExtra("startTime")
        val finishTime = intent.getStringExtra("finishTime")
        setContent {
            Mosoda_kotlin_dolgozatTheme{
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(text = "BIzonylat", modifier = Modifier.padding(bottom = 16.dp), style = MaterialTheme.typography.headlineMedium)
                    Text(text = "Nev: $costumer")
                    Text(text = "Tomeg: $weight")
                    Text(text = "Ar: $fee")
                    Text(text = "Kezdoido: $startTime")
                    Text(text = "Befejezoido: $finishTime")
                    Button(onClick = { finish() }, modifier = Modifier.padding(top = 16.dp)) {
                        Text(text = "Vissza a modositashoz")
                    }
                }
            }
        }
    }
}