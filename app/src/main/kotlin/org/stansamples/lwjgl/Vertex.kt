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

internal fun Vertex.isCenter(): Boolean {
    return x == 0.0 && y == 0.0 && z == 0.0
}

internal fun MutableVertex.normalize() {
    val length = kotlin.math.sqrt(x * x + y * y + z * z)
    x /= length
    y /= length
    z /= length
}

internal fun MutableVertex.rxyz(aX: Double, aY: Double, aZ: Double) {
    //
    var c = kotlin.math.cos(aX)
    var s = kotlin.math.sin(aX)
    var m00 = 1.0; var m01 = 0.0; var m02 = 0.0; var m03 = 0.0
    var m10 = 0.0; var m11 = c;   var m12 = -s;  var m13 = 0.0
    var m20 = 0.0; var m21 = s;   var m22 = c;   var m23 = 0.0
    var m30 = 0.0; var m31 = 0.0; var m32 = 0.0; var m33 = 1.0
    val xX = m00 * x + m01 * y + m02 * z + m03
    val xY = m10 * x + m11 * y + m12 * z + m13
    val xZ = m20 * x + m21 * y + m22 * z + m23
    //
    c = kotlin.math.cos(aY)
    s = kotlin.math.sin(aY)
    m00 = c;   m01 = 0.0; m02 = s;   m03 = 0.0
    m10 = 0.0; m11 = 1.0; m12 = 0.0; m13 = 0.0
    m20 = -s;  m21 = 0.0; m22 = c;   m23 = 0.0
    m30 = 0.0; m31 = 0.0; m32 = 0.0; m33 = 1.0
    val yX = m00 * xX + m01 * xY + m02 * xZ + m03
    val yY = m10 * xX + m11 * xY + m12 * xZ + m13
    val yZ = m20 * xX + m21 * xY + m22 * xZ + m23
    //
    c = kotlin.math.cos(aZ)
    s = kotlin.math.sin(aZ)
    m00 = c;   m01 = -s;  m02 = 0.0; m03 = 0.0
    m10 = s;   m11 = c;   m12 = 0.0; m13 = 0.0
    m20 = 0.0; m21 = 0.0; m22 = 1.0; m23 = 0.0
    m30 = 0.0; m31 = 0.0; m32 = 0.0; m33 = 1.0
    val zX = m00 * yX + m01 * yY + m02 * yZ + m03
    val zY = m10 * yX + m11 * yY + m12 * yZ + m13
    val zZ = m20 * yX + m21 * yY + m22 * yZ + m23
    //
    x = zX
    y = zY
    z = zZ
}

internal fun MutableVertex.move(magnitude: Double, duration: Duration, dX: Double, dY: Double, dZ: Double, aX: Double, aY: Double, aZ: Double) {
    val offset = MutableVertex(x = dX, y = dY, z = dZ)
    if (offset.isCenter()) return
    offset.normalize()
    offset.rxyz(aX = aX, aY = aY, aZ = aZ)
    val distance = magnitude * duration.inWholeNanoseconds / 1_000_000_000.0
    x += offset.x * distance
    y += offset.y * distance
    z += offset.z * distance
}
