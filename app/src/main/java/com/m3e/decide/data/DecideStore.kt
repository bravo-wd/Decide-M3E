package com.m3e.decide.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import java.util.Locale

object DecideStore {
    private const val PREFS_NAME = "decide_prefs"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_OLED = "is_oled"
    private const val KEY_COLOR_SEED = "color_seed"
    private const val KEY_LANGUAGE = "app_language"
    private const val KEY_HAPTICS = "haptics_enabled"
    private const val KEY_SHAKE = "shake_to_roll"
    private const val KEY_NO_REPEAT = "no_repeat_mode"
    private const val KEY_WHEELS = "wheels_json"
    private const val KEY_SELECTED_WHEEL = "selected_wheel_id"
    private const val KEY_HISTORY = "history_json"
    private const val MAX_HISTORY = 200

    private lateinit var prefs: SharedPreferences

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _isOled = MutableStateFlow(false)
    val isOled: StateFlow<Boolean> = _isOled.asStateFlow()

    private val _colorSeed = MutableStateFlow(PulseColorSeed.ORION)
    val colorSeed: StateFlow<PulseColorSeed> = _colorSeed.asStateFlow()

    private val _appLanguage = MutableStateFlow(AppLanguage.SYSTEM)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(true)
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _shakeToRoll = MutableStateFlow(true)
    val shakeToRoll: StateFlow<Boolean> = _shakeToRoll.asStateFlow()

    private val _noRepeatMode = MutableStateFlow(false)
    val noRepeatMode: StateFlow<Boolean> = _noRepeatMode.asStateFlow()

    private val _wheels = MutableStateFlow<List<WheelConfig>>(emptyList())
    val wheels: StateFlow<List<WheelConfig>> = _wheels.asStateFlow()

    private val _selectedWheelId = MutableStateFlow("")
    val selectedWheelId: StateFlow<String> = _selectedWheelId.asStateFlow()

    private val _history = MutableStateFlow<List<DecisionRecord>>(emptyList())
    val history: StateFlow<List<DecisionRecord>> = _history.asStateFlow()

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        _themeMode.value = runCatching {
            ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)

        _isOled.value = prefs.getBoolean(KEY_OLED, false)

        _colorSeed.value = runCatching {
            PulseColorSeed.valueOf(prefs.getString(KEY_COLOR_SEED, PulseColorSeed.ORION.name) ?: PulseColorSeed.ORION.name)
        }.getOrDefault(PulseColorSeed.ORION)

        _appLanguage.value = runCatching {
            AppLanguage.valueOf(prefs.getString(KEY_LANGUAGE, AppLanguage.SYSTEM.name) ?: AppLanguage.SYSTEM.name)
        }.getOrDefault(AppLanguage.SYSTEM)

        _hapticsEnabled.value = prefs.getBoolean(KEY_HAPTICS, true)
        _shakeToRoll.value = prefs.getBoolean(KEY_SHAKE, true)
        _noRepeatMode.value = prefs.getBoolean(KEY_NO_REPEAT, false)

        val sysIsZh = Locale.getDefault().language.startsWith("zh", ignoreCase = true)
        val useZh = when (_appLanguage.value) {
            AppLanguage.ZH -> true
            AppLanguage.EN -> false
            AppLanguage.SYSTEM -> sysIsZh
        }

        val loadedWheels = parseWheels(prefs.getString(KEY_WHEELS, null))
            .ifEmpty { defaultWheels(useZh) }
        _wheels.value = loadedWheels

        val savedId = prefs.getString(KEY_SELECTED_WHEEL, "") ?: ""
        _selectedWheelId.value = loadedWheels.firstOrNull { it.id == savedId }?.id
            ?: loadedWheels.first().id

        _history.value = parseHistory(prefs.getString(KEY_HISTORY, null))
    }

    fun defaultWheels(isZh: Boolean): List<WheelConfig> = if (isZh) {
        listOf(
            WheelConfig(
                id = "builtin_eat",
                title = "今天吃什么",
                isBuiltIn = true,
                items = listOf(
                    WheelItem("eat_1", "火锅"),
                    WheelItem("eat_2", "烤肉"),
                    WheelItem("eat_3", "日料"),
                    WheelItem("eat_4", "轻食沙拉"),
                    WheelItem("eat_5", "麻辣烫"),
                    WheelItem("eat_6", "汉堡"),
                    WheelItem("eat_7", "粤菜茶点"),
                    WheelItem("eat_8", "拉面")
                )
            ),
            WheelConfig(
                id = "builtin_decide",
                title = "做个决定",
                isBuiltIn = true,
                items = listOf(
                    WheelItem("dec_1", "立刻去做"),
                    WheelItem("dec_2", "再想想"),
                    WheelItem("dec_3", "换个方案"),
                    WheelItem("dec_4", "听直觉"),
                    WheelItem("dec_5", "明天再说"),
                    WheelItem("dec_6", "冲就对了")
                )
            ),
            WheelConfig(
                id = "builtin_drink",
                title = "喝点什么",
                isBuiltIn = true,
                items = listOf(
                    WheelItem("drk_1", "美式咖啡"),
                    WheelItem("drk_2", "拿铁"),
                    WheelItem("drk_3", "鲜果茶"),
                    WheelItem("drk_4", "奶茶"),
                    WheelItem("drk_5", "气泡水"),
                    WheelItem("drk_6", "乌龙茶")
                )
            ),
            WheelConfig(
                id = "builtin_party",
                title = "聚会挑战",
                isBuiltIn = true,
                items = listOf(
                    WheelItem("pty_1", "真心话"),
                    WheelItem("pty_2", "大冒险"),
                    WheelItem("pty_3", "唱首歌"),
                    WheelItem("pty_4", "请喝饮料"),
                    WheelItem("pty_5", "模仿表情包"),
                    WheelItem("pty_6", "免罚一次")
                )
            )
        )
    } else {
        listOf(
            WheelConfig(
                id = "builtin_eat",
                title = "What to Eat",
                isBuiltIn = true,
                items = listOf(
                    WheelItem("eat_1", "Hot Pot"),
                    WheelItem("eat_2", "BBQ"),
                    WheelItem("eat_3", "Sushi"),
                    WheelItem("eat_4", "Fresh Salad"),
                    WheelItem("eat_5", "Noodles"),
                    WheelItem("eat_6", "Burger"),
                    WheelItem("eat_7", "Dim Sum"),
                    WheelItem("eat_8", "Ramen")
                )
            ),
            WheelConfig(
                id = "builtin_decide",
                title = "Yes or No",
                isBuiltIn = true,
                items = listOf(
                    WheelItem("dec_1", "Do It Now"),
                    WheelItem("dec_2", "Think Twice"),
                    WheelItem("dec_3", "Try Plan B"),
                    WheelItem("dec_4", "Trust Gut"),
                    WheelItem("dec_5", "Wait Tomorrow"),
                    WheelItem("dec_6", "Go For It")
                )
            ),
            WheelConfig(
                id = "builtin_drink",
                title = "Drink Pick",
                isBuiltIn = true,
                items = listOf(
                    WheelItem("drk_1", "Americano"),
                    WheelItem("drk_2", "Latte"),
                    WheelItem("drk_3", "Fruit Tea"),
                    WheelItem("drk_4", "Milk Tea"),
                    WheelItem("drk_5", "Sparkling"),
                    WheelItem("drk_6", "Oolong Tea")
                )
            ),
            WheelConfig(
                id = "builtin_party",
                title = "Party Fun",
                isBuiltIn = true,
                items = listOf(
                    WheelItem("pty_1", "Truth"),
                    WheelItem("pty_2", "Dare"),
                    WheelItem("pty_3", "Sing a Song"),
                    WheelItem("pty_4", "Buy a Drink"),
                    WheelItem("pty_5", "Mime Emoji"),
                    WheelItem("pty_6", "Free Pass")
                )
            )
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun setOledMode(enabled: Boolean) {
        _isOled.value = enabled
        prefs.edit().putBoolean(KEY_OLED, enabled).apply()
    }

    fun setColorSeed(seed: PulseColorSeed) {
        _colorSeed.value = seed
        prefs.edit().putString(KEY_COLOR_SEED, seed.name).apply()
    }

    fun setAppLanguage(lang: AppLanguage) {
        _appLanguage.value = lang
        prefs.edit().putString(KEY_LANGUAGE, lang.name).apply()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        _hapticsEnabled.value = enabled
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
    }

    fun setShakeToRoll(enabled: Boolean) {
        _shakeToRoll.value = enabled
        prefs.edit().putBoolean(KEY_SHAKE, enabled).apply()
    }

    fun setNoRepeatMode(enabled: Boolean) {
        _noRepeatMode.value = enabled
        prefs.edit().putBoolean(KEY_NO_REPEAT, enabled).apply()
    }

    fun selectWheel(id: String) {
        if (_wheels.value.any { it.id == id }) {
            _selectedWheelId.value = id
            prefs.edit().putString(KEY_SELECTED_WHEEL, id).apply()
        }
    }

    fun saveWheel(config: WheelConfig) {
        val current = _wheels.value.toMutableList()
        val idx = current.indexOfFirst { it.id == config.id }
        if (idx >= 0) {
            current[idx] = config
        } else {
            current.add(config)
        }
        _wheels.value = current
        _selectedWheelId.value = config.id
        persistWheels(current)
        prefs.edit().putString(KEY_SELECTED_WHEEL, config.id).apply()
    }

    fun deleteWheel(id: String): Boolean {
        val current = _wheels.value
        if (current.size <= 1) return false
        val filtered = current.filterNot { it.id == id }
        if (filtered.size == current.size) return false
        _wheels.value = filtered
        persistWheels(filtered)
        if (_selectedWheelId.value == id) {
            val nextId = filtered.first().id
            _selectedWheelId.value = nextId
            prefs.edit().putString(KEY_SELECTED_WHEEL, nextId).apply()
        }
        return true
    }

    fun resetDefaultWheels(isZh: Boolean) {
        val custom = _wheels.value.filterNot { it.isBuiltIn }
        val fresh = defaultWheels(isZh) + custom
        _wheels.value = fresh
        persistWheels(fresh)
        if (fresh.none { it.id == _selectedWheelId.value }) {
            val nextId = fresh.first().id
            _selectedWheelId.value = nextId
            prefs.edit().putString(KEY_SELECTED_WHEEL, nextId).apply()
        }
    }

    fun addRecord(record: DecisionRecord) {
        val next = (listOf(record) + _history.value).take(MAX_HISTORY)
        _history.value = next
        persistHistory(next)
    }

    fun removeRecord(id: String): DecisionRecord? {
        val target = _history.value.firstOrNull { it.id == id } ?: return null
        val next = _history.value.filterNot { it.id == id }
        _history.value = next
        persistHistory(next)
        return target
    }

    fun restoreRecord(record: DecisionRecord) {
        val next = (_history.value.filterNot { it.id == record.id } + record)
            .sortedByDescending { it.timestampMs }
            .take(MAX_HISTORY)
        _history.value = next
        persistHistory(next)
    }

    fun clearHistory() {
        _history.value = emptyList()
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    private fun persistWheels(list: List<WheelConfig>) {
        val arr = JSONArray().apply { list.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_WHEELS, arr.toString()).apply()
    }

    private fun persistHistory(list: List<DecisionRecord>) {
        val arr = JSONArray().apply { list.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    private fun parseWheels(raw: String?): List<WheelConfig> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { w ->
                        val cfg = WheelConfig.fromJson(w)
                        if (cfg.items.size >= 2) add(cfg)
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseHistory(raw: String?): List<DecisionRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(DecisionRecord.fromJson(it)) }
                }
            }
        }.getOrDefault(emptyList())
    }
}
