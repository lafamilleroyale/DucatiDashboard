package com.ducati.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {

                    Text(
                        text = "DUCATI PIKES PEAK DASHBOARD"
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("🏍️ Vitesse : 65 km/h")
                    Text("🔄 RPM : 4500")
                    Text("🌡️ Température moteur : 82°C")
                    Text("⛰️ Altitude : 4302 m")
                    Text("⛽ Carburant : 78 %")
                }
            }
        }
    }
}

