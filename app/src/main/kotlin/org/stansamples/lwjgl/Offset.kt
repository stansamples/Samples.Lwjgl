package org.stansamples.lwjgl

import kotlin.time.Duration

internal interface Offset {
    val dX: Double
    val dY: Double
    val dZ: Double
}

internal class MutableOffset(
    override var dX: Double,
    override var dY: Double,
    override var dZ: Double,
) : Offset

internal fun MutableOffset.move(magnitude: Double, duration: Duration, radians: Double) {
    val distance = magnitude * duration.inWholeNanoseconds / 1_000_000_000.0
    dX += distance * kotlin.math.cos(radians)
    dY += distance * kotlin.math.sin(radians)
}

internal fun MutableOffset.set(that: Offset) {
    this.dX = that.dX
    this.dY = that.dY
    this.dZ = that.dZ
}

internal fun MutableOffset.set(
    dX: Double = this.dX,
    dY: Double = this.dY,
    dZ: Double = this.dZ,
) {
    this.dX = dX
    this.dY = dY
    this.dZ = dZ
}

internal operator fun MutableOffset.timesAssign(value: Double) {
    this.dX *= value
    this.dY *= value
    this.dZ *= value
}
