package com.maheswara660.calcora.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.maheswara660.calcora.ui.theme.ThemeConfig

object Config {
    var theme by mutableStateOf(ThemeConfig.SYSTEM)
    var accentColorIndex by mutableIntStateOf(-1) // -1 for dynamic
    var groupingSeparatorSymbol by mutableStateOf(",")
    var decimalSeparatorSymbol by mutableStateOf(".")
    var numberPrecision by mutableIntStateOf(10)
    var isDegreeMode by mutableStateOf(true)
    var enableButtonSounds by mutableStateOf(false)
}
