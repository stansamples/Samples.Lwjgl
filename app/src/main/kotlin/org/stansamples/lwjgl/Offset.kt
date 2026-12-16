package org.stansamples.lwjgl

import java.util.concurrent.TimeUnit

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

internal fun MutableOffset.move(magnitude: Double, nanoseconds: Long, radians: Double) {
    val raw = magnitude / TimeUnit.SECONDS.toNanos(1)
    val distance = raw * nanoseconds
    dX += distance * kotlin.math.cos(radians)
    dY += distance * kotlin.math.sin(radians)
}

internal fun MutableOffset.set(that: Offset) {
    this.dX = that.dX
    this.dY = that.dY
    this.dZ = that.dZ
}

internal operator fun MutableOffset.timesAssign(value: Double) {
    this.dX *= value
    this.dY *= value
    this.dZ *= value
}
