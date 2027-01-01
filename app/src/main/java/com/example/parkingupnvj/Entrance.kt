package com.example.parkingupnvj

import android.animation.ValueAnimator
import android.app.Activity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

internal fun Activity.animateEntrance() {
    findViewById<View>(android.R.id.content).reveal()
}

internal fun View.reveal(dx: Int = 0, dy: Int = 12, delay: Long = 0L, scale: Float = 1f) {
    animate().cancel()
    val enabled = ValueAnimator.areAnimatorsEnabled()
    val dp = resources.displayMetrics.density
    alpha = if (enabled) 0.42f else 1f
    translationX = if (enabled) dx * dp else 0f
    translationY = if (enabled) dy * dp else 0f
    scaleX = if (enabled) scale else 1f
    scaleY = scaleX
    if (enabled) {
        animate().alpha(1f).translationX(0f).translationY(0f).scaleX(1f).scaleY(1f)
            .setStartDelay(delay).setDuration(if (dx == 0) 285L else 195L)
            .setInterpolator(DecelerateInterpolator()).start()
    }
}

internal fun View.selectionFeedback() {
    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    if (!ValueAnimator.areAnimatorsEnabled()) return
    animate().cancel()
    scaleX = 0.91f
    scaleY = 0.91f
    animate().scaleX(1f).scaleY(1f).setStartDelay(0).setDuration(215)
        .setInterpolator(OvershootInterpolator(1.4f)).start()
}
