package org.stansamples.lwjgl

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

internal fun MutableOffset.move(magnitude: Double, seconds: Double, radians: Double) {
    val distance = magnitude * seconds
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
