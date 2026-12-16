package com.example.mosoda_kotlin_dolgozat

import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mosoda_kotlin_dolgozat.ui.theme.Mosoda_kotlin_dolgozatTheme
import java.time.LocalDateTime
import kotlin.jvm.java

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
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("beallitasok", Context.MODE_PRIVATE)
    }
    val db = remember {
        MosodaDbHelper(context.applicationContext)
    }
    var nameInput by remember {
        mutableStateOf("")
    }
    var weightInput by remember {
        mutableStateOf(0)
    }
    var nameError by remember {
        mutableStateOf<String?>(null)
    }
    var weightError by remember {
        mutableStateOf<String?>(null)
    }
    var actualLaundries by remember {
        mutableStateOf(db.getActiveMosasok())
    }
    var historyLaundries by remember {
        mutableStateOf((db.getElozmenyekMosasok()))
    }
    var view by remember {
        mutableStateOf(0)
    }
    var feeRate by remember {
        mutableStateOf(preferences.getInt("feeRate", 800))
    }
    var feeInput by remember {
        mutableStateOf(feeRate.toString())
    }
    var feeError by remember {
        mutableStateOf<String?>(null)
    }
    fun refresh() {
        actualLaundries = db.getActiveMosasok()
        historyLaundries = db.getElozmenyekMosasok()
    }
    fun getCurrent (): LocalDateTime {
        val calendar = Calendar.getInstance()
        return LocalDateTime.of(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            calendar.get(Calendar.SECOND)
        )
    }
    fun saveMosas() {
        if(nameInput.isBlank()) {
            nameError = "A név nem lehet üres"
        } else {
            nameError = null
        }
        if(weightInput <= 0) {
            weightError = "A tömegnek pozitív egész számnak kell lennie"
        } else {
            weightError = null
        }
        if (nameError == null && weightError == null) {
            val mosas = Mosas(
                id = 0,
                costumer = nameInput,
                weight = weightInput,
                startTime = getCurrent(),
                finishTime = null,
                fee = 0
            )
            db.addMosas(mosas)
            nameInput = ""
            weightInput = 0
            nameError = null
            weightError = null
            refresh()
        }
    }
    fun endMosas(mosas: Mosas) {

        db.finishMosas(id = mosas.id, finishTime = getCurrent(), fee = mosas.weight * feeRate)
        val intent = Intent(context, Receipt::class.java)
        intent.putExtra("costumer", mosas.costumer)
        intent.putExtra("weight", mosas.weight)
        intent.putExtra("fee", mosas.weight * feeRate)
        intent.putExtra("startTime", mosas.startTime.toString())
        intent.putExtra("finishTime", getCurrent().toString())
        context.startActivity(intent)
        refresh()
    }
    fun saveFee() {
        val tempFee = feeInput.trim().toIntOrNull()
        if (tempFee == null || tempFee <= 0) {
            feeError = "A díjnak pozitív egész számnak kell lennie"
        } else {

            feeError = null
            feeRate = tempFee
            preferences.edit().putInt("feeRate", tempFee).apply()
        }
    }
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(text = "Mosoda", style = MaterialTheme.typography.headlineMedium)
        TabRow(selectedTabIndex = view) {
            Tab(
                selected = view == 0,
                onClick = { view = 0 },
                text = { Text("Jelenlegiek") }
            )
            Tab(
                selected = view == 1,
                onClick = { view = 1 },
                text = { Text("Előzmények") }
            )
            Tab(
                selected = view == 2,
                onClick = { view = 2 },
                text = { Text("Beallitasok") }
            )
        }
        when(view) {
            0->{
                Text(text = "Folyamatban levo mosasok szama: ${actualLaundries.size}")
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { newValue ->
                        nameInput = newValue
                    },
                    label = { Text("Név") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (nameError != null) {
                    Text(text=nameError?:"")
                }
                OutlinedTextField(
                    value = weightInput.toString(),
                    onValueChange = { newValue ->
                        weightInput = newValue.toIntOrNull() ?: 0
                    },
                    label = { Text("Súly") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (weightError != null) {
                    Text(text=weightError?:"")
                }
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {saveMosas()}
                ) {
                    Text("Mentés")
                }
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(actualLaundries) { mosas ->
                        LaundryCard(
                            mosas = mosas,
                            onFinish = { endMosas(mosas) }
                        )
                    }
                }
            }
            1->{
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(historyLaundries) { mosas ->
                        HistoryCard(
                            mosas = mosas
                        )
                    }
                }
            }
            2->{
                OutlinedTextField(
                    value = feeInput,
                    onValueChange = { newValue ->
                        feeInput = newValue
                    },
                    label = { Text("Új díj") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (feeError != null) {
                    Text(text=feeError?:"")
                }
                Button(onClick = {saveFee()}) { Text("Mentés") }
            }

        }


    }
}

@Composable
fun LaundryCard (mosas:Mosas, onFinish: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Nev: ${mosas.costumer}")
            Text(text = "Tomeg: ${mosas.weight}")
            Text(text= "Leadas idopontja: ${mosas.startTime}")
            Button(onClick = onFinish) { Text("Befejezes") }
        }
    }
}
@Composable
fun HistoryCard (mosas:Mosas) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Nev: ${mosas.costumer}")
            Text(text = "Tomeg: ${mosas.weight}")
            Text(text= "Leadas idopontja: ${mosas.startTime}")
            Text(text= "Befejezes idopontja: ${mosas.finishTime}")
            Text(text= "Dij: ${mosas.fee}")
        }
    }
}