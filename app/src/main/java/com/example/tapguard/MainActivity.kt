package com.example.tapguard

import android.os.Bundle
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var acceptedCount = 0
    private var ignoredCount = 0

    // Track last accepted tap time for the demo button.
    private var lastAcceptedTapTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val seekBar = findViewById<SeekBar>(R.id.seekBarDuration)
        val tvDurationValue = findViewById<TextView>(R.id.tvDurationValue)
        val tvAccepted = findViewById<TextView>(R.id.tvAccepted)
        val tvIgnored = findViewById<TextView>(R.id.tvIgnored)
        val btnTest = findViewById<android.widget.Button>(R.id.btnTest)

        // Load saved duration (ms) and reflect it on the slider.
        // Slider progress 0-90 maps to 10ms-100ms (progress + 10).
        val savedMs = TapGuardSettings.getDurationMs(this)
        seekBar.progress = (savedMs - 10).toInt().coerceIn(0, 90)
        tvDurationValue.text = "${TapGuardSettings.getDurationSecondsLabel(this)} s"

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val durationMs = (progress + 10).toLong() // 10ms - 100ms
                TapGuardSettings.setDurationMs(this@MainActivity, durationMs)
                tvDurationValue.text = "${TapGuardSettings.getDurationSecondsLabel(this@MainActivity)} s"
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        // Demo button: shows accepted vs ignored counts so you can see
        // TapGuard working in real time.
        btnTest.setOnClickListener {
            val now = System.currentTimeMillis()
            val durationMs = TapGuardSettings.getDurationMs(this)
            if (now - lastAcceptedTapTime >= durationMs) {
                lastAcceptedTapTime = now
                acceptedCount++
                tvAccepted.text = "Accepted taps: $acceptedCount"
            } else {
                ignoredCount++
                tvIgnored.text = "Ignored taps: $ignoredCount"
            }
        }

        // Example of how to protect ANY other button elsewhere in your app:
        // someOtherButton.setGuardedClickListener(this) {
        //     // your click action
        // }
    }
}
