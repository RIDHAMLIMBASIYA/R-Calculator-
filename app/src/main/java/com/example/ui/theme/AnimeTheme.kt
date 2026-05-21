package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.ui.components.ParticleType

enum class CalculatorAnimeTheme(
    val idName: String,
    val primaryColor: Color,
    val accentColor: Color,
    val warningColor: Color,
    val backgroundColor: Color,
    val shadowColor: Color,
    val panelBgColor: Color,
    val textOnDarkColor: Color,
    val particleType: ParticleType,
    val statusText: String,
    val buttonNeonBorder: Boolean = true
) {
    NEON_CYBERPUNK(
        idName = "CYBERPUNK",
        primaryColor = CyberPink,
        accentColor = CyberCyan,
        warningColor = CyberYellow,
        backgroundColor = CyberDarkPurple,
        shadowColor = CyberPurple,
        panelBgColor = CyberPanelBg,
        textOnDarkColor = CyberTextOnDark,
        particleType = ParticleType.SAKURA,
        statusText = "COGNITIVE MODULE"
    ),
    SUPER_SAIYAN(
        idName = "GOLDEN SAIYAN",
        primaryColor = Color(0xFFFFD700), // Glowing Gold
        accentColor = Color(0xFFFF7A00), // Flaming Orange-red
        warningColor = Color(0xFFFFFF33), // Golden Aura Sparks
        backgroundColor = Color(0xFF140C00), // Warm Solar Amber-Black
        shadowColor = Color(0xFFFF9E00), // Gold shadow
        panelBgColor = Color(0x7E2E1900), // Translucent Amber Card
        textOnDarkColor = Color(0xFFFFF7E6),
        particleType = ParticleType.STAR,
        statusText = "AURA POWER // OVER 9000"
    ),
    VAMPIRE_CRIMSON(
        idName = "CRIMSON VAMP",
        primaryColor = Color(0xFFFF0D3E), // Vampire Blood Red
        accentColor = Color(0xFF9000A8), // Demonic Purple
        warningColor = Color(0xFFFF3377), // Acidic pink sparks
        backgroundColor = Color(0xFF0F0005), // Abyssal Red-Black
        shadowColor = Color(0xFF4C0012), // Deep crimson shadow
        panelBgColor = Color(0x9E25000A), // Shadowy Blood Panel
        textOnDarkColor = Color(0xFFFFE0E5),
        particleType = ParticleType.RING,
        statusText = "BLOOD FORCE RECEPTOR"
    ),
    KAWAII_MAGICAL(
        idName = "MAGICAL GIRL",
        primaryColor = Color(0xFFFFA8CD), // Lovely Pastel Sakura Pink
        accentColor = Color(0xFF8CE1FF), // Soft Sky Blue
        warningColor = Color(0xFFFFEB60), // Golden Twinkly Stars
        backgroundColor = Color(0xFF110826), // Celestial Violet Starry Night
        shadowColor = Color(0xFFD48EFF), // Magic Lavender shadow
        panelBgColor = Color(0x8C1E0A40), // Transparent Pastel Night Panel
        textOnDarkColor = Color(0xFFFEE6FF),
        particleType = ParticleType.SPARK,
        statusText = "LOVE SPELL REPLICATOR"
    )
}
