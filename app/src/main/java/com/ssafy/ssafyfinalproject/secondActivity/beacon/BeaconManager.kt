package com.ssafy.ssafyfinalproject.secondActivity.beacon

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.util.PermissionChecker
import org.altbeacon.beacon.*

private const val TAG = "BeaconManager_싸피"

@SuppressLint("MissingPermission")
class BeaconManager(
    private val context: AppCompatActivity,
    private val onBeaconFound: (String) -> Unit
) {

    private val beaconManager: org.altbeacon.beacon.BeaconManager = org.altbeacon.beacon.BeaconManager.getInstanceForApplication(context)
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
    }

    private val checker = PermissionChecker(context)
    private val runtimePermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
    } else {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
    }

    private val beaconRegions = mapOf(
        "C3:00:00:1C:5E:78" to BeaconInfo(Region("renaissance", null, null, null), "여기는 르네상스관 입니다!"),
        // 다른 비콘 주소와 메시지를 여기에 추가할 수 있습니다.
        // "AA:BB:CC:DD:EE:FF" to BeaconInfo(Region("impressionism", null, null, null), "여기는 인상주의관 입니다!")
    )

    private val notifiedBeaconTimestamps = mutableMapOf<String, Long>()
    private val NOTIFICATION_COOL_DOWN = 60 * 60 * 1000 // 1시간 (밀리초)

    private val requestBLEActivity: ActivityResultLauncher<Intent> = context.registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (isBluetoothEnabled()) {
            startScan()
        }
    }

    init {
        // AltBeacon 라이브러리 설정
        beaconManager.beaconParsers.add(BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24"))
        createNotificationChannel()
    }

    fun startScanning() {
        if (!checker.checkPermission(context, runtimePermissions)) {
            checker.setOnGrantedListener {
                startScan()
            }
            checker.requestPermissionLauncher.launch(runtimePermissions)
        } else {
            startScan()
        }
    }

    fun stopScanning() {
        Log.d(TAG, "stopScanning: Stop beacon scanning")
        try {
            beaconRegions.values.forEach { beaconInfo ->
                beaconManager.stopMonitoring(beaconInfo.region)
                beaconManager.stopRangingBeacons(beaconInfo.region)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error while stopping beacon scanning", e)
        }
    }

    private fun startScan() {
        if (bluetoothAdapter == null || !isBluetoothEnabled()) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            requestBLEActivity.launch(enableBtIntent)
            return
        }
        Log.d(TAG, "startScan: Starting beacon scanning")

        // 모든 정의된 리전에 대해 모니터링 및 스캐닝 시작
        beaconRegions.values.forEach { beaconInfo ->
            beaconManager.startMonitoring(beaconInfo.region)
            beaconManager.startRangingBeacons(beaconInfo.region)
        }
        beaconManager.addMonitorNotifier(monitorNotifier)
        beaconManager.addRangeNotifier(rangeNotifier)
    }

    private fun isBluetoothEnabled(): Boolean = bluetoothAdapter?.isEnabled == true

    private val monitorNotifier = object : MonitorNotifier {
        override fun didEnterRegion(region: Region) {
            Log.i(TAG, "A beacon is now visible for region: ${region.uniqueId}")
        }

        override fun didExitRegion(region: Region) {
            Log.i(TAG, "No longer seeing a beacon for region: ${region.uniqueId}")
        }

        override fun didDetermineStateForRegion(state: Int, region: Region) {
            Log.i(TAG, "Switched from seeing/not seeing beacons: $state for region: ${region.uniqueId}")
        }
    }

    private val rangeNotifier = RangeNotifier { beacons, region ->
        if (beacons.isNotEmpty()) {
            val beacon = beacons.first()
            Log.d(TAG, "Beacon found: ${beacon.bluetoothAddress} with distance ${beacon.distance}")

            val beaconAddress = beacon.bluetoothAddress
            val beaconInfo = beaconRegions[beaconAddress]

            if (beaconInfo != null && beacon.distance < 5.0) { // 5미터 이내
                Log.d(TAG, "Beacon is in range. Checking cooldown...")
                val lastNotifiedTime = notifiedBeaconTimestamps[beaconAddress]
                val currentTime = System.currentTimeMillis()

                if (lastNotifiedTime == null) {
                    Log.d(TAG, "First time seeing this beacon. Triggering notification.")
                    onBeaconFound(beaconInfo.message)
                    notifiedBeaconTimestamps[beaconAddress] = currentTime
                } else if ((currentTime - lastNotifiedTime) > NOTIFICATION_COOL_DOWN) {
                    Log.d(TAG, "Cooldown has passed. Triggering notification.")
                    onBeaconFound(beaconInfo.message)
                    notifiedBeaconTimestamps[beaconAddress] = currentTime
                } else {
                    val remainingTime = (NOTIFICATION_COOL_DOWN - (currentTime - lastNotifiedTime)) / 1000
                    Log.d(TAG, "Notification for beacon $beaconAddress is on cooldown. Remaining: ${remainingTime}s")
                }
            } else {
                Log.d(TAG, "Beacon is not in the defined regions or is out of range.")
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Beacon Notifications"
            val descriptionText = "Notifications for beacon detection"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("BEACON_CHANNEL_V2", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}

data class BeaconInfo(val region: Region, val message: String)
