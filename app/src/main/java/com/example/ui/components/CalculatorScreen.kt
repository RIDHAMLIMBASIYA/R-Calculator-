package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.math.cos
import kotlin.math.sin

// Background sakura structural petal
data class BackgroundSakura(
    val id: String = UUID.randomUUID().toString(),
    var xPercent: Float,
    var yPercent: Float,
    val speed: Float,
    val size: Float,
    var angle: Float,
    val rotationSpeed: Float,
    val waveAmplitude: Float,
    val waveFreq: Float
)

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val particleState = remember { ParticleState() }
    val expression by viewModel.expression.collectAsState()
    val result by viewModel.result.collectAsState()
    val shakeOffset by viewModel.shakeOffset.collectAsState()
    val slashActive by viewModel.slashActive.collectAsState()
    val activeIndicator by viewModel.activeIndicator.collectAsState()

    val isTestEnvironment = remember {
        try {
            Class.forName("org.robolectric.RobolectricTestRunner") != null
        } catch (e: Exception) {
            false
        }
    }

    // Screen Slash swipe animation state
    val infiniteTransition = rememberInfiniteTransition(label = "GlitchLoop")
    val gridOscillation = if (isTestEnvironment) {
        0f
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 100f,
            animationSpec = infiniteRepeatable(
                animation = tween(2500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "GridScroll"
        ).value
    }

    // Proc-generate Sakura drift background petals
    val sakuraPetals = remember {
        mutableStateListOf<BackgroundSakura>().apply {
            repeat(15) {
                add(
                    BackgroundSakura(
                        xPercent = kotlin.random.Random.nextFloat(),
                        yPercent = kotlin.random.Random.nextFloat(),
                        speed = kotlin.random.Random.nextFloat() * 0.002f + 0.001f,
                        size = kotlin.random.Random.nextFloat() * 15f + 10f,
                        angle = kotlin.random.Random.nextFloat() * 360f,
                        rotationSpeed = kotlin.random.Random.nextFloat() * 0.8f - 0.4f,
                        waveAmplitude = kotlin.random.Random.nextFloat() * 0.03f + 0.01f,
                        waveFreq = kotlin.random.Random.nextFloat() * 2f + 1f
                    )
                )
            }
        }
    }

    // Tick Sakura petals movement inside composition clock
    LaunchedEffect(Unit) {
        if (isTestEnvironment) return@LaunchedEffect
        while (true) {
            withFrameNanos { frameTime ->
                val timeSec = frameTime / 1_000_000_000f
                sakuraPetals.forEach { p ->
                    p.yPercent += p.speed
                    p.angle += p.rotationSpeed
                    // Horizontal wavy sway
                    p.xPercent += (p.waveAmplitude * sin(timeSec * p.waveFreq) * 0.01f).toFloat()

                    // Recycling mechanics (wrap around)
                    if (p.yPercent > 1.05f) {
                        p.yPercent = -0.05f
                        p.xPercent = kotlin.random.Random.nextFloat()
                    }
                    if (p.xPercent < -0.05f) {
                        p.xPercent = 1.05f
                    } else if (p.xPercent > 1.05f) {
                        p.xPercent = -0.05f
                    }
                }
            }
            delay(16) // ~60fps target
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CyberDarkPurple,
                        Color(0xFF140228),
                        CyberDarkPurple
                    )
                )
            )
    ) {
        // 1. Cyber Grid background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Neon cyan background glow points
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CyberPurple.copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(width * 0.5f, height * 0.4f),
                    radius = width * 1.2f
                )
            )

            // Horizontal grid lines drawing
            val spacing = 80f
            val yOffset = gridOscillation % spacing
            
            var y = yOffset
            while (y < height) {
                drawLine(
                    color = CyberPurple.copy(alpha = 0.08f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 2f
                )
                y += spacing
            }

            // Vertical perspective layout grids
            val cols = 8
            val startXInc = width / cols
            for (i in 0..cols) {
                drawLine(
                    color = CyberPurple.copy(alpha = 0.08f),
                    start = Offset(i * startXInc, 0f),
                    end = Offset(i * startXInc, height),
                    strokeWidth = 2f
                )
            }
        }

        // 2. Sakura background drift drawing
        Canvas(modifier = Modifier.fillMaxSize()) {
            sakuraPetals.forEach { p ->
                val x = p.xPercent * size.width
                val y = p.yPercent * size.height
                val lifeAlpha = 0.45f // soft opacity to clear numbers on top

                withTransform({
                    translate(x, y)
                    rotate(p.angle)
                }) {
                    val path = Path().apply {
                        val sizeVal = p.size
                        moveTo(0f, -sizeVal)
                        cubicTo(-sizeVal * 0.8f, -sizeVal * 0.8f, -sizeVal * 0.6f, sizeVal * 0.2f, 0f, sizeVal)
                        cubicTo(sizeVal * 0.6f, sizeVal * 0.2f, sizeVal * 0.8f, -sizeVal * 0.8f, 0f, -sizeVal)
                        moveTo(0f, -sizeVal)
                        lineTo(0f, -sizeVal * 0.6f)
                    }
                    drawPath(
                        path = path,
                        color = SakuraPink.copy(alpha = lifeAlpha)
                    )
                }
            }
        }

        // Main layout containing Display (Top) & Buttons Grid (Bottom)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            
            // Header with App Title & Decal Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "GEN-I CALC",
                        color = CyberCyan,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "COGNITIVE MODULE // 01",
                        color = CyberPink.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }

                // Mecha State Indicators
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (expression.isNotEmpty()) NeonGreen else CyberCyan)
                    )
                    Text(
                        text = activeIndicator,
                        color = if (activeIndicator.contains("ERR") || activeIndicator.contains("REJECT")) CyberPink else CyberYellow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // 3. Calculator Display Panel (styled with custom anime aesthetic and screen shaking)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .graphicsLayer(translationX = shakeOffset) // Implements violent screen shake
                    .border(
                        width = 2.dp,
                        brush = Brush.horizontalGradient(listOf(CyberPink, CyberCyan)),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .background(CyberPanelBg, shape = RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                // Background mecha decals
                Text(
                    text = "[ BUFFER RECEPTACLE ACTIVE ]",
                    color = CyberCyan.copy(alpha = 0.15f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.align(Alignment.TopStart)
                )
                
                Text(
                    text = "MEM_0xFF",
                    color = CyberPink.copy(alpha = 0.15f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.align(Alignment.TopEnd)
                )

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.End
                ) {
                    // Running expression (Clear and highly legible)
                    Text(
                        text = expression.ifEmpty { "READY_STB" },
                        color = if (expression.isEmpty()) CyberTextOnDark.copy(alpha = 0.35f) else CyberCyan,
                        fontSize = 24.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().testTag("expression_display")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Evaluated result (Gigantic clear legible digits on high contrast layout)
                    Text(
                        text = result,
                        color = if (result.contains("SYS") || result.contains("REJ")) CyberPink else CyberYellow,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.fillMaxWidth().testTag("result_display")
                    )
                }

                // Decorative laser outline on bottom frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.40f)
                        .height(3.dp)
                        .background(CyberCyan)
                        .align(Alignment.BottomEnd)
                )

                // 2D Anime Sword slash overlay wave
                if (slashActive) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = Path().apply {
                            moveTo(0f, size.height)
                            lineTo(size.width, 0f)
                        }
                        // Draw glowing slash line
                        drawPath(
                            path = path,
                            color = Color.White,
                            style = Stroke(width = 16f)
                        )
                        drawPath(
                            path = path,
                            color = CyberCyan.copy(alpha = 0.5f),
                            style = Stroke(width = 32f)
                        )
                        drawPath(
                            path = path,
                            color = CyberPink.copy(alpha = 0.3f),
                            style = Stroke(width = 54f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            // 4. Buttons layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 15.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Grid of anime buttons, standard arithmetic layout but augmented
                val keys = listOf(
                    listOf("sin", "cos", "tan", "sqrt", "x²"),
                    listOf("(", ")", "%", "⌫", "C"),
                    listOf("7", "8", "9", "÷", "^"),
                    listOf("4", "5", "6", "×", "-"),
                    listOf("1", "2", "3", "+", "="),
                    listOf("0", ".", "REPLY")
                )

                keys.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.0f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { char ->
                            // Custom sizing weight
                            val weight = when (char) {
                                "0" -> 1.5f
                                "REPLY" -> 1.5f
                                else -> 1.0f
                            }
                            AnimeCalcButton(
                                label = char,
                                particleState = particleState,
                                modifier = Modifier
                                    .weight(weight)
                                    .fillMaxHeight(),
                                onSelect = {
                                    if (char == "REPLY") {
                                        // Feeds the last calculated result back as current expression input
                                        viewModel.onKeyPress(viewModel.result.value)
                                    } else {
                                        viewModel.onKeyPress(char)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // 5. Dynamic Interactive Canvas Overlay (Particle spark systems rendered on top)
        ParticlesCanvas(
            state = particleState,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AnimeCalcButton(
    label: String,
    particleState: ParticleState,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit
) {
    var buttonPos by remember { mutableStateOf(Offset.Zero) }
    var buttonScale by remember { mutableStateOf(1f) }

    // Bouncy spring animation replicating crisp mecha keyboard recoil
    val animScale by animateFloatAsState(
        targetValue = buttonScale,
        animationSpec = spring(
            dampingRatio = 0.35f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ButtonRecoil"
    )

    val isOperator = label in listOf("÷", "×", "-", "+", "=", "^")
    val isFunction = label in listOf("sin", "cos", "tan", "sqrt", "x²")
    val isAction = label in listOf("C", "⌫", "%", "REPLY")

    // Dynamic color coding
    val colorAccent = when {
        label == "=" -> CyberYellow
        isOperator -> CyberCyan
        isAction -> CyberPink
        isFunction -> SakuraPink
        else -> CyberTextOnDark
    }

    val buttonBg = when {
        label == "=" -> Brush.linearGradient(listOf(CyberYellow, CyberOrange))
        isOperator -> Brush.verticalGradient(listOf(Color(0x3D00F0FF), Color(0x1F00557F)))
        isAction -> Brush.verticalGradient(listOf(Color(0x3DFF2E93), Color(0x1F5C0227)))
        isFunction -> Brush.verticalGradient(listOf(Color(0x2BFFFFA5), Color(0x12224A32)))
        else -> Brush.verticalGradient(listOf(Color(0x3D8B26FA), Color(0x161C0D30)))
    }

    val fontFam = FontFamily.Monospace

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                buttonPos = coords.positionInRoot()
            }
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (label == "=") 2.dp else 1.dp,
                color = colorAccent.copy(alpha = if (label == "=") 1f else 0.5f),
                shape = RoundedCornerShape(12.dp)
            )
            .background(buttonBg)
            // Combined interactive click interceptor allowing coordinates binding
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        buttonScale = 0.85f
                        tryAwaitRelease()
                        buttonScale = 1f
                    },
                    onTap = { offset ->
                        // Emit floating anime sparkles from exact finger target coordinate
                        val globX = buttonPos.x + offset.x
                        val globY = buttonPos.y + offset.y
                        
                        val preset = when {
                            isAction -> ParticleType.RING
                            isOperator -> ParticleType.SPARK
                            else -> ParticleType.STAR
                        }
                        
                        particleState.spawnParticles(globX, globY, preset)
                        onSelect()
                    }
                )
            }
            .graphicsLayer(scaleX = animScale, scaleY = animScale)
            .testTag("btn_$label"),
        contentAlignment = Alignment.Center
    ) {
        // Backlighting background pulse layout
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    if (label == "=") {
                        drawCircle(
                            color = CyberOrange,
                            radius = size.width * 0.45f,
                            alpha = 0.15f
                        )
                    }
                }
        )

        // Button label or icon display
        if (label == "⌫") {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Backspace",
                tint = colorAccent,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text(
                text = label,
                color = if (label == "=") Color.Black else colorAccent,
                fontSize = if (label.length > 3) 12.sp else 18.sp,
                fontFamily = fontFam,
                fontWeight = if (isOperator || label == "=") FontWeight.Black else FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(2.dp)
            )
        }
    }
}
