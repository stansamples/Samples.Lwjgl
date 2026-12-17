package org.stansamples.lwjgl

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
