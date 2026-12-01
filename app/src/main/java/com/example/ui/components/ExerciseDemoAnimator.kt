package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.ExerciseEntity
import com.example.data.model.MuscleGroup
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MovementAnimationType {
    BENCH_PRESS,
    CHEST_FLY,
    PUSH_UP_DIP,
    OVERHEAD_PRESS,
    LATERAL_RAISE,
    PULL_UP,
    ROW,
    DEADLIFT,
    SQUAT,
    LUNGE_SPLIT,
    HIP_THRUST,
    LEG_CURL_EXT,
    BICEP_CURL,
    TRICEP_EXT,
    PLANK_HOLD,
    CALF_RAISE,
    HANGING_LEG_RAISE
}

data class ExerciseVisualProfile(
    @DrawableRes val imageRes: Int,
    val animationType: MovementAnimationType,
    val isTimedHold: Boolean,
    val tempo: String,
    val breathingCue: String,
    val setupCue: String,
    val executionCue: String,
    val mistakeToAvoid: String
)

object ExerciseVisualCatalog {

    fun profileFor(exercise: ExerciseEntity): ExerciseVisualProfile {
        val n = exercise.name.lowercase()
        val primary = exercise.primaryMuscleGroup()

        val imageRes = when (primary) {
            MuscleGroup.CHEST, MuscleGroup.SHOULDERS -> R.drawable.img_ex_upper_push_1796099776036
            MuscleGroup.BACK -> R.drawable.img_ex_upper_pull_1796099776606
            MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.CALVES ->
                R.drawable.img_ex_lower_legs_1796099778236
            MuscleGroup.CORE, MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.FOREARMS ->
                R.drawable.img_ex_core_arms_1796099778396
        }

        val animType = when {
            "plank" in n || "rollout" in n -> MovementAnimationType.PLANK_HOLD
            "hanging" in n || "leg raise" in n -> MovementAnimationType.HANGING_LEG_RAISE
            "dead hang" in n || "pull-up" in n || "pulldown" in n -> MovementAnimationType.PULL_UP
            "deadlift" in n || "rdl" in n -> MovementAnimationType.DEADLIFT
            "squat" in n || "leg press" in n -> MovementAnimationType.SQUAT
            "lunge" in n || "split squat" in n -> MovementAnimationType.LUNGE_SPLIT
            "hip thrust" in n || "kickback" in n -> MovementAnimationType.HIP_THRUST
            "leg curl" in n || "leg extension" in n || "nordic" in n -> MovementAnimationType.LEG_CURL_EXT
            "calf" in n -> MovementAnimationType.CALF_RAISE
            "fly" in n || "pec deck" in n -> MovementAnimationType.CHEST_FLY
            "push-up" in n || "dip" in n -> MovementAnimationType.PUSH_UP_DIP
            "bench" in n || "incline" in n || "decline" in n -> MovementAnimationType.BENCH_PRESS
            "lateral raise" in n || "face pull" in n || "rear delt" in n -> MovementAnimationType.LATERAL_RAISE
            "overhead" in n || "shoulder press" in n || "arnold" in n -> MovementAnimationType.OVERHEAD_PRESS
            "row" in n || "farmer" in n -> MovementAnimationType.ROW
            "pushdown" in n || "skullcrusher" in n || "extension" in n -> MovementAnimationType.TRICEP_EXT
            "curl" in n || "wrist" in n -> MovementAnimationType.BICEP_CURL
            "crunch" in n || "woodchopper" in n -> MovementAnimationType.HANGING_LEG_RAISE
            else -> when (primary) {
                MuscleGroup.CHEST -> MovementAnimationType.BENCH_PRESS
                MuscleGroup.BACK -> MovementAnimationType.ROW
                MuscleGroup.SHOULDERS -> MovementAnimationType.OVERHEAD_PRESS
                MuscleGroup.BICEPS, MuscleGroup.FOREARMS -> MovementAnimationType.BICEP_CURL
                MuscleGroup.TRICEPS -> MovementAnimationType.TRICEP_EXT
                MuscleGroup.CORE -> MovementAnimationType.PLANK_HOLD
                MuscleGroup.QUADS -> MovementAnimationType.SQUAT
                MuscleGroup.HAMSTRINGS -> MovementAnimationType.DEADLIFT
                MuscleGroup.GLUTES -> MovementAnimationType.HIP_THRUST
                MuscleGroup.CALVES -> MovementAnimationType.CALF_RAISE
            }
        }

        val isTimed = "plank" in n || "hang" in n || "farmer" in n || "hold" in n

        return when (animType) {
            MovementAnimationType.PLANK_HOLD -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = true,
                tempo = "Isometric Hold",
                breathingCue = "Steady diaphragmatic breaths while maintaining abdominal tension",
                setupCue = "Stack elbows directly beneath shoulders, squeeze glutes, and brace abs.",
                executionCue = "Maintain a rigid straight line from heels through hips to crown of head.",
                mistakeToAvoid = "Avoid letting the lower back sag or hiking the hips above shoulder line."
            )
            MovementAnimationType.BENCH_PRESS -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "3-1-1-0",
                breathingCue = "Inhale on controlled descent, exhale powerfully during press",
                setupCue = "Plant feet flat, retract shoulder blades into the bench, grip slightly wider than shoulders.",
                executionCue = "Lower with elbows at ~45° to mid-chest, pause briefly, drive smoothly to lockout.",
                mistakeToAvoid = "Avoid bouncing the load off the chest or flaring elbows out to 90°."
            )
            MovementAnimationType.CHEST_FLY -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "3-1-1-1",
                breathingCue = "Inhale as arms open wide, exhale squeezing across midline",
                setupCue = "Lock a slight 15° bend into your elbows and keep chest proud.",
                executionCue = "Sweep arms in a wide hugging arc until pecs fully contract at center.",
                mistakeToAvoid = "Do not turn the fly into a press by bending elbows excessively."
            )
            MovementAnimationType.PUSH_UP_DIP -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "2-1-1-0",
                breathingCue = "Inhale lowering smoothly, exhale pushing through full lockout",
                setupCue = "Pack shoulders down away from ears and tighten core and glutes.",
                executionCue = "Descend with full control until chest/shoulders reach deep stretch, then press up.",
                mistakeToAvoid = "Avoid shrugging shoulders upward or cutting bottom range of motion short."
            )
            MovementAnimationType.OVERHEAD_PRESS -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "2-0-1-1",
                breathingCue = "Brace core with deep inhale, exhale pressing vertically overhead",
                setupCue = "Stack wrists directly over elbows, squeeze glutes to lock ribcage down.",
                executionCue = "Press straight upward past chin and lock biceps beside ears.",
                mistakeToAvoid = "Avoid leaning far backward and hyperextending the lumbar spine."
            )
            MovementAnimationType.LATERAL_RAISE -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "2-1-1-1",
                breathingCue = "Exhale raising arms out to sides, inhale lowering with control",
                setupCue = "Stand tall with slight forward torso lean and soft elbows.",
                executionCue = "Lead with elbows out in the scapular plane to shoulder height, pause, lower slowly.",
                mistakeToAvoid = "Avoid swinging torso momentum or shrugging upper traps."
            )
            MovementAnimationType.PULL_UP -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = isTimed,
                tempo = if (isTimed) "Isometric Hang" else "2-1-1-1",
                breathingCue = "Exhale driving elbows down toward ribs, inhale on full stretch",
                setupCue = "Start from active shoulder depression with full grip width control.",
                executionCue = if (isTimed) "Hold active grip with depressed scapulae and steady breathing."
                else "Pull chest toward bar by driving elbows down and back, lower all the way down.",
                mistakeToAvoid = "Avoid kipping legs or stopping halfway down on the eccentric."
            )
            MovementAnimationType.ROW -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = isTimed,
                tempo = if (isTimed) "Timed Carry" else "2-1-1-1",
                breathingCue = "Exhale pulling elbows back, inhale extending lats forward",
                setupCue = "Hinge firmly with neutral spine and brace abs before initiating pull.",
                executionCue = "Row smoothly toward lower ribs/hips while squeezing shoulder blades together.",
                mistakeToAvoid = "Avoid rounding the lower back or jerking with momentum."
            )
            MovementAnimationType.DEADLIFT -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "3-1-1-0",
                breathingCue = "Deep diaphragmatic brace before lift, exhale at top lockout",
                setupCue = "Keep bar close over mid-foot, lats engaged like squeezing oranges in armpits.",
                executionCue = "Push floor away with legs, drive hips forward cleanly to tall standing lockout.",
                mistakeToAvoid = "Never let the bar drift away from shins or round the lumbar spine."
            )
            MovementAnimationType.SQUAT -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "3-1-1-0",
                breathingCue = "Brace deeply before descent, exhale driving past sticking point",
                setupCue = "Root whole foot (tripod pressure), chest proud, brace 360° around torso.",
                executionCue = "Track knees over toes to full controlled depth, drive evenly through mid-foot.",
                mistakeToAvoid = "Avoid knees collapsing inward or heels lifting off the floor."
            )
            MovementAnimationType.LUNGE_SPLIT -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "3-0-1-0",
                breathingCue = "Inhale dropping back knee vertically, exhale driving up",
                setupCue = "Square hips forward with balanced weight over front mid-foot.",
                executionCue = "Lower vertically until front thigh is parallel, push smoothly through front leg.",
                mistakeToAvoid = "Avoid bouncing off the back knee or letting the front knee cave inward."
            )
            MovementAnimationType.HIP_THRUST -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "2-1-1-2",
                breathingCue = "Exhale driving hips up, squeeze glutes 1–2s at peak lockout",
                setupCue = "Position upper back solidly across bench edge, shins vertical at top.",
                executionCue = "Keep chin tucked and ribs down while extending hips to full horizontal line.",
                mistakeToAvoid = "Avoid overarching lower back at the top instead of tilting pelvis."
            )
            MovementAnimationType.LEG_CURL_EXT -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "3-1-1-1",
                breathingCue = "Exhale through peak contraction, inhale on slow 3-second return",
                setupCue = "Align knee joint directly with machine pivot axis and lock pad snugly.",
                executionCue = "Move cleanly through full joint range with a 1-second pause at peak tension.",
                mistakeToAvoid = "Avoid lifting hips off the seat or letting the weight stack slam."
            )
            MovementAnimationType.BICEP_CURL -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "3-1-1-1",
                breathingCue = "Exhale curling upward, inhale lowering with full arm extension",
                setupCue = "Pin upper arms quietly along torso with wrists neutral.",
                executionCue = "Curl cleanly by flexing only at the elbow, squeeze hard at top, lower slowly.",
                mistakeToAvoid = "Avoid swinging hips backward to launch the weight up."
            )
            MovementAnimationType.TRICEP_EXT -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "3-0-1-1",
                breathingCue = "Exhale locking elbows straight, inhale controlling the stretch",
                setupCue = "Keep upper arms fixed in place and shoulders depressed.",
                executionCue = "Extend elbows fully through peak triceps contraction, pause, return smoothly.",
                mistakeToAvoid = "Avoid flaring elbows wide or letting upper arms drift forward."
            )
            MovementAnimationType.CALF_RAISE -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "2-2-1-1",
                breathingCue = "Exhale rising onto big toes, inhale during 2s bottom stretch",
                setupCue = "Place balls of feet securely on edge with knees aligned.",
                executionCue = "Pause 2 seconds in the deep stretched bottom, rise fully onto toes and squeeze.",
                mistakeToAvoid = "Avoid bouncing rapidly off the Achilles tendon without pausing."
            )
            MovementAnimationType.HANGING_LEG_RAISE -> ExerciseVisualProfile(
                imageRes = imageRes,
                animationType = animType,
                isTimedHold = false,
                tempo = "2-1-1-1",
                breathingCue = "Exhale curling pelvis upward, inhale lowering without swinging",
                setupCue = "Stabilize torso and actively engage lats and abs before lifting legs.",
                executionCue = "Curl hips and pelvis upward smoothly rather than merely swinging legs.",
                mistakeToAvoid = "Avoid using momentum swing from the shoulders or lower back."
            )
        }
    }
}

@Composable
fun ExerciseThumbnailPreview(
    exercise: ExerciseEntity,
    onClick: () -> Unit,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val profile = remember(exercise.id, exercise.name, exercise.primaryMuscle) {
        ExerciseVisualCatalog.profileFor(exercise)
    }
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .testTag("exercise_thumb_${exercise.id}")
    ) {
        Image(
            painter = painterResource(id = profile.imageRes),
            contentDescription = "${exercise.name} technique illustration",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                    )
                )
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .size(20.dp),
            shape = CircleShape,
            color = primary.copy(alpha = 0.92f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "View form animation",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
fun ExerciseAnimationCanvas(
    animationType: MovementAnimationType,
    isPlaying: Boolean,
    slowMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val figureColor = MaterialTheme.colorScheme.onSurface
    val gearColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    val cycleDuration = if (slowMotion) 4600 else 2400
    val infiniteTransition = rememberInfiniteTransition(label = "exercise_motion")
    val animatedPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rep_cycle"
    )

    val phase = if (isPlaying) animatedPhase else 0.5f
    // Smooth sinusoidal rep curve: 0 -> 1 -> 0
    val t = (0.5f - 0.5f * cos(phase * 2.0 * PI)).toFloat()

    val phaseLabel = when {
        animationType == MovementAnimationType.PLANK_HOLD ->
            if (phase < 0.5f) "BRACE CORE • INHALE STEADY" else "SQUEEZE GLUTES • EXHALE CONTROLLED"
        phase < 0.42f -> "ECCENTRIC • CONTROLLED LOWER"
        phase < 0.56f -> "PEAK STRETCH / TENSION PAUSE"
        else -> "CONCENTRIC • POWERFUL DRIVE"
    }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Subtle gym studio grid lines & floor
                drawLine(
                    color = gridColor,
                    start = Offset(w * 0.08f, h * 0.86f),
                    end = Offset(w * 0.92f, h * 0.86f),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.5f),
                        radius = w * 0.44f
                    ),
                    radius = w * 0.44f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )

                when (animationType) {
                    MovementAnimationType.BENCH_PRESS ->
                        drawBenchPressAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.CHEST_FLY ->
                        drawChestFlyAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.PUSH_UP_DIP ->
                        drawPushUpAnim(t, figureColor, primary, secondary)
                    MovementAnimationType.OVERHEAD_PRESS ->
                        drawOverheadPressAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.LATERAL_RAISE ->
                        drawLateralRaiseAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.PULL_UP ->
                        drawPullUpAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.ROW ->
                        drawRowAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.DEADLIFT ->
                        drawDeadliftAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.SQUAT ->
                        drawSquatAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.LUNGE_SPLIT ->
                        drawLungeAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.HIP_THRUST ->
                        drawHipThrustAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.LEG_CURL_EXT ->
                        drawLegCurlExtAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.BICEP_CURL ->
                        drawBicepCurlAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.TRICEP_EXT ->
                        drawTricepExtAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.PLANK_HOLD ->
                        drawPlankHoldAnim(phase, figureColor, primary, secondary)
                    MovementAnimationType.CALF_RAISE ->
                        drawCalfRaiseAnim(t, figureColor, primary, secondary, gearColor)
                    MovementAnimationType.HANGING_LEG_RAISE ->
                        drawHangingLegRaiseAnim(t, figureColor, primary, secondary, gearColor)
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp),
                shape = MaterialTheme.shapes.extraSmall,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, primary.copy(alpha = 0.5f))
            ) {
                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// --- Biomechanical Stick/Athletic Figure Drawing Helpers ---

private fun DrawScope.limb(a: Offset, b: Offset, color: Color, thickness: Float = 10f) {
    drawLine(color = color, start = a, end = b, strokeWidth = thickness, cap = StrokeCap.Round)
}

private fun DrawScope.muscleGlow(center: Offset, radius: Float, color: Color, intensity: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(color.copy(alpha = 0.28f + 0.45f * intensity), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.barbellPlate(center: Offset, gearColor: Color, accent: Color, radius: Float = 14f) {
    drawCircle(gearColor, radius = radius, center = center)
    drawCircle(accent, radius = radius, center = center, style = Stroke(width = 3f))
    drawCircle(Color.Black.copy(alpha = 0.5f), radius = radius * 0.25f, center = center)
}

private fun DrawScope.drawBenchPressAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    // Bench
    limb(Offset(w * 0.22f, h * 0.68f), Offset(w * 0.72f, h * 0.68f), gear, 10f)
    limb(Offset(w * 0.28f, h * 0.68f), Offset(w * 0.28f, h * 0.86f), gear, 7f)
    limb(Offset(w * 0.66f, h * 0.68f), Offset(w * 0.66f, h * 0.86f), gear, 7f)
    // Lying athlete
    val head = Offset(w * 0.28f, h * 0.61f)
    val shoulder = Offset(w * 0.39f, h * 0.63f)
    val hip = Offset(w * 0.64f, h * 0.63f)
    val knee = Offset(w * 0.76f, h * 0.66f)
    val foot = Offset(w * 0.78f, h * 0.85f)
    drawCircle(body, radius = 13f, center = head)
    limb(shoulder, hip, body, 13f)
    limb(hip, knee, body, 11f)
    limb(knee, foot, body, 10f)
    // Animated press path (bar lowers toward chest at t=0, locks out at t=1)
    val handY = h * (0.52f - 0.24f * t)
    val hand = Offset(w * 0.41f, handY)
    val elbow = Offset(w * 0.44f + 10f * (1f - t), h * (0.68f - 0.22f * t))
    muscleGlow(Offset(w * 0.42f, h * 0.60f), 28f, primary, t)
    limb(shoulder, elbow, primary, 9f)
    limb(elbow, hand, body, 9f)
    barbellPlate(hand, gear, secondary, 16f)
}

private fun DrawScope.drawChestFlyAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    // Front overhead bench view
    drawRect(gear.copy(alpha = 0.6f), topLeft = Offset(w * 0.44f, h * 0.46f), size = Size(w * 0.12f, h * 0.38f))
    val head = Offset(w * 0.5f, h * 0.40f)
    val chest = Offset(w * 0.5f, h * 0.56f)
    drawCircle(body, radius = 13f, center = head)
    limb(Offset(w * 0.40f, h * 0.54f), Offset(w * 0.60f, h * 0.54f), body, 13f)
    muscleGlow(chest, 34f, primary, t)
    // Sweeping wide arms converging at center
    val spreadX = w * (0.30f - 0.24f * t)
    val liftY = h * (0.56f - 0.24f * t)
    val lHand = Offset(w * 0.5f - spreadX, liftY)
    val rHand = Offset(w * 0.5f + spreadX, liftY)
    val lElbow = Offset(w * 0.5f - spreadX * 0.65f, h * (0.62f - 0.14f * t))
    val rElbow = Offset(w * 0.5f + spreadX * 0.65f, h * (0.62f - 0.14f * t))
    limb(Offset(w * 0.41f, h * 0.54f), lElbow, primary, 9f)
    limb(lElbow, lHand, body, 9f)
    limb(Offset(w * 0.59f, h * 0.54f), rElbow, primary, 9f)
    limb(rElbow, rHand, body, 9f)
    barbellPlate(lHand, gear, secondary, 10f)
    barbellPlate(rHand, gear, secondary, 10f)
}

private fun DrawScope.drawPushUpAnim(t: Float, body: Color, primary: Color, secondary: Color) {
    val w = size.width; val h = size.height
    val foot = Offset(w * 0.80f, h * 0.84f)
    val hand = Offset(w * 0.28f, h * 0.84f)
    val lift = h * (0.14f * t)
    val shoulder = Offset(w * 0.30f, h * 0.72f - lift)
    val head = Offset(w * 0.21f, h * 0.69f - lift)
    val hip = Offset(w * 0.56f, h * 0.77f - lift * 0.52f)
    val elbow = Offset(w * 0.34f + 12f * (1f - t), h * 0.79f - lift * 0.4f)
    muscleGlow(shoulder, 26f, primary, t)
    drawCircle(body, 12f, head)
    limb(shoulder, hip, body, 12f)
    limb(hip, foot, body, 11f)
    limb(shoulder, elbow, primary, 9f)
    limb(elbow, hand, secondary, 9f)
}

private fun DrawScope.drawOverheadPressAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    val footL = Offset(w * 0.44f, h * 0.85f)
    val footR = Offset(w * 0.56f, h * 0.85f)
    val hip = Offset(w * 0.50f, h * 0.58f)
    val shoulder = Offset(w * 0.50f, h * 0.37f)
    val head = Offset(w * 0.50f, h * 0.28f)
    drawCircle(body, 13f, head)
    limb(shoulder, hip, body, 13f)
    limb(hip, footL, body, 10f)
    limb(hip, footR, body, 10f)
    val barY = h * (0.37f - 0.19f * t)
    val lHand = Offset(w * 0.35f, barY)
    val rHand = Offset(w * 0.65f, barY)
    val lElbow = Offset(w * 0.34f + 6f * t, h * (0.45f - 0.14f * t))
    val rElbow = Offset(w * 0.66f - 6f * t, h * (0.45f - 0.14f * t))
    muscleGlow(Offset(w * 0.42f, h * 0.36f), 22f, primary, t)
    muscleGlow(Offset(w * 0.58f, h * 0.36f), 22f, primary, t)
    limb(Offset(w * 0.44f, h * 0.37f), lElbow, primary, 9f)
    limb(lElbow, lHand, body, 9f)
    limb(Offset(w * 0.56f, h * 0.37f), rElbow, primary, 9f)
    limb(rElbow, rHand, body, 9f)
    limb(Offset(w * 0.25f, barY), Offset(w * 0.75f, barY), gear, 5f)
    barbellPlate(Offset(w * 0.25f, barY), gear, secondary, 12f)
    barbellPlate(Offset(w * 0.75f, barY), gear, secondary, 12f)
}

private fun DrawScope.drawLateralRaiseAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    val hip = Offset(w * 0.50f, h * 0.58f)
    val shoulder = Offset(w * 0.50f, h * 0.36f)
    drawCircle(body, 13f, Offset(w * 0.50f, h * 0.26f))
    limb(shoulder, hip, body, 13f)
    limb(hip, Offset(w * 0.44f, h * 0.85f), body, 10f)
    limb(hip, Offset(w * 0.56f, h * 0.85f), body, 10f)
    val angle = (10f + 78f * t) * (PI / 180.0)
    val armLen = w * 0.24f
    val lShoulder = Offset(w * 0.44f, h * 0.37f)
    val rShoulder = Offset(w * 0.56f, h * 0.37f)
    val lHand = Offset(lShoulder.x - (sin(angle) * armLen).toFloat(), lShoulder.y + (cos(angle) * armLen).toFloat())
    val rHand = Offset(rShoulder.x + (sin(angle) * armLen).toFloat(), rShoulder.y + (cos(angle) * armLen).toFloat())
    muscleGlow(lShoulder, 22f, primary, t)
    muscleGlow(rShoulder, 22f, primary, t)
    limb(lShoulder, lHand, primary, 9f)
    limb(rShoulder, rHand, primary, 9f)
    barbellPlate(lHand, gear, secondary, 9f)
    barbellPlate(rHand, gear, secondary, 9f)
}

private fun DrawScope.drawPullUpAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    val barY = h * 0.20f
    limb(Offset(w * 0.24f, barY), Offset(w * 0.76f, barY), gear, 7f)
    val lift = h * 0.16f * t
    val head = Offset(w * 0.50f, h * 0.37f - lift)
    val shoulder = Offset(w * 0.50f, h * 0.46f - lift)
    val hip = Offset(w * 0.50f, h * 0.66f - lift)
    val lHand = Offset(w * 0.35f, barY)
    val rHand = Offset(w * 0.65f, barY)
    val lElbow = Offset(w * 0.33f - 14f * t, h * 0.34f - lift * 0.4f)
    val rElbow = Offset(w * 0.67f + 14f * t, h * 0.34f - lift * 0.4f)
    muscleGlow(Offset(w * 0.50f, h * 0.51f - lift), 30f, primary, t)
    drawCircle(body, 12f, head)
    limb(shoulder, hip, primary, 13f)
    limb(hip, Offset(w * 0.46f, h * 0.84f - lift), body, 10f)
    limb(hip, Offset(w * 0.54f, h * 0.84f - lift), body, 10f)
    limb(Offset(w * 0.44f, shoulder.y), lElbow, secondary, 9f)
    limb(lElbow, lHand, body, 8f)
    limb(Offset(w * 0.56f, shoulder.y), rElbow, secondary, 9f)
    limb(rElbow, rHand, body, 8f)
}

private fun DrawScope.drawRowAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    val foot = Offset(w * 0.54f, h * 0.85f)
    val knee = Offset(w * 0.50f, h * 0.67f)
    val hip = Offset(w * 0.58f, h * 0.50f)
    val shoulder = Offset(w * 0.38f, h * 0.42f)
    val head = Offset(w * 0.30f, h * 0.37f)
    val hand = Offset(w * (0.38f + 0.08f * t), h * (0.72f - 0.20f * t))
    val elbow = Offset(w * (0.40f + 0.14f * t), h * (0.56f - 0.18f * t))
    muscleGlow(Offset(w * 0.46f, h * 0.45f), 28f, primary, t)
    drawCircle(body, 12f, head)
    limb(shoulder, hip, primary, 13f)
    limb(hip, knee, body, 11f)
    limb(knee, foot, body, 10f)
    limb(shoulder, elbow, secondary, 9f)
    limb(elbow, hand, body, 9f)
    barbellPlate(hand, gear, secondary, 15f)
}

private fun DrawScope.drawDeadliftAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    val foot = Offset(w * 0.50f, h * 0.85f)
    val knee = Offset(w * (0.45f + 0.05f * t), h * (0.69f - 0.02f * t))
    val hip = Offset(w * (0.62f - 0.11f * t), h * (0.58f - 0.05f * t))
    val shoulder = Offset(w * (0.43f + 0.07f * t), h * (0.46f - 0.14f * t))
    val head = Offset(shoulder.x - 14f * (1f - t), shoulder.y - 20f)
    val barPos = Offset(w * 0.45f, h * (0.78f - 0.22f * t))
    muscleGlow(hip, 28f, primary, t)
    drawCircle(body, 12f, head)
    limb(shoulder, hip, primary, 13f)
    limb(hip, knee, body, 11f)
    limb(knee, foot, body, 10f)
    limb(shoulder, barPos, body, 9f)
    barbellPlate(barPos, gear, secondary, 17f)
}

private fun DrawScope.drawSquatAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    // t=0 standing tall, t=1 deep squat bottom
    val foot = Offset(w * 0.50f, h * 0.85f)
    val knee = Offset(w * (0.49f - 0.10f * t), h * (0.67f + 0.03f * t))
    val hip = Offset(w * (0.51f + 0.11f * t), h * (0.51f + 0.18f * t))
    val shoulder = Offset(w * (0.50f - 0.03f * t), h * (0.31f + 0.18f * t))
    val head = Offset(shoulder.x - 4f, shoulder.y - 22f)
    muscleGlow(Offset((hip.x + knee.x) / 2f, (hip.y + knee.y) / 2f), 28f, primary, t)
    drawCircle(body, 12f, head)
    limb(shoulder, hip, body, 13f)
    limb(hip, knee, primary, 12f)
    limb(knee, foot, body, 10f)
    barbellPlate(shoulder, gear, secondary, 16f)
}

private fun DrawScope.drawLungeAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    val drop = h * 0.13f * t
    val frontFoot = Offset(w * 0.36f, h * 0.85f)
    val backFoot = Offset(w * 0.68f, h * 0.85f)
    val hip = Offset(w * 0.50f, h * 0.54f + drop)
    val frontKnee = Offset(w * 0.37f, h * 0.69f + drop * 0.25f)
    val backKnee = Offset(w * 0.59f, h * 0.71f + drop * 0.85f)
    val shoulder = Offset(w * 0.49f, h * 0.34f + drop)
    muscleGlow(frontKnee, 26f, primary, t)
    drawCircle(body, 12f, Offset(shoulder.x, shoulder.y - 22f))
    limb(shoulder, hip, body, 12f)
    limb(hip, frontKnee, primary, 11f)
    limb(frontKnee, frontFoot, body, 10f)
    limb(hip, backKnee, body.copy(alpha = 0.7f), 10f)
    limb(backKnee, backFoot, body.copy(alpha = 0.7f), 9f)
    val hand = Offset(w * 0.48f, h * 0.57f + drop)
    limb(shoulder, hand, body, 8f)
    barbellPlate(hand, gear, secondary, 10f)
}

private fun DrawScope.drawHipThrustAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    // Bench block
    drawRect(gear.copy(alpha = 0.65f), topLeft = Offset(w * 0.18f, h * 0.62f), size = Size(w * 0.16f, h * 0.24f))
    val shoulder = Offset(w * 0.33f, h * 0.63f)
    val head = Offset(w * 0.25f, h * 0.57f)
    val hip = Offset(w * 0.54f, h * (0.76f - 0.15f * t))
    val knee = Offset(w * 0.72f, h * 0.64f)
    val foot = Offset(w * 0.74f, h * 0.85f)
    muscleGlow(hip, 30f, primary, t)
    drawCircle(body, 12f, head)
    limb(shoulder, hip, primary, 13f)
    limb(hip, knee, body, 11f)
    limb(knee, foot, body, 10f)
    barbellPlate(hip, gear, secondary, 15f)
}

private fun DrawScope.drawLegCurlExtAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    limb(Offset(w * 0.30f, h * 0.64f), Offset(w * 0.58f, h * 0.64f), gear, 10f)
    limb(Offset(w * 0.32f, h * 0.40f), Offset(w * 0.32f, h * 0.85f), gear, 8f)
    val shoulder = Offset(w * 0.36f, h * 0.43f)
    val hip = Offset(w * 0.38f, h * 0.61f)
    val knee = Offset(w * 0.58f, h * 0.61f)
    val angle = (10f + 78f * t) * (PI / 180.0)
    val shinLen = w * 0.20f
    val ankle = Offset(knee.x + (sin(angle) * shinLen).toFloat(), knee.y + (cos(angle) * shinLen).toFloat())
    muscleGlow(Offset(w * 0.49f, h * 0.61f), 26f, primary, t)
    drawCircle(body, 12f, Offset(w * 0.36f, h * 0.33f))
    limb(shoulder, hip, body, 12f)
    limb(hip, knee, primary, 11f)
    limb(knee, ankle, secondary, 10f)
    barbellPlate(ankle, gear, primary, 10f)
}

private fun DrawScope.drawBicepCurlAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    val shoulder = Offset(w * 0.46f, h * 0.36f)
    val hip = Offset(w * 0.46f, h * 0.59f)
    val elbow = Offset(w * 0.47f, h * 0.53f)
    drawCircle(body, 13f, Offset(w * 0.46f, h * 0.26f))
    limb(shoulder, hip, body, 13f)
    limb(hip, Offset(w * 0.46f, h * 0.85f), body, 11f)
    val angle = (15f + 125f * t) * (PI / 180.0)
    val forearmLen = w * 0.18f
    val hand = Offset(elbow.x + (sin(angle) * forearmLen).toFloat(), elbow.y + (cos(angle) * forearmLen).toFloat())
    muscleGlow(Offset(w * 0.48f, h * 0.45f), 22f, primary, t)
    limb(shoulder, elbow, primary, 10f)
    limb(elbow, hand, secondary, 9f)
    barbellPlate(hand, gear, primary, 11f)
}

private fun DrawScope.drawTricepExtAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    // Cable line from top
    val cableAnchor = Offset(w * 0.62f, h * 0.14f)
    val shoulder = Offset(w * 0.45f, h * 0.36f)
    val hip = Offset(w * 0.45f, h * 0.59f)
    val elbow = Offset(w * 0.48f, h * 0.51f)
    val angle = (120f - 105f * t) * (PI / 180.0)
    val forearmLen = w * 0.18f
    val hand = Offset(elbow.x + (sin(angle) * forearmLen).toFloat(), elbow.y + (cos(angle) * forearmLen).toFloat())
    limb(cableAnchor, hand, gear, 3.5f)
    muscleGlow(Offset(w * 0.44f, h * 0.45f), 22f, primary, t)
    drawCircle(body, 13f, Offset(w * 0.45f, h * 0.26f))
    limb(shoulder, hip, body, 13f)
    limb(hip, Offset(w * 0.45f, h * 0.85f), body, 11f)
    limb(shoulder, elbow, primary, 10f)
    limb(elbow, hand, secondary, 9f)
    barbellPlate(hand, gear, secondary, 8f)
}

private fun DrawScope.drawPlankHoldAnim(phase: Float, body: Color, primary: Color, secondary: Color) {
    val w = size.width; val h = size.height
    val pulse = (0.5f + 0.5f * sin(phase * 2.0 * PI)).toFloat()
    val head = Offset(w * 0.20f, h * 0.58f)
    val shoulder = Offset(w * 0.30f, h * 0.63f)
    val elbow = Offset(w * 0.30f, h * 0.82f)
    val hand = Offset(w * 0.21f, h * 0.83f)
    val hip = Offset(w * 0.56f, h * 0.65f)
    val foot = Offset(w * 0.82f, h * 0.83f)
    // Straight spine alignment guide dashed feel
    drawLine(
        color = primary.copy(alpha = 0.35f + 0.3f * pulse),
        start = Offset(w * 0.24f, h * 0.56f),
        end = Offset(w * 0.84f, h * 0.72f),
        strokeWidth = 2.5f
    )
    // Isometric core tension rings
    muscleGlow(Offset(w * 0.46f, h * 0.65f), 30f + 10f * pulse, primary, 0.6f + 0.4f * pulse)
    drawCircle(
        color = secondary.copy(alpha = 0.5f * (1f - pulse)),
        radius = 18f + 22f * pulse,
        center = Offset(w * 0.46f, h * 0.65f),
        style = Stroke(width = 2.5f)
    )
    drawCircle(body, 12f, head)
    limb(shoulder, hip, primary, 13f)
    limb(hip, foot, body, 11f)
    limb(shoulder, elbow, secondary, 9f)
    limb(elbow, hand, body, 9f)
}

private fun DrawScope.drawCalfRaiseAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    val lift = h * 0.08f * t
    // Raised block under toes
    drawRect(gear.copy(alpha = 0.7f), topLeft = Offset(w * 0.40f, h * 0.81f), size = Size(w * 0.20f, h * 0.05f))
    val toe = Offset(w * 0.48f, h * 0.81f)
    val ankle = Offset(w * 0.52f, h * 0.81f - lift)
    val knee = Offset(w * 0.51f, h * 0.61f - lift)
    val hip = Offset(w * 0.50f, h * 0.44f - lift)
    val shoulder = Offset(w * 0.50f, h * 0.26f - lift)
    muscleGlow(Offset(w * 0.52f, h * 0.72f - lift), 22f, primary, t)
    drawCircle(body, 12f, Offset(shoulder.x, shoulder.y - 18f))
    limb(shoulder, hip, body, 12f)
    limb(hip, knee, body, 11f)
    limb(knee, ankle, primary, 10f)
    limb(ankle, toe, secondary, 8f)
}

private fun DrawScope.drawHangingLegRaiseAnim(t: Float, body: Color, primary: Color, secondary: Color, gear: Color) {
    val w = size.width; val h = size.height
    val barY = h * 0.18f
    limb(Offset(w * 0.30f, barY), Offset(w * 0.70f, barY), gear, 7f)
    val hand = Offset(w * 0.46f, barY)
    val shoulder = Offset(w * 0.46f, h * 0.34f)
    val hip = Offset(w * 0.46f, h * 0.55f)
    val angle = (5f + 85f * t) * (PI / 180.0)
    val legLen = h * 0.28f
    val foot = Offset(hip.x + (sin(angle) * legLen).toFloat(), hip.y + (cos(angle) * legLen).toFloat())
    muscleGlow(Offset(w * 0.48f, h * 0.51f), 26f, primary, t)
    drawCircle(body, 11f, Offset(w * 0.49f, h * 0.28f))
    limb(hand, shoulder, body, 8f)
    limb(shoulder, hip, primary, 12f)
    limb(hip, foot, secondary, 10f)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseTechniqueDialog(
    exercise: ExerciseEntity,
    isInActiveSession: Boolean,
    onAddToWorkout: () -> Unit,
    onStartStopwatchForExercise: () -> Unit,
    onDismiss: () -> Unit
) {
    val profile = remember(exercise.id, exercise.name, exercise.primaryMuscle) {
        ExerciseVisualCatalog.profileFor(exercise)
    }
    var showAnimation by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var slowMotion by remember { mutableStateOf(false) }

    val primary = MaterialTheme.colorScheme.primary

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        VRfitCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("exercise_technique_dialog"),
            borderColor = primary.copy(alpha = 0.65f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PERSONAL TRAINER FORM GUIDE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = primary
                        )
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close form guide")
                    }
                }

                // View Mode Toggle: Live Animation vs Studio Picture
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = showAnimation,
                        onClick = { showAnimation = true },
                        label = { Text("Motion Animation") },
                        leadingIcon = {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("guide_tab_animation")
                    )
                    FilterChip(
                        selected = !showAnimation,
                        onClick = { showAnimation = false },
                        label = { Text("Studio Picture") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("guide_tab_picture")
                    )
                }

                // Main Visual Stage (Animation or Studio Illustration)
                if (showAnimation) {
                    ExerciseAnimationCanvas(
                        animationType = profile.animationType,
                        isPlaying = isPlaying,
                        slowMotion = slowMotion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .testTag("exercise_motion_canvas")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPlaying) "Pause" else "Play")
                        }
                        FilterChip(
                            selected = slowMotion,
                            onClick = { slowMotion = !slowMotion },
                            label = { Text("0.5× Slow-Mo") },
                            leadingIcon = {
                                Icon(Icons.Default.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(MaterialTheme.shapes.small)
                    ) {
                        Image(
                            painter = painterResource(id = profile.imageRes),
                            contentDescription = "${exercise.name} studio demonstration picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                            shape = MaterialTheme.shapes.extraSmall,
                            color = Color.Black.copy(alpha = 0.72f)
                        ) {
                            Text(
                                text = "Tempo: ${profile.tempo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Target Muscle & Equipment Tags
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = primary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, primary.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "Primary: ${exercise.primaryMuscleGroup().displayName}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    exercise.secondaryMuscleGroups().forEach { sec ->
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = sec.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = exercise.equipmentType().displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Personal Trainer Coaching Checklist
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrainerCueRow(
                        badge = "1. SETUP",
                        text = profile.setupCue,
                        accent = primary
                    )
                    TrainerCueRow(
                        badge = "2. EXECUTION",
                        text = exercise.instructions.ifBlank { profile.executionCue },
                        accent = primary
                    )
                    TrainerCueRow(
                        badge = "BREATHING",
                        text = profile.breathingCue,
                        accent = MaterialTheme.colorScheme.tertiary
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "AVOID THIS MISTAKE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = profile.mistakeToAvoid,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Bottom Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onStartStopwatchForExercise()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("guide_start_stopwatch_btn")
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (profile.isTimedHold) "Time Hold" else "Stopwatch", maxLines = 1)
                    }
                    Button(
                        onClick = {
                            onAddToWorkout()
                            onDismiss()
                        },
                        enabled = !isInActiveSession,
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("guide_add_workout_btn")
                    ) {
                        Icon(
                            imageVector = if (isInActiveSession) Icons.Default.CheckCircle else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isInActiveSession) "In Session" else "Add to Session")
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainerCueRow(
    badge: String,
    text: String,
    accent: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
