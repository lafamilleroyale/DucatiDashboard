package com.ducati.dashboard.obd

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import android.util.Log
@SuppressLint("MissingPermission")
class ObdManager(private val context: Context) {

    private var connected = false

    private var obdDevice: BluetoothDevice? = null
    private var socket: BluetoothSocket? = null

    private var input: InputStream? = null
    private var output: OutputStream? = null

    private val obdUuid: UUID =
        UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun connect(): Boolean {

            try {

                val bluetoothAdapter =
                    BluetoothAdapter.getDefaultAdapter()

                if (bluetoothAdapter == null) {
                    connected = false
                    return false
                }

                val pairedDevices =
                    bluetoothAdapter.bondedDevices

                obdDevice =
                    pairedDevices.firstOrNull {
                        it.name == "OBDLink LX"
                    }
                android.util.Log.d(
                    "OBD_TEST",
                    "UUID disponibles : ${obdDevice?.uuids?.joinToString()}"
                )

                if (obdDevice == null) {
                    connected = false
                    return false
                }

                bluetoothAdapter.cancelDiscovery()

                socket =
                    obdDevice!!.createRfcommSocketToServiceRecord(
                        obdUuid
                    )
                android.util.Log.d(
                    "OBD_TEST",
                    "Tentative connexion à ${obdDevice!!.name}"
                )
                socket!!.connect()

                input = socket!!.inputStream
                output = socket!!.outputStream

                connected = true
                val test = sendCommand("ATI")

                android.util.Log.d(
                    "OBD_TEST",
                    "ATI = $test"
                )

                return true

            } catch (e: Exception) {

                android.util.Log.e(
                    "OBD_TEST",
                    "Erreur connexion",
                    e
                )

                e.printStackTrace()

                connected = false

                return false
            }
        }

    fun disconnect() {

        try {

            input?.close()
            output?.close()
            socket?.close()

        } catch (_: Exception) {
        }

        connected = false
    }

    fun isConnected(): Boolean {
        return connected
    }

    @SuppressLint("MissingPermission")
    fun getDeviceName(): String {
        return obdDevice?.name ?: "Aucun appareil"
    }
    fun sendCommand(command: String): String {

        return try {

            output?.write((command + "\r").toByteArray())
            output?.flush()

            Thread.sleep(150)

            val buffer = ByteArray(1024)

            val count = input?.read(buffer) ?: 0

            String(buffer, 0, count)

        } catch (e: Exception) {

            e.printStackTrace()

            "ERREUR"
        }
    }

    private fun extractHexValue(
        response: String,
        prefix: String
    ): Int {

        return try {

            val cleaned =
                response.replace(">", "")
                    .replace("\r", " ")
                    .replace("\n", " ")

            val index =
                cleaned.indexOf(prefix)

            if (index == -1) {
                return 0
            }

            val data =
                cleaned.substring(index)
                    .split(" ")

            data[2].trim().toInt(16)

        } catch (e: Exception) {

            0
        }
    }
    fun readEngineTemp(): Int {

        val response =
            sendCommand("0105")

        Log.d("OBD_TEST", "TEMP RAW = $response")

        val value =
            extractHexValue(
                response,
                "41 05"
            )

        return value - 40
    }
    fun readSpeed(): Int {

        val response =
            sendCommand("010D")

        Log.d("OBD_TEST", "SPEED RAW = $response")

        return extractHexValue(
            response,
            "41 0D"
        )
    }
    fun readBatteryVoltage(): Float {

        return try {

            val response =
                sendCommand("ATRV")


            response
                .replace("ATRV", "")
                .replace(">", "")
                .replace("V", "")
                .trim()
                .toFloat()

        } catch (e: Exception) {

            0f
        }
    }
    fun readRpm(): Int {

        return try {

            val response =
                sendCommand("010C")


            Log.d("OBD_TEST", "RPM RAW = $response")

            val cleaned =
                response.replace(">", "")
                    .replace("\r", " ")
                    .replace("\n", " ")

            val index =
                cleaned.indexOf("41 0C")

            if (index == -1) {
                return 0
            }

            val parts =
                cleaned.substring(index)
                    .split(" ")

            val a =
                parts[2].toInt(16)

            val b =
                parts[3].toInt(16)

            ((a * 256) + b) / 4

        } catch (e: Exception) {

            0
        }
    }
}
