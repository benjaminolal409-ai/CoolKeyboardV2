package com.coolai.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.speech.RecognizerIntent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import kotlinx.coroutines.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

class CoolKeyboardService : InputMethodService() {

    private var isPasswordField = false
    private var aiJob: Job? = null
    private var currentTheme = 0 
    
    // PUT YOUR NEW GROQ API KEY HERE
    private val GROQ_API_KEY = "Bearer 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"

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.groq.com/openai/v1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val groqApi = retrofit.create(GroqApi::class.java)

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_cool_ui, null)
        setupKeys(view)
        applyTheme(view)
        return view
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        val variation = attribute?.inputType?.and(EditorInfo.TYPE_MASK_VARIATION)
        isPasswordField = variation == EditorInfo.TYPE_TEXT_VARIATION_PASSWORD ||
                          variation == EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
    }

    private fun setupKeys(view: View) {
        view.findViewById<Button>(R.id.btn_q).setOnClickListener { typeChar("q") }
        view.findViewById<Button>(R.id.btn_w).setOnClickListener { typeChar("w") }
        view.findViewById<Button>(R.id.btn_e).setOnClickListener { typeChar("e") }
        view.findViewById<Button>(R.id.btn_r).setOnClickListener { typeChar("r") }
        view.findViewById<Button>(R.id.btn_t).setOnClickListener { typeChar("t") }
        view.findViewById<Button>(R.id.btn_y).setOnClickListener { typeChar("y") }
        view.findViewById<Button>(R.id.btn_u).setOnClickListener { typeChar("u") }
        view.findViewById<Button>(R.id.btn_i).setOnClickListener { typeChar("i") }
        view.findViewById<Button>(R.id.btn_o).setOnClickListener { typeChar("o") }
        view.findViewById<Button>(R.id.btn_p).setOnClickListener { typeChar("p") }
        view.findViewById<Button>(R.id.btn_a).setOnClickListener { typeChar("a") }
        view.findViewById<Button>(R.id.btn_s).setOnClickListener { typeChar("s") }
        view.findViewById<Button>(R.id.btn_d).setOnClickListener { typeChar("d") }
        view.findViewById<Button>(R.id.btn_f).setOnClickListener { typeChar("f") }
        view.findViewById<Button>(R.id.btn_g).setOnClickListener { typeChar("g") }
        view.findViewById<Button>(R.id.btn_h).setOnClickListener { typeChar("h") }
        view.findViewById<Button>(R.id.btn_j).setOnClickListener { typeChar("j") }
        view.findViewById<Button>(R.id.btn_k).setOnClickListener { typeChar("k") }
        view.findViewById<Button>(R.id.btn_l).setOnClickListener { typeChar("l") }

        view.findViewById<Button>(R.id.btn_space).setOnClickListener { typeChar(" ") }
        view.findViewById<Button>(R.id.btn_enter).setOnClickListener { 
            playHaptics()
            currentInputConnection.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER))
        }
        view.findViewById<Button>(R.id.btn_delete).setOnClickListener { 
            playHaptics()
            currentInputConnection.deleteSurroundingText(1, 0) 
        }
        view.findViewById<Button>(R.id.btn_shift).setOnClickListener { 
            playHaptics()
            Toast.makeText(this, "Shift toggled", Toast.LENGTH_SHORT).show() 
        }

        view.findViewById<Button>(R.id.btn_ai_reply).setOnClickListener {
            triggerAI("REPLY", "Give exactly ONE short, cool, clever reply to this text: '")
        }
        view.findViewById<Button>(R.id.btn_ai_email).setOnClickListener {
            triggerAI("EMAIL", "Write a 2-sentence professional email about: '")
        }
        view.findViewById<Button>(R.id.btn_ai_translate).setOnClickListener {
            triggerAI("TRANSLATE", "Translate this text to Spanish: '") 
        }
        view.findViewById<Button>(R.id.btn_voice).setOnClickListener {
            playHaptics()
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...")
            }
            Toast.makeText(this, "Voice typing requires Activity result handling!", Toast.LENGTH_LONG).show()
        }
        view.findViewById<Button>(R.id.btn_clipboard).setOnClickListener {
            playHaptics()
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
            if (clip != null) {
                currentInputConnection.commitText(clip, 1)
            } else {
                Toast.makeText(this, "Clipboard is empty", Toast.LENGTH_SHORT).show()
            }
        }
        view.findViewById<Button>(R.id.btn_emoji).setOnClickListener {
            playHaptics()
            currentInputConnection.commitText("😀", 1)
        }
        view.findViewById<Button>(R.id.btn_theme).setOnClickListener {
            playHaptics()
            currentTheme = if (currentTheme == 0) 1 else 0
            applyTheme(view)
        }
    }

    private fun typeChar(char: String) {
        playHaptics()
        currentInputConnection.commitText(char, 1)
    }

    private fun playHaptics() {
        val vibrator = getSystemService(VIBRATOR_SERVICE) as android.os.Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(15, 40))
        } else {
            vibrator.vibrate(15)
        }
        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.3f)
    }

    private fun applyTheme(view: View) {
        val mainLayout = view.findViewById<LinearLayout>(R.id.main_keyboard_layout)
        if (currentTheme == 0) {
            mainLayout.setBackgroundColor(0xFF121212.toInt()) 
        } else {
            mainLayout.setBackgroundColor(0xFF0A192F.toInt()) 
        }
    }

    private fun triggerAI(mode: String, promptStart: String) {
        if (isPasswordField) {
            Toast.makeText(this, "AI disabled in password fields", Toast.LENGTH_SHORT).show()
            return
        }
        val contextText = currentInputConnection.getTextBeforeCursor(100, 0)?.toString() ?: ""
        if (contextText.isBlank()) {
            Toast.makeText(this, "Type something first!", Toast.LENGTH_SHORT).show()
            return
        }
        showLoadingSuggestion("✨ AI thinking...")
        aiJob?.cancel()
        aiJob = CoroutineScope(Dispatchers.IO).launch {
            try {
                val fullPrompt = promptStart + contextText + "'. Output ONLY the result."
                val request = GroqRequest(
                    model = "llama-3.1-8b-instant", 
                    messages = listOf(Msg("user", fullPrompt)),
                    max_tokens = 100
                )
                val response = groqApi.chat(GROQ_API_KEY, request)
                val aiText = response.choices.firstOrNull()?.message?.content?.trim() ?: "No response"
                withContext(Dispatchers.Main) { showActionableSuggestion(aiText) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { showLoadingSuggestion("AI Error. Check internet.") }
            }
        }
    }

    private fun showLoadingSuggestion(text: String) { updateSuggestionBar(text, false) }
    private fun showActionableSuggestion(text: String) { updateSuggestionBar(text, true) }

    private fun updateSuggestionBar(text: String, isClickable: Boolean) {
        val suggestionBar = currentInputView?.findViewById<LinearLayout>(R.id.suggestion_bar)
        suggestionBar?.removeAllViews()
        val btn = Button(this).apply {
            this.text = text
            setTextColor(0xFF00E5FF.toInt())
            setBackgroundColor(0xFF121212.toInt())
            if (isClickable) {
                setOnClickListener {
                    currentInputConnection.commitText(text + " ", 1)
                    suggestionBar?.removeAllViews()
                }
            }
        }
        suggestionBar?.addView(btn)
    }
}

data class GroqRequest(val model: String, val messages: List<Msg>, val max_tokens: Int)
data class Msg(val role: String, val content: String)
data class GroqResponse(val choices: List<Choice>)
data class Choice(val message: Msg)

interface GroqApi {
    @POST("chat/completions")
    suspend fun chat(@Header("Authorization") auth: String, @Body req: GroqRequest): GroqResponse
}
