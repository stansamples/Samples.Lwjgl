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
