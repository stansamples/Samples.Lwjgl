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

internal fun MutableOffset.rx(radians: Double) {
    val c = kotlin.math.cos(radians)
    val s = kotlin.math.sin(radians)
    val m00 = 1.0; val m01 = 0.0; val m02 = 0.0; val m03 = 0.0
    val m10 = 0.0; val m11 = c;   val m12 = -s;  val m13 = 0.0
    val m20 = 0.0; val m21 = s;   val m22 = c;   val m23 = 0.0
    val m30 = 0.0; val m31 = 0.0; val m32 = 0.0; val m33 = 1.0
    val xX = m00 * dX + m01 * dY + m02 * dZ + m03
    val xY = m10 * dX + m11 * dY + m12 * dZ + m13
    val xZ = m20 * dX + m21 * dY + m22 * dZ + m23
    this.dX = xX
    this.dY = xY
    this.dZ = xZ
}

internal fun MutableOffset.rxy(aX: Double, aY: Double) {
    //
    var c = kotlin.math.cos(aX)
    var s = kotlin.math.sin(aX)
    var m00 = 1.0; var m01 = 0.0; var m02 = 0.0; var m03 = 0.0
    var m10 = 0.0; var m11 = c;  var m12 = -s; var m13 = 0.0
    var m20 = 0.0; var m21 = s;  var m22 = c;  var m23 = 0.0
    var m30 = 0.0; var m31 = 0.0; var m32 = 0.0; var m33 = 1.0
    val xX = m00 * dX + m01 * dY + m02 * dZ + m03
    val xY = m10 * dX + m11 * dY + m12 * dZ + m13
    val xZ = m20 * dX + m21 * dY + m22 * dZ + m23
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
    this.dX = yX
    this.dY = yY
    this.dZ = yZ
}

internal fun Offset.isEmpty(): Boolean {
    return dX == 0.0 && dY == 0.0 && dZ == 0.0
}

internal fun MutableOffset.normalize() {
    val length = kotlin.math.sqrt(dX * dX + dY * dY + dZ * dZ)
    dX /= length
    dY /= length
    dZ /= length
}

internal fun MutableOffset.rxyz(aX: Double, aY: Double, aZ: Double) {
    //
    var c = kotlin.math.cos(aX)
    var s = kotlin.math.sin(aX)
    var m00 = 1.0; var m01 = 0.0; var m02 = 0.0; var m03 = 0.0
    var m10 = 0.0; var m11 = c;  var m12 = -s; var m13 = 0.0
    var m20 = 0.0; var m21 = s;  var m22 = c;  var m23 = 0.0
    var m30 = 0.0; var m31 = 0.0; var m32 = 0.0; var m33 = 1.0
    val xX = m00 * dX + m01 * dY + m02 * dZ + m03
    val xY = m10 * dX + m11 * dY + m12 * dZ + m13
    val xZ = m20 * dX + m21 * dY + m22 * dZ + m23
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
    this.dX = zX
    this.dY = zY
    this.dZ = zZ
}
