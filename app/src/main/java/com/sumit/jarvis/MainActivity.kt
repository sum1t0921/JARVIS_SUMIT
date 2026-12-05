package com.sumit.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var reply: TextView
    private var ready = false
    private var languageHindi = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 28, 24, 24)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(3, 8, 23), Color.rgb(5, 23, 48), Color.rgb(0, 5, 18))
            )
        }

        val brand = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 32f
            letterSpacing = 0.18f
            setTextColor(Color.rgb(65, 190, 255))
            typeface = Typeface.create("sans-serif-light", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        root.addView(brand, LinearLayout.LayoutParams(-1, 70))

        val sub = TextView(this).apply {
            text = "PERSONAL AI ASSISTANT  •  SUMIT EDITION"
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(119, 190, 230))
            gravity = Gravity.CENTER
        }
        root.addView(sub, LinearLayout.LayoutParams(-1, 32))

        val orb = TextView(this).apply {
            text = "◉"
            textSize = 100f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(48, 176, 255))
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.argb(22, 35, 165, 255))
                setStroke(2, Color.rgb(34, 150, 235))
            }
        }
        val orbParams = LinearLayout.LayoutParams(210, 210)
        orbParams.setMargins(0, 26, 0, 20)
        root.addView(orb, orbParams)

        status = makeText("SYSTEM ONLINE • READY", 13f, Color.rgb(90, 215, 255), true)
        root.addView(status, LinearLayout.LayoutParams(-1, 34))

        transcript = makePanel("You: Tap the microphone and speak")
        root.addView(transcript, panelParams())
        reply = makePanel("JARVIS: Namaste Sumit! Main taiyaar hoon. / Hello Sumit! I'm ready.")
        root.addView(reply, panelParams())

        val langButton = makeButton("LANGUAGE: HINDI / ENGLISH")
        langButton.setOnClickListener {
            languageHindi = !languageHindi
            langButton.text = if (languageHindi) "LANGUAGE: HINDI" else "LANGUAGE: ENGLISH"
            say(if (languageHindi) "अब हिंदी मोड चालू है।" else "English mode is now on.")
        }
        root.addView(langButton, buttonParams())

        val mic = makeButton("🎙  TAP TO TALK")
        mic.textSize = 18f
        mic.setOnClickListener { startListening() }
        root.addView(mic, buttonParams())

        val help = TextView(this).apply {
            text = "Try: time • date • hello • open settings"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        root.addView(help, LinearLayout.LayoutParams(-1, 40))
        setContentView(root)
    }

    private fun makeText(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) setTypeface(null, Typeface.BOLD)
        }

    private fun makePanel(value: String) = TextView(this).apply {
        text = value
        textSize = 14f
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER_VERTICAL
        setPadding(16, 12, 16, 12)
        background = GradientDrawable().apply {
            setColor(Color.argb(100, 10, 35, 65))
            setCornerRadius(18f)
            setStroke(1, Color.rgb(30, 105, 160))
        }
    }

    private fun panelParams() = LinearLayout.LayoutParams(-1, 76).apply {
        setMargins(0, 8, 0, 8)
    }

    private fun makeButton(label: String) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 14f
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(Color.rgb(12, 75, 125))
            setCornerRadius(24f)
            setStroke(1, Color.rgb(65, 185, 255))
        }
    }

    private fun buttonParams() = LinearLayout.LayoutParams(-1, 56).apply {
        setMargins(0, 8, 0, 8)
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (languageHindi) "hi-IN" else "en-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (languageHindi) "JARVIS se baat karein" else "Speak to JARVIS")
        }
        try {
            status.text = "LISTENING..."
            startActivityForResult(intent, 101)
        } catch (_: Exception) {
            status.text = "VOICE INPUT UNAVAILABLE"
            reply.text = "JARVIS: Please install or enable Google speech services."
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == RESULT_OK) {
            val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: return
            transcript.text = "You: $words"
            respond(words)
        }
        status.text = "SYSTEM ONLINE • READY"
    }

    private fun respond(input: String) {
        val q = input.lowercase(Locale.ROOT)
        val answer = when {
            q.contains("time") || q.contains("समय") || q.contains("टाइम") ->
                if (languageHindi) "अभी समय ${java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())} है।"
                else "The time is ${java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())}."
            q.contains("date") || q.contains("तारीख") || q.contains("दिनांक") ->
                if (languageHindi) "आज ${java.text.SimpleDateFormat("dd MMMM yyyy", Locale("hi", "IN")).format(java.util.Date())} है।"
                else "Today is ${java.text.SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH).format(java.util.Date())}."
            q.contains("hello") || q.contains("hi") || q.contains("नमस्ते") || q.contains("हेलो") ->
                if (languageHindi) "नमस्ते Sumit! मैं आपका JARVIS असिस्टेंट हूँ।" else "Hello Sumit! I am your JARVIS assistant."
            q.contains("settings") || q.contains("सेटिंग") -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                if (languageHindi) "फोन की सेटिंग्स खोल रहा हूँ।" else "Opening phone settings."
            }
            else -> if (languageHindi) "मैंने सुना: $input। अभी मैं बेसिक कमांड समझ सकता हूँ।" else "I heard: $input. I can handle basic commands for now."
        }
        reply.text = "JARVIS: $answer"
        say(answer)
    }

    private fun say(message: String) {
        if (ready) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(statusCode: Int) {
        ready = statusCode == TextToSpeech.SUCCESS
        if (ready) {
            tts.language = if (languageHindi) Locale("hi", "IN") else Locale.US
            say("Namaste Sumit. JARVIS online.")
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}
