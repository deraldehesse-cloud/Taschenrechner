package de.voicecalc.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.voicecalc.data.CalcStorage
import de.voicecalc.engine.CalcResult
import de.voicecalc.engine.CalculatorEngine
import de.voicecalc.engine.FractionHelper
import de.voicecalc.engine.VoiceCommand
import de.voicecalc.engine.parseVoiceCommand
import de.voicecalc.ui.model.AngleMode
import de.voicecalc.ui.model.AppLanguage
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

    @Volatile
    private var languageTouchedByUser = false

    @Volatile
    private var angleTouchedByUser = false

    init {
        viewModelScope.launch {
            val savedLanguage = storage.loadLanguage()
            if (!languageTouchedByUser) {
                engine.language = savedLanguage
                _uiState.update { state ->
                    val secondary = if (state.mode == CalcMode.VAR) {
                        formatVariablesSummary(state.variables, savedLanguage)
                    } else {
                        state.secondaryReadout
                    }
                    state.copy(
                        language = savedLanguage,
                        secondaryReadout = secondary
                    )
                }
            }

            val savedAngleMode = storage.loadAngleMode()
            if (!angleTouchedByUser) {
                engine.angleMode = savedAngleMode
                _uiState.update { state ->
                    state.copy(angleMode = savedAngleMode)
                }
            }

            val savedHistory = storage.loadHistory()
            val savedVars = storage.loadVariables()
            engine.restoreVariables(savedVars)

            val maxSavedId = savedHistory.maxOfOrNull { it.id } ?: 0L
            idCounter.updateAndGet { current -> maxOf(current, maxSavedId + 1L) }

            val latest = savedHistory.firstOrNull()
            _uiState.update { state ->
                val updatedVars = engine.getVariables()
                val secondary = if (state.mode == CalcMode.VAR) {
                    formatVariablesSummary(updatedVars, state.language)
                } else {
                    state.secondaryReadout
                }
                state.copy(
                    history = savedHistory,
                    variables = updatedVars,
                    result = latest?.result ?: "0",
                    lastNumericResult = latest?.numericValue ?: savedVars["ans"],
                    secondaryReadout = secondary
                )
            }
        }
    }

    fun onToggleLanguage() {
        languageTouchedByUser = true
        var nextLanguage = AppLanguage.DE
        _uiState.update { state ->
            val next = state.language.toggled()
            nextLanguage = next
            engine.language = next
            val secondary = if (state.mode == CalcMode.VAR) {
                formatVariablesSummary(state.variables, next)
            } else {
                ""
            }
            if (state.isError) {
                state.copy(
                    language = next,
                    expression = "",
                    result = "0",
                    secondaryReadout = secondary,
                    voiceTranscript = "",
                    isError = false,
                    isFractionView = false,
                    justEvaluated = false,
                    heardCandidates = emptyList()
                )
            } else {
                state.copy(
                    language = next,
                    secondaryReadout = secondary,
                    voiceTranscript = "",
                    heardCandidates = emptyList()
                )
            }
        }
        viewModelScope.launch { storage.saveLanguage(nextLanguage) }
    }

    fun onToggleAngleMode() {
        angleTouchedByUser = true
        var nextAngleMode = AngleMode.DEG
        _uiState.update { state ->
            val next = state.angleMode.toggled()
            nextAngleMode = next
            engine.angleMode = next
            state.copy(angleMode = next)
        }
        viewModelScope.launch { storage.saveAngleMode(nextAngleMode) }
    }

    fun selectMode(mode: CalcMode) {
        _uiState.update { state ->
            val secondary = if (mode == CalcMode.VAR) {
                formatVariablesSummary(state.variables, state.language)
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
                expression = appendKey(baseExpr, key),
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
            val strings = UiStrings.of(state.language)
            state.copy(
                expression = "",
                result = "0",
                secondaryReadout = "",
                voiceTranscript = strings.historyCleared,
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
            val strings = UiStrings.of(current.language)
            if (current.isFractionView) {
                current.copy(
                    result = decimal,
                    isFractionView = false,
                    secondaryReadout = "${strings.fractionPrefix} $fraction"
                )
            } else {
                current.copy(
                    result = fraction,
                    isFractionView = true,
                    secondaryReadout = "${strings.decimalPrefix} $decimal"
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
        val targetVar = if (varRegex.matches(expr) && !engine.isReservedName(expr)) {
            expr.lowercase(Locale.GERMAN)
        } else {
            "x"
        }
        val valueToStore = state.lastNumericResult ?: engine.lastAnswer

        engine.setVariable(targetVar, valueToStore)
        val formatted = engine.formatNumber(valueToStore)
        val updatedVars = engine.getVariables()

        _uiState.update { current ->
            val strings = UiStrings.of(current.language)
            current.copy(
                expression = "$targetVar = $formatted",
                result = formatted,
                secondaryReadout = "${strings.storedPrefix} $targetVar = $formatted",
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
        // STOP/CLEAR/CLEAR_HISTORY nur am ersten Kandidaten mit Vorrang; SUM_HISTORY darf in beliebigem Kandidaten stehen
        val language = _uiState.value.language
        val strings = UiStrings.of(language)
        val firstTrimmed = candidates.firstOrNull()?.trim().orEmpty()
        val firstCommand = parseVoiceCommand(firstTrimmed, language)
        val (command, matchedCandidate) = if (firstCommand != null) {
            firstCommand to firstTrimmed
        } else {
            val sumMatch = candidates
                .map { it.trim() }
                .firstOrNull { parseVoiceCommand(it, language) == VoiceCommand.SUM_HISTORY }
            if (sumMatch != null) {
                VoiceCommand.SUM_HISTORY to sumMatch
            } else {
                null to firstTrimmed
            }
        }

        when (command) {
            VoiceCommand.STOP -> {
                _uiState.update {
                    it.copy(
                        isHandsFree = false,
                        voiceTranscript = strings.handsFreeStopped,
                        heardCandidates = emptyList()
                    )
                }
            }

            VoiceCommand.CLEAR -> {
                _uiState.update {
                    it.copy(
                        expression = "",
                        result = "0",
                        secondaryReadout = "",
                        voiceTranscript = strings.cleared,
                        isFractionView = false,
                        justEvaluated = false,
                        isError = false,
                        heardCandidates = emptyList()
                    )
                }
            }

            VoiceCommand.CLEAR_HISTORY -> onClearAll()

            VoiceCommand.SUM_HISTORY -> {
                val valuesOldestFirst = _uiState.value.history.asReversed().map { it.numericValue }
                val res = engine.sumHistory(valuesOldestFirst)
                applyResult(res, shownInput = matchedCandidate, isVoice = true)
            }

            null -> {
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

    private fun formatVariablesSummary(vars: Map<String, Double>, language: AppLanguage): String {
        val userVars = vars.filterKeys { it != "ans" }
        if (userVars.isEmpty()) return UiStrings.of(language).varHint
        return userVars.entries.take(4).joinToString("  |  ") { (k, v) ->
            "$k=${engine.formatNumber(v)}"
        }
    }

    private companion object {
        const val MAX_HISTORY_SIZE = 40
        val continuationOperators = setOf(
            "+", "-", "×", "÷", "^", "%", "+19%",
            "!", "ⁿ√(",
            " & ", " | ", " xor ", " << ", " >> "
        )
    }
}
