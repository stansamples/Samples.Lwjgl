package org.stansamples.lwjgl

import kotlin.time.Duration

internal interface Vertex {
    val x: Double
    val y: Double
    val z: Double
}

internal class MutableVertex(
    override var x: Double,
    override var y: Double,
    override var z: Double,
) : Vertex

internal fun MutableVertex.rz(radians: Double) {
    val c = kotlin.math.cos(radians)
    val s = kotlin.math.sin(radians)
    val x = x * c - y * s
    y = this.x * s + y * c
    this.x = x
}

internal operator fun MutableVertex.plusAssign(offset: Offset) {
    x += offset.dX
    y += offset.dY
    z += offset.dZ
}

internal fun MutableVertex.move(magnitude: Double, duration: Duration, radians: Double) {
    val distance = magnitude * duration.inWholeNanoseconds / 1_000_000_000.0
    x += distance * kotlin.math.cos(radians)
    y += distance * kotlin.math.sin(radians)
}

internal fun MutableVertex.move(magnitude: Double, duration: Duration, dX: Double, dY: Double, dZ: Double, radians: Double) {
    val length = kotlin.math.sqrt(dX * dX + dY * dY + dZ * dZ)
    if (length == 0.0) return
    val uX = dX / length
    val uY = dY / length
    val uZ = dZ / length
    //
    val c = kotlin.math.cos(radians)
    val s = kotlin.math.sin(radians)
    val rX = uX * c - uY * s
    val rY = uX * s + uY * c
    val rZ = uZ
    //
    val distance = magnitude * duration.inWholeNanoseconds / 1_000_000_000.0
    x += rX * distance
    y += rY * distance
    z += rZ * distance
}

internal fun MutableVertex.move(magnitude: Double, duration: Duration, dX: Double, dY: Double, dZ: Double, aX: Double, aY: Double, aZ: Double) {
    val offset = MutableOffset(dX = dX, dY = dY, dZ = dZ)
    if (offset.isEmpty()) return
    offset.normalize()
    offset.set(dX = offset.dX, dY = offset.dZ, dZ = -offset.dY) // todo
    offset.rxyz(aX = aX, aY = aY, aZ = aZ)
    val distance = magnitude * duration.inWholeNanoseconds / 1_000_000_000.0
    x += offset.dX * distance
    y += offset.dY * distance
    z += offset.dZ * distance
}
