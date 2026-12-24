package com.jarvis.launcher.ai

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.launcher.JarvisApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class ChatMessage(val role: String, val text: String)

enum class JarvisState { Idle, Listening, Thinking, Speaking }

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as JarvisApplication

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    val routines = app.settings.routines.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, emptyList())

    private val _state = MutableStateFlow(JarvisState.Idle)
    val state: StateFlow<JarvisState> = _state

    private val _streaming = MutableStateFlow("")
    val streaming: StateFlow<String> = _streaming

    private var recognizer: SpeechRecognizer? = null

    init {
        viewModelScope.launch {
            val history = withContext(Dispatchers.IO) { kotlinx.coroutines.flow.first(app.settings.chatHistory) }
            _messages.value = history.map { (role, text) -> ChatMessage(role, text) }
        }
    }

    private fun persistHistory() {
        viewModelScope.launch {
            app.settings.saveChatHistory(_messages.value.map { it.role to it.text })
        }
    }

    fun startListening() {
        val context = getApplication<Application>()
        if (!SpeechRecognizer.isRecognitionAvailable(context)) return
        viewModelScope.launch {
            val lang = app.settings.jarvisLang.let { flow -> withContext(Dispatchers.IO) { kotlinx.coroutines.flow.first(flow) } }
            val locale = if (lang == "hi") Locale("hi", "IN") else Locale.UK
            recognizer?.destroy()
            val sr = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onResults(results: Bundle?) {
                        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!text.isNullOrBlank()) send(text)
                    }
                    override fun onError(error: Int) { _state.value = JarvisState.Idle }
                    override fun onReadyForSpeech(params: Bundle?) { _state.value = JarvisState.Listening }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS")
            }
            recognizer = sr
            sr.startListening(intent)
            _state.value = JarvisState.Listening
        }
    }

    fun stopListening() {
        recognizer?.stopListening()
        if (_state.value == JarvisState.Listening) _state.value = JarvisState.Idle
    }

    fun send(text: String) {
        viewModelScope.launch {
            _messages.value = _messages.value + ChatMessage("user", text)
            _state.value = JarvisState.Thinking
            _streaming.value = ""
            val keys = withContext(Dispatchers.IO) { kotlinx.coroutines.flow.first(app.settings.apiKeys) }
            val primaryId = withContext(Dispatchers.IO) { kotlinx.coroutines.flow.first(app.settings.primaryProvider) }
            val secondaryId = withContext(Dispatchers.IO) { kotlinx.coroutines.flow.first(app.settings.secondaryProvider) }
            val history = _messages.value.dropLast(1).map { it.role to it.text }

            fun modelFor(spec: ProviderSpec): String = keys["model:${spec.id}"]?.ifBlank { null } ?: spec.defaultModel

            val reply = try {
                val spec = providerById(primaryId) ?: Providers.first()
                val key = keys[spec.id].orEmpty()
                if (key.isBlank()) throw AiException("No API key for ${spec.name}")
                AiEngine.chat(spec, key, modelFor(spec), text, history) { delta ->
                    _streaming.value += delta
                }
            } catch (e: Exception) {
                if (secondaryId != "none") {
                    try {
                        val spec = providerById(secondaryId)!!
                        val key = keys[spec.id].orEmpty()
                        if (key.isBlank()) throw AiException("No API key for ${spec.name}")
                        AiEngine.chat(spec, key, modelFor(spec), text, history) { delta ->
                            _streaming.value += delta
                        }
                    } catch (e2: Exception) {
                        "I'm afraid I'm having trouble reaching my servers, sir. ${e2.message}"
                    }
                } else {
                    "I'm afraid I'm having trouble reaching my servers, sir. ${e.message}"
                }
            }

            _messages.value = _messages.value + ChatMessage("jarvis", reply)
            persistHistory()
            _state.value = JarvisState.Speaking
            val spoken = AgentExecutor.execute(getApplication(), reply)
            app.settings.setLastJarvisReply(spoken.ifBlank { reply })
            speak(spoken.ifBlank { reply })
            _state.value = JarvisState.Idle
        }
    }

    fun runRoutine(name: String, command: String) {
        viewModelScope.launch {
            _messages.value = _messages.value + ChatMessage("user", "Run routine: $name")
            send(command)
        }
    }

    fun speak(text: String) {
        viewModelScope.launch {
            val rate = withContext(Dispatchers.IO) { kotlinx.coroutines.flow.first(app.settings.jarvisVoiceRate) }
            val pitch = withContext(Dispatchers.IO) { kotlinx.coroutines.flow.first(app.settings.jarvisVoicePitch) }
            val lang = withContext(Dispatchers.IO) { kotlinx.coroutines.flow.first(app.settings.jarvisLang) }
            val tts = app.tts ?: return@launch
            tts.language = if (lang == "hi") Locale("hi", "IN") else Locale.UK
            tts.setSpeechRate(rate)
            tts.setPitch(pitch)
            tts.speak(text.take(400), android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "jarvis")
        }
    }
}
