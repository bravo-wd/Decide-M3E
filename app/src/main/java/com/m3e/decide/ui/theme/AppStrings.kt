package com.m3e.decide.ui.theme

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.m3e.decide.data.AppLanguage
import com.m3e.decide.data.PulseColorSeed
import com.m3e.decide.data.ThemeMode

data class CoinPresetSpec(
    val id: String,
    val chipLabel: String,
    val headsLabel: String,
    val tailsLabel: String,
    val headsShort: String,
    val tailsShort: String
)

data class AppStrings(
    val isEnglish: Boolean,
    val appTitle: String,
    val tabWheel: String,
    val tabDice: String,
    val tabCoin: String,
    val tabSettings: String,
    val btnNewWheel: String,
    val btnEditWheel: String,
    val btnSpin: String,
    val btnSpinAgain: String,
    val btnResetPool: String,
    val spinGoShort: String,
    val poolRemaining: (Int, Int) -> String,
    val poolExhaustedReset: String,
    val wheelResultTitle: String,
    val wheelTapOrSwipe: String,
    val editorNewTitle: String,
    val editorEditTitle: String,
    val editorWheelName: String,
    val editorItemPlaceholder: String,
    val editorAddItem: String,
    val editorSave: String,
    val editorDeleteWheel: String,
    val editorNeedTwoItems: String,
    val wheelDeleted: String,
    val dieTypeLabel: String,
    val dieCountLabel: String,
    val btnRoll: String,
    val btnUnlockAll: String,
    val diceTotalLabel: String,
    val diceLockedBadge: (Int) -> String,
    val diceTapToLockHint: String,
    val shakeHint: String,
    val coinCountLabel: String,
    val coinPresets: List<CoinPresetSpec>,
    val coinTapToFlipHint: String,
    val coinResultTitle: String,
    val coinSessionStats: (Int, Int) -> String,
    val coinResetStats: String,
    val btnFlipCoin: String,
    val historyTitle: String,
    val historyAll: String,
    val historyWheel: String,
    val historyDice: String,
    val historyCoin: String,
    val historyClear: String,
    val historyCleared: String,
    val historyDeleted: String,
    val historyEmptyTitle: String,
    val btnUndo: String,
    val sectionInteraction: String,
    val settingHaptics: String,
    val settingShakeToRoll: String,
    val settingNoRepeat: String,
    val sectionAppearance: String,
    val settingThemeMode: String,
    val settingColorSeed: String,
    val settingDynamicColor: String,
    val settingOled: String,
    val settingLanguage: String,
    val sectionData: String,
    val settingClearHistory: String,
    val historyCountUnit: (Int) -> String,
    val settingResetDefaults: String,
    val resetDefaultsDone: String,
    val settingVersion: String
) {
    fun themeModeLabel(mode: ThemeMode): String = when (mode) {
        ThemeMode.SYSTEM -> if (isEnglish) "Auto" else "自动"
        ThemeMode.DARK -> if (isEnglish) "Dark" else "暗色"
    }

    fun colorSeedLabel(seed: PulseColorSeed): String = when (seed) {
        PulseColorSeed.ORION -> if (isEnglish) "Orion" else "星辰"
        PulseColorSeed.OCEAN -> if (isEnglish) "Ocean" else "碧海"
        PulseColorSeed.FOREST -> if (isEnglish) "Forest" else "森林"
        PulseColorSeed.SUNSET -> if (isEnglish) "Sunset" else "晚霞"
        PulseColorSeed.DYNAMIC -> if (isEnglish) "Dynamic" else "动态"
    }

    fun languageLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.SYSTEM -> if (isEnglish) "System" else "系统"
        AppLanguage.ZH -> "中文"
        AppLanguage.EN -> "EN"
    }

    companion object {
        fun resolve(context: Context, lang: AppLanguage): AppStrings {
            val useEnglish = when (lang) {
                AppLanguage.EN -> true
                AppLanguage.ZH -> false
                AppLanguage.SYSTEM -> {
                    val locale = context.resources.configuration.locales[0]
                    !locale.language.startsWith("zh", ignoreCase = true)
                }
            }
            return if (useEnglish) EnStrings else ZhStrings
        }
    }
}

val LocalStrings = staticCompositionLocalOf { ZhStrings }

private val ZhStrings = AppStrings(
    isEnglish = false,
    appTitle = "决择",
    tabWheel = "转盘",
    tabDice = "骰子",
    tabCoin = "硬币",
    tabSettings = "设置",
    btnNewWheel = "新建",
    btnEditWheel = "编辑转盘",
    btnSpin = "开始转动",
    btnSpinAgain = "再转一次",
    btnResetPool = "重置轮次",
    spinGoShort = "转",
    poolRemaining = { rem, total -> "剩余 $rem/$total" },
    poolExhaustedReset = "已全部抽完，已重置",
    wheelResultTitle = "抽中结果",
    wheelTapOrSwipe = "点击中心或顺时针滑动转盘",
    editorNewTitle = "新建转盘",
    editorEditTitle = "编辑转盘",
    editorWheelName = "转盘名称",
    editorItemPlaceholder = "选项名称",
    editorAddItem = "添加选项",
    editorSave = "保存",
    editorDeleteWheel = "删除转盘",
    editorNeedTwoItems = "至少需要 2 个有效选项",
    wheelDeleted = "已删除转盘",
    dieTypeLabel = "面数",
    dieCountLabel = "颗数",
    btnRoll = "掷骰子",
    btnUnlockAll = "全部解锁",
    diceTotalLabel = "总点数",
    diceLockedBadge = { c -> "已锁 $c 颗" },
    diceTapToLockHint = "点击骰子可锁定点数",
    shakeHint = "摇一摇可投掷",
    coinCountLabel = "枚数",
    coinPresets = listOf(
        CoinPresetSpec("classic", "正 / 反", "正面", "反面", "正", "反"),
        CoinPresetSpec("yesno", "是 / 否", "是", "否", "是", "否"),
        CoinPresetSpec("goskip", "去 / 不去", "去", "不去", "去", "否")
    ),
    coinTapToFlipHint = "点击硬币或摇一摇",
    coinResultTitle = "掷币结果",
    coinSessionStats = { h, t -> "正面 $h · 反面 $t" },
    coinResetStats = "清零",
    btnFlipCoin = "抛硬币",
    historyTitle = "历史记录",
    historyAll = "全部",
    historyWheel = "转盘",
    historyDice = "骰子",
    historyCoin = "硬币",
    historyClear = "清空",
    historyCleared = "已清空历史记录",
    historyDeleted = "已删除记录",
    historyEmptyTitle = "暂无决定记录",
    btnUndo = "撤销",
    sectionInteraction = "交互与触感",
    settingHaptics = "线性马达触感",
    settingShakeToRoll = "摇一摇投掷",
    settingNoRepeat = "抽中后暂不重复",
    sectionAppearance = "外观",
    settingThemeMode = "深色模式",
    settingColorSeed = "主题色",
    settingDynamicColor = "动态取色",
    settingOled = "AMOLED 纯黑",
    settingLanguage = "语言",
    sectionData = "数据",
    settingClearHistory = "清空历史记录",
    historyCountUnit = { c -> "$c 条" },
    settingResetDefaults = "恢复默认转盘",
    resetDefaultsDone = "已恢复默认转盘",
    settingVersion = "版本"
)

private val EnStrings = AppStrings(
    isEnglish = true,
    appTitle = "DecideM3E",
    tabWheel = "Wheel",
    tabDice = "Dice",
    tabCoin = "Coin",
    tabSettings = "Settings",
    btnNewWheel = "New",
    btnEditWheel = "Edit",
    btnSpin = "Spin Wheel",
    btnSpinAgain = "Spin Again",
    btnResetPool = "Reset Pool",
    spinGoShort = "GO",
    poolRemaining = { rem, total -> "$rem/$total left" },
    poolExhaustedReset = "All picked — pool reset",
    wheelResultTitle = "Result",
    wheelTapOrSwipe = "Tap center or swipe clockwise",
    editorNewTitle = "New Wheel",
    editorEditTitle = "Edit Wheel",
    editorWheelName = "Wheel Title",
    editorItemPlaceholder = "Option",
    editorAddItem = "Add Option",
    editorSave = "Save",
    editorDeleteWheel = "Delete Wheel",
    editorNeedTwoItems = "At least 2 options required",
    wheelDeleted = "Wheel deleted",
    dieTypeLabel = "Type",
    dieCountLabel = "Count",
    btnRoll = "Roll Dice",
    btnUnlockAll = "Unlock All",
    diceTotalLabel = "Total",
    diceLockedBadge = { c -> "$c locked" },
    diceTapToLockHint = "Tap any die to lock",
    shakeHint = "Shake phone to roll",
    coinCountLabel = "Coins",
    coinPresets = listOf(
        CoinPresetSpec("classic", "Heads / Tails", "Heads", "Tails", "H", "T"),
        CoinPresetSpec("yesno", "Yes / No", "Yes", "No", "Y", "N"),
        CoinPresetSpec("goskip", "Go / Skip", "Go", "Skip", "GO", "NO")
    ),
    coinTapToFlipHint = "Tap coin or shake",
    coinResultTitle = "Result",
    coinSessionStats = { h, t -> "Heads $h · Tails $t" },
    coinResetStats = "Reset",
    btnFlipCoin = "Flip Coin",
    historyTitle = "History",
    historyAll = "All",
    historyWheel = "Wheel",
    historyDice = "Dice",
    historyCoin = "Coin",
    historyClear = "Clear",
    historyCleared = "History cleared",
    historyDeleted = "Record removed",
    historyEmptyTitle = "No decisions yet",
    btnUndo = "Undo",
    sectionInteraction = "Interaction & Haptics",
    settingHaptics = "Linear Motor Haptics",
    settingShakeToRoll = "Shake to Roll / Flip",
    settingNoRepeat = "Eliminate After Pick",
    sectionAppearance = "Appearance",
    settingThemeMode = "Dark Mode",
    settingColorSeed = "Color Seed",
    settingDynamicColor = "Material You",
    settingOled = "AMOLED Black",
    settingLanguage = "Language",
    sectionData = "Data",
    settingClearHistory = "Clear History",
    historyCountUnit = { c -> "$c items" },
    settingResetDefaults = "Restore Default Wheels",
    resetDefaultsDone = "Default wheels restored",
    settingVersion = "Version"
)
