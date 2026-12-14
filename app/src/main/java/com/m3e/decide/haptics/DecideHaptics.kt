package com.m3e.decide.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.m3e.decide.data.DecideStore

/**
 * Wideband LRA tactile engine for UI interactions, wheel peg detents, and tumbling dice.
 * All calls use USAGE_TOUCH and respect DecideStore.hapticsEnabled.
 */
object DecideHaptics {
    @Volatile
    private var capabilitiesResolved = false

    @Volatile
    private var supportsClick = false

    @Volatile
    private var supportsTick = false

    @Volatile
    private var supportsLowTick = false

    @Volatile
    private var supportsThud = false

    fun navClick(context: Context) {
        if (!DecideStore.hapticsEnabled.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.72f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
            }
            else -> VibrationEffect.createOneShot(10L, 145)
        }
        vibrateTouch(vibrator, effect)
    }

    fun toggleSwitch(context: Context, turnedOn: Boolean, force: Boolean = false) {
        if (!force && !DecideStore.hapticsEnabled.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = if (turnedOn) {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTick && supportsClick -> {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.42f, 0)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.86f, 14)
                        .compose()
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick -> {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.85f)
                        .compose()
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                }
                else -> VibrationEffect.createOneShot(14L, 185)
            }
        } else {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTick -> {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.65f)
                        .compose()
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTick -> {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.48f)
                        .compose()
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                }
                else -> VibrationEffect.createOneShot(8L, 100)
            }
        }
        vibrateTouch(vibrator, effect)
    }

    fun lightTick(context: Context) {
        if (!DecideStore.hapticsEnabled.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.52f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
            }
            else -> VibrationEffect.createOneShot(7L, 95)
        }
        vibrateTouch(vibrator, effect)
    }

    fun wheelTick(context: Context, speedFactor: Float) {
        if (!DecideStore.hapticsEnabled.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val clamped = speedFactor.coerceIn(0f, 1f)
        val scale = 0.38f + clamped * 0.34f
        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, scale)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
            }
            else -> {
                val amp = (95 + (clamped * 75f).toInt()).coerceIn(60, 200)
                VibrationEffect.createOneShot(8L, amp)
            }
        }
        vibrateTouch(vibrator, effect)
    }

    fun wheelWin(context: Context) {
        if (!DecideStore.hapticsEnabled.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTick && supportsClick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.58f, 0)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.96f, 58)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.95f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
            }
            else -> {
                VibrationEffect.createWaveform(
                    longArrayOf(0, 14, 52, 22),
                    intArrayOf(0, 150, 0, 235),
                    -1
                )
            }
        }
        vibrateTouch(vibrator, effect)
    }

    fun diceTumble(context: Context, dieCount: Int) {
        if (!DecideStore.hapticsEnabled.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val knocks = dieCount.coerceIn(2, 5)
        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTick && supportsClick -> {
                val comp = VibrationEffect.startComposition()
                val delays = intArrayOf(0, 48, 62, 74, 88)
                for (i in 0 until knocks) {
                    val pScale = (0.72f - i * 0.10f).coerceAtLeast(0.36f)
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, pScale, delays[i])
                }
                val settlePrimitive = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsThud) {
                    VibrationEffect.Composition.PRIMITIVE_THUD
                } else {
                    VibrationEffect.Composition.PRIMITIVE_CLICK
                }
                comp.addPrimitive(settlePrimitive, 0.92f, 92)
                comp.compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                VibrationEffect.createWaveform(
                    longArrayOf(0, 12, 46, 11, 58, 10, 72, 20),
                    intArrayOf(0, 185, 0, 145, 0, 115, 0, 230),
                    -1
                )
            }
            else -> VibrationEffect.createOneShot(24L, 200)
        }
        vibrateTouch(vibrator, effect)
    }

    fun diceLock(context: Context, locked: Boolean) {
        if (!DecideStore.hapticsEnabled.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = when {
            locked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.78f)
                    .compose()
            }
            !locked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.58f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(
                    if (locked) VibrationEffect.EFFECT_CLICK else VibrationEffect.EFFECT_TICK
                )
            }
            else -> VibrationEffect.createOneShot(if (locked) 12L else 8L, if (locked) 170 else 105)
        }
        vibrateTouch(vibrator, effect)
    }

    fun coinFlick(context: Context) {
        if (!DecideStore.hapticsEnabled.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick && supportsTick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.78f, 0)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.36f, 65)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.78f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
            }
            else -> VibrationEffect.createOneShot(12L, 180)
        }
        vibrateTouch(vibrator, effect)
    }

    fun coinLand(context: Context) {
        if (!DecideStore.hapticsEnabled.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsThud -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.94f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.94f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
            }
            else -> VibrationEffect.createOneShot(20L, 225)
        }
        vibrateTouch(vibrator, effect)
    }

    private fun resolveVibrator(context: Context): Vibrator? {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        return vibrator?.takeIf { it.hasVibrator() }
    }

    private fun resolveCapabilities(vibrator: Vibrator) {
        if (capabilitiesResolved) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            supportsClick = vibrator.areAllPrimitivesSupported(
                VibrationEffect.Composition.PRIMITIVE_CLICK
            )
            supportsTick = vibrator.areAllPrimitivesSupported(
                VibrationEffect.Composition.PRIMITIVE_TICK
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                supportsLowTick = vibrator.areAllPrimitivesSupported(
                    VibrationEffect.Composition.PRIMITIVE_LOW_TICK
                )
                supportsThud = vibrator.areAllPrimitivesSupported(
                    VibrationEffect.Composition.PRIMITIVE_THUD
                )
            }
        }
        capabilitiesResolved = true
    }

    private fun vibrateTouch(vibrator: Vibrator, effect: VibrationEffect) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attrs = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_TOUCH)
                    .build()
                vibrator.vibrate(effect, attrs)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect)
            }
        }
    }
}
