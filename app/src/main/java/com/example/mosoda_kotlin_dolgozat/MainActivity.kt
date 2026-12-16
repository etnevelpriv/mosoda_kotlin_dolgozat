package com.example.mosoda_kotlin_dolgozat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mosoda_kotlin_dolgozat.ui.theme.Mosoda_kotlin_dolgozatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mosoda_kotlin_dolgozatTheme {
                LaundryScreen()
            }
        }
    }
}

@Composable
fun LaundryScreen() {
    var nameInput by remember {
        mutableStateOf("")
    }
    var weightInput by remember {
        mutableStateOf(0)
    }
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(text = "Mosoda", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = nameInput,
            onValueChange = { newValue ->
                nameInput = newValue
            },
            label = { Text("Név") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = weightInput.toString(),
            onValueChange = { newValue ->
                weightInput = newValue.toIntOrNull() ?: 0
            },
            label = { Text("Súly") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }

}