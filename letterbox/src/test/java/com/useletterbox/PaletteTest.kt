package com.useletterbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteTest {
    private val config = ChatConfig.from(configJson())
    private val white = 0xFFFFFFFF.toInt()
    private val ink = 0xFF17181A.toInt()

    @Test
    fun textReadsOnTheColorUnderIt() {
        assertEquals(white, Palette.readable(Palette.hex("#0f766e")!!))
        assertEquals(ink, Palette.readable(Palette.hex("#fde047")!!))
        assertEquals(white, Palette.readable(Palette.hex("#2231dd")!!))
    }

    @Test
    fun readsColorsWithOrWithoutTheHash() {
        assertEquals(0xFF0F766E.toInt(), Palette.hex("0f766e"))
        assertNull(Palette.hex("#fff"))
        assertNull(Palette.hex("nope"))
    }

    @Test
    fun theLookFollowsSettingsThenTheApp() {
        val none = LetterboxTheme()
        assertEquals(Palette.hex("#0f766e"), Palette.brand(config, none, dark = false))
        assertEquals(Palette.hex("#fde047"), Palette.brand(config, none, dark = true))
        assertEquals(ink, Palette.onBrand(config, none, dark = true, brand = Palette.hex("#fde047")!!))
        assertFalse(Palette.grouped(config, none))
        // Settings says dark.
        assertTrue(Palette.dark(config, none, systemDark = false))

        val app = LetterboxTheme(
            accentColor = 0xFFD44F24.toInt(),
            accentColorDark = 0xFFFF946B.toInt(),
            bubbles = LetterboxTheme.Bubbles.Grouped,
            appearance = LetterboxTheme.Appearance.System,
        )
        assertEquals(0xFFD44F24.toInt(), Palette.brand(config, app, dark = false))
        assertEquals(0xFFFF946B.toInt(), Palette.brand(config, app, dark = true))
        assertEquals(ink, Palette.onBrand(config, app, dark = true, brand = 0xFFFF946B.toInt()))
        assertEquals(white, Palette.onBrand(config, app, dark = false, brand = 0xFFD44F24.toInt()))
        assertTrue(Palette.grouped(config, app))
        assertFalse(Palette.dark(config, app, systemDark = false))
    }

    @Test
    fun theAppsTextColorWins() {
        val app = LetterboxTheme(accentColor = 0xFFFDE047.toInt(), onAccentColor = 0xFF000000.toInt())
        assertEquals(0xFF000000.toInt(), Palette.onBrand(config, app, dark = false, brand = 0xFFFDE047.toInt()))
    }
}
