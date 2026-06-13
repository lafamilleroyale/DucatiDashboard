package com.ducati.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import com.ducati.dashboard.obd.ObdManager
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var bikeData by mutableStateOf(
            BikeData(
                rpm = 0,
                engineTemp = 0,
                batteryVoltage = 0f,
                speed = 0
            )
        )

        var obdConnected by mutableStateOf(false)
        CoroutineScope(Dispatchers.IO).launch {

            val obdManager = ObdManager(this@MainActivity)

            obdConnected = obdManager.connect()

            android.util.Log.d(
                "OBD_TEST",
                "Connexion = $obdConnected"
            )

            if (obdConnected) {

                while (true) {

                    var lastTempRead = 0L
                    var lastBatteryRead = 0L
                    var lastSpeedRead = 0L

                    while (true) {

                        val now = System.currentTimeMillis()

                        val rpm = obdManager.readRpm()
                        if (!obdManager.isConnected()) {

                            bikeData = BikeData(
                                rpm = 0,
                                engineTemp = 0,
                                batteryVoltage = 0f,
                                speed = 0
                            )

                            break
                        }

                        var temp = bikeData.engineTemp
                        var battery = bikeData.batteryVoltage
                        var speed = bikeData.speed

                        if (now - lastTempRead > 2000) {
                            temp = obdManager.readEngineTemp()
                            lastTempRead = now
                        }

                        if (now - lastBatteryRead > 5000) {
                            battery = obdManager.readBatteryVoltage()
                            lastBatteryRead = now
                        }

                        if (now - lastSpeedRead > 300) {
                            speed = obdManager.readSpeed()
                            lastSpeedRead = now
                        }

                        bikeData = BikeData(
                            rpm = rpm,
                            engineTemp = temp,
                            batteryVoltage = battery,
                            speed = speed
                        )
                        if (
                            bikeData.rpm == 0 &&
                            bikeData.engineTemp == 0 &&
                            bikeData.speed == 0
                        ) {

                            Log.d(
                                "OBD_TEST",
                                "ECU OFF DETECTE"
                            )

                            obdManager.disconnect()

                            bikeData = BikeData(
                                rpm = 0,
                                engineTemp = 0,
                                batteryVoltage = 0f,
                                speed = 0
                            )

                            break
                        }
                        Log.d(
                            "OBD_TEST",
                            "RPM=${bikeData.rpm} TEMP=${bikeData.engineTemp} BAT=${bikeData.batteryVoltage} SPEED=${bikeData.speed}"
                        )

                        delay(100)
                    }
                }
            }
        }
        Log.d(
            "OBD_TEST",
            "AVANT UI -> RPM=${bikeData.rpm} TEMP=${bikeData.engineTemp} BAT=${bikeData.batteryVoltage}"
        )
        setContent {
            MaterialTheme {

                DucatiDashboardV4C(
                    bikeData = bikeData,
                    obdConnected = obdConnected,
                    obdName = "OBDLink LX"
                )

            }
        }
    }


@Composable
fun StatusIndicator(text: String) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = "●",
            color = Color.Green,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = text,
            color = Color.White,
            fontSize = 14.sp
        )
    }
}


@Composable
fun DucatiDashboardV4C(
    bikeData: BikeData,
    obdConnected: Boolean,
    obdName: String
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // TITRE

            Text(
                text = "PIKES PEAK",
                color = Color.Red,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Text(
                text = "DASHBOARD",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // ZONE PRINCIPALE

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {

                // COLONNE GAUCHE

                Column(
                    modifier = Modifier.width(110.dp)
                ) {

                    SmallCard("ALTITUDE", "560 m")

                    Spacer(Modifier.height(4.dp))

                    SmallCard("BOUSSOLE", "NE")

                    Spacer(Modifier.height(4.dp))

                    SmallCard(
                        "INCLINAISON",
                        "G 42°   D 38°\n\n18°"
                    )

                    Spacer(Modifier.height(4.dp))

                    SmallCard("TEMP AIR", "24°C")
                }

                Spacer(modifier = Modifier.width(4.dp))

                // CENTRE

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF111111)
                    ),
                    border = BorderStroke(
                        1.dp,
                        Color.Red
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .border(
                            2.dp,
                            Color.Red,
                            RoundedCornerShape(12.dp)
                        )
                ) {

                    Image(
                        painter = painterResource(
                            id = R.drawable.multistrada
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.FillHeight,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // COLONNE DROITE

                Column(
                    modifier = Modifier.width(110.dp)
                ) {

                    SmallCard(
                        title = "RPM",
                        value = bikeData.rpm.toString()
                    )

                    Spacer(Modifier.height(4.dp))

                    SmallCard(
                        title = "TEMP MOTEUR",
                        value = "${bikeData.engineTemp}°C"
                    )

                    Spacer(Modifier.height(4.dp))

                    SmallCard("COUPLE", "118 Nm")

                    Spacer(Modifier.height(4.dp))

                    SmallCard(
                        title = "BATTERIE",
                        value = "${bikeData.batteryVoltage} V"
                    )
                }
            }

            // BAS

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceEvenly
            ) {

                BottomButton("TPMS AV")

                BottomButton("WAZE")

                BottomButton("68°")

                BottomButton("SPOTIFY")

                BottomButton("PARAM")

                BottomButton("TPMS AR")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // VOYANTS

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.Center
            ) {

                StatusIndicator(
                    if (obdConnected)
                        "OBD : $obdName"
                    else
                        "OBD NON TROUVÉ"
                )

                Spacer(Modifier.width(20.dp))

                StatusIndicator("GPS LOCK")

                Spacer(Modifier.width(20.dp))

                StatusIndicator("INTERCOM CONNECTED")
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun SmallCard(
    title: String,
    value: String
) {

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF111111)
        ),
        border = BorderStroke(
            1.dp,
            Color.Red
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement =
                Arrangement.Center,
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = title,
                color = Color.Red,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun BottomButton(
    text: String
) {

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF111111)
        ),
        border = BorderStroke(
            1.dp,
            Color.Red
        ),
        modifier = Modifier
            .width(75.dp)
            .height(50.dp)
    ) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = text,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}}