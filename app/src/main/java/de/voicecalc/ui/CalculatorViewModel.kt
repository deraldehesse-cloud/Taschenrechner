package de.voicecalc.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.voicecalc.data.CalcStorage
import de.voicecalc.engine.CalcResult
import de.voicecalc.engine.CalculatorEngine
import de.voicecalc.engine.FractionHelper
import de.voicecalc.ui.model.CalcMode
import de.voicecalc.ui.model.CalculatorUiState
import de.voicecalc.ui.model.HistoryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val engine = CalculatorEngine()
    private val storage = CalcStorage(application)
    private val idCounter = AtomicLong(System.currentTimeMillis())
    private val clearTracker = ClearTapTracker()

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedHistory = storage.loadHistory()
            val savedVars = storage.loadVariables()
            engine.restoreVariables(savedVars)

            val maxSavedId = savedHistory.maxOfOrNull { it.id } ?: 0L
            idCounter.updateAndGet { current -> maxOf(current, maxSavedId + 1L) }

            val latest = savedHistory.firstOrNull()
            _uiState.update { state ->
                state.copy(
                    history = savedHistory,
                    variables = engine.getVariables(),
                    result = latest?.result ?: "0",
                    lastNumericResult = latest?.numericValue ?: savedVars["ans"]
                )
            }
        }
    }

    fun selectMode(mode: CalcMode) {
        _uiState.update { state ->
            val secondary = if (mode == CalcMode.VAR) {
                formatVariablesSummary(state.variables)
            } else {
                state.secondaryReadout
            }
            state.copy(mode = mode, secondaryReadout = secondary)
        }
    }

    fun onKeyInput(key: String) {
        _uiState.update { state ->
            // Nach Fehler: Anzeige leeren, Taste auf leerer Eingabe verarbeiten
            val working = if (state.isError) {
                state.copy(
                    expression = "",
                    result = "0",
                    secondaryReadout = "",
                    isError = false,
                    isFractionView = false,
                    justEvaluated = false,
                    heardCandidates = emptyList()
                )
            } else {
                state
            }

            val isContinuationOp = key in continuationOperators
            val baseExpr = when {
                working.justEvaluated && isContinuationOp -> {
                    val ansText = working.lastNumericResult?.let { engine.formatNumber(it) } ?: working.result
                    ansText
                }
                working.justEvaluated -> ""
                else -> working.expression
            }

            working.copy(
                expression = baseExpr + key,
                justEvaluated = false,
                isFractionView = false,
                isError = false,
                heardCandidates = emptyList()
            )
        }
    }

    fun onClear() {
        if (clearTracker.registerTap()) {
            onClearAll()
            return
        }
        clearInput()
    }

    fun onClearAll() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                result = "0",
                secondaryReadout = "",
                voiceTranscript = "Verlauf geleert",
                isFractionView = false,
                justEvaluated = false,
                isError = false,
                heardCandidates = emptyList(),
                history = emptyList()
            )
        }
        viewModelScope.launch { storage.saveHistory(emptyList()) }
    }

    fun onBackspace() {
        if (_uiState.value.isError) {
            clearInput()
            return
        }
        _uiState.update { state ->
            state.copy(
                expression = state.expression.dropLast(1),
                justEvaluated = false,
                heardCandidates = emptyList()
            )
        }
    }

    private fun clearInput() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                result = "0",
                secondaryReadout = "",
                voiceTranscript = "",
                isFractionView = false,
                justEvaluated = false,
                isError = false,
                heardCandidates = emptyList()
            )
        }
    }

    fun onUseAns() {
        _uiState.update { state ->
            val ansText = state.lastNumericResult?.let { engine.formatNumber(it) }
                ?: engine.formatNumber(engine.lastAnswer)
            val prefix = if (state.justEvaluated) "" else state.expression
            state.copy(
                expression = prefix + ansText,
                justEvaluated = false
            )
        }
    }

    fun onToggleFraction() {
        val state = _uiState.value
        val numeric = state.lastNumericResult ?: run {
            if (state.expression.isNotBlank()) {
                evaluateInput(state.expression, isVoice = false)
            }
            _uiState.value.lastNumericResult
        } ?: return

        val fraction = FractionHelper.toFractionString(numeric) ?: return
        val decimal = engine.formatNumber(numeric)

        _uiState.update { current ->
            if (current.isFractionView) {
                current.copy(
                    result = decimal,
                    isFractionView = false,
                    secondaryReadout = "BRUCH: $fraction"
                )
            } else {
                current.copy(
                    result = fraction,
                    isFractionView = true,
                    secondaryReadout = "DEZ: $decimal"
                )
            }
        }
    }

    fun onConvertBaseShortcut(targetBase: String) {
        val state = _uiState.value
        val expr = state.expression.ifBlank {
            state.lastNumericResult?.let { engine.formatNumber(it) } ?: state.result
        }
        val directive = when (targetBase.uppercase(Locale.ROOT)) {
            "HEX" -> "in hex"
            "BIN" -> "in bin"
            else -> return
        }
        evaluateInput("$expr $directive", isVoice = false)
    }

    fun onConvertUnitShortcut(unitPair: String) {
        val state = _uiState.value
        val rawBase = if (state.expression.isNotBlank() && !state.justEvaluated) {
            state.expression.trim()
        } else {
            state.lastNumericResult?.let { engine.formatNumber(it) } ?: state.result
        }
        // Falls bereits eine Einheit am Ende steht, nur den numerischen Wert nutzen
        val numericPrefix = rawBase.substringBefore(" ")
        evaluateInput("$numericPrefix $unitPair", isVoice = false)
    }

    fun onStoreVariable() {
        val state = _uiState.value
        val expr = state.expression.trim()

        // Falls der Nutzer z. B. "x = 15" eingetippt hat -> direkt auswerten
        if (expr.contains("=")) {
            evaluateInput(expr, isVoice = false)
            return
        }

        // Falls nur ein Variablenname (z. B. "x", "y", "z") im Display steht -> letztes Ergebnis speichern
        val varRegex = Regex("""^[a-zA-Z][a-zA-Z0-9_]*$""")
        val targetVar = if (varRegex.matches(expr)) expr.lowercase(Locale.GERMAN) else "x"
        val valueToStore = state.lastNumericResult ?: engine.lastAnswer

        engine.setVariable(targetVar, valueToStore)
        val formatted = engine.formatNumber(valueToStore)
        val updatedVars = engine.getVariables()

        _uiState.update { current ->
            current.copy(
                expression = "$targetVar = $formatted",
                result = formatted,
                secondaryReadout = "Gespeichert: $targetVar = $formatted",
                variables = updatedVars,
                justEvaluated = true
            )
        }
        viewModelScope.launch {
            storage.saveVariables(updatedVars)
        }
    }

    fun onEvaluate() {
        evaluateInput(_uiState.value.expression, isVoice = false)
    }

    fun onHistoryClick(entry: HistoryEntry) {
        _uiState.update { state ->
            // Bei Einheiten-Ergebnissen ("88,9 mm") den reinen Zahlenwert übernehmen, damit Weiterrechnen klappt
            val cleanValue = entry.numericValue?.let { engine.formatNumber(it) } ?: entry.result
            state.copy(
                expression = cleanValue,
                justEvaluated = false,
                isFractionView = false
            )
        }
    }

    fun onVoicePartial(partial: String) {
        _uiState.update { it.copy(voiceTranscript = partial) }
    }

    fun onVoiceFinal(candidates: List<String>) {
        // Sprachbefehle nur am ersten Kandidaten prüfen
        val cmd = candidates.firstOrNull()?.lowercase(Locale.GERMAN)?.trim().orEmpty()
        when (cmd) {
            "stopp", "stop", "pause", "aufhören" -> {
                _uiState.update {
                    it.copy(
                        isHandsFree = false,
                        voiceTranscript = "Hands-Free beendet",
                        heardCandidates = emptyList()
                    )
                }
            }

            "löschen", "alles löschen", "reset", "ac" -> {
                _uiState.update {
                    it.copy(
                        expression = "",
                        result = "0",
                        secondaryReadout = "",
                        voiceTranscript = "Gelöscht",
                        isFractionView = false,
                        justEvaluated = false,
                        isError = false,
                        heardCandidates = emptyList()
                    )
                }
            }

            "verlauf löschen", "historie löschen" -> onClearAll()

            else -> {
                val picked = engine.evaluateCandidates(candidates, _uiState.value.mode)
                val heard = if (picked.result.isError) {
                    candidates.map { it.trim() }.filter { it.isNotEmpty() }
                } else {
                    emptyList()
                }
                applyResult(
                    picked.result,
                    shownInput = picked.chosen,
                    isVoice = true,
                    heardCandidates = heard
                )
            }
        }
    }

    fun onVoiceListeningChanged(listening: Boolean) {
        _uiState.update { it.copy(isListening = listening) }
    }

    fun onVoiceError(message: String) {
        _uiState.update { it.copy(voiceTranscript = message) }
    }

    fun setHandsFree(enabled: Boolean) {
        _uiState.update { it.copy(isHandsFree = enabled) }
    }

    private fun evaluateInput(input: String, isVoice: Boolean) {
        val res = engine.evaluate(input, _uiState.value.mode, isVoice = isVoice)
        applyResult(res, shownInput = input, isVoice = isVoice, heardCandidates = emptyList())
    }

    private fun applyResult(
        res: CalcResult,
        shownInput: String,
        isVoice: Boolean,
        heardCandidates: List<String> = emptyList()
    ) {
        val currentState = _uiState.value

        val updatedHistory = if (!res.isError && res.displayExpression.isNotBlank()) {
            val newEntry = HistoryEntry(
                id = idCounter.incrementAndGet(),
                expression = res.displayExpression,
                result = res.resultText,
                numericValue = res.numericValue
            )
            (listOf(newEntry) + currentState.history).take(MAX_HISTORY_SIZE)
        } else {
            currentState.history
        }

        val updatedVars = engine.getVariables()

        _uiState.update { state ->
            state.copy(
                expression = res.displayExpression,
                result = res.resultText,
                lastNumericResult = if (!res.isError) res.numericValue else state.lastNumericResult,
                isFractionView = res.isFractionDisplay,
                secondaryReadout = res.secondaryReadout,
                voiceTranscript = if (isVoice) shownInput else "",
                history = updatedHistory,
                variables = updatedVars,
                justEvaluated = !res.isError,
                isError = res.isError,
                heardCandidates = if (res.isError) heardCandidates else emptyList()
            )
        }

        if (!res.isError) {
            viewModelScope.launch {
                storage.saveHistory(updatedHistory)
                storage.saveVariables(updatedVars)
            }
        }
    }

    private fun formatVariablesSummary(vars: Map<String, Double>): String {
        val userVars = vars.filterKeys { it != "ans" }
        if (userVars.isEmpty()) return "Tippe z. B. x = 15 oder STO"
        return userVars.entries.take(4).joinToString("  |  ") { (k, v) ->
            "$k=${engine.formatNumber(v)}"
        }
    }

    private companion object {
        const val MAX_HISTORY_SIZE = 40
        val continuationOperators = setOf(
            "+", "-", "×", "÷", "^", "%", "+19%",
            " & ", " | ", " xor ", " << ", " >> "
        )
    }
}
