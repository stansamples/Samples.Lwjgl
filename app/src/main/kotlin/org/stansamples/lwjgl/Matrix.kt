package org.stansamples.lwjgl

internal interface Matrix {
    val m00: Double; val m01: Double; val m02: Double; val m03: Double
    val m10: Double; val m11: Double; val m12: Double; val m13: Double
    val m20: Double; val m21: Double; val m22: Double; val m23: Double
    val m30: Double; val m31: Double; val m32: Double; val m33: Double
}

internal class MutableMatrix(
    override var m00: Double, override var m01: Double, override var m02: Double, override var m03: Double,
    override var m10: Double, override var m11: Double, override var m12: Double, override var m13: Double,
    override var m20: Double, override var m21: Double, override var m22: Double, override var m23: Double,
    override var m30: Double, override var m31: Double, override var m32: Double, override var m33: Double,
) : Matrix {
    constructor() : this(
        m00 = 0.0, m01 = 0.0, m02 = 0.0, m03 = 0.0,
        m10 = 0.0, m11 = 0.0, m12 = 0.0, m13 = 0.0,
        m20 = 0.0, m21 = 0.0, m22 = 0.0, m23 = 0.0,
        m30 = 0.0, m31 = 0.0, m32 = 0.0, m33 = 0.0,
    )
}

internal operator fun MutableMatrix.timesAssign(other: Matrix) {
    val m00 = this.m00 * other.m00 + this.m01 * other.m10 + this.m02 * other.m20 + this.m03 * other.m30
    val m01 = this.m00 * other.m01 + this.m01 * other.m11 + this.m02 * other.m21 + this.m03 * other.m31
    val m02 = this.m00 * other.m02 + this.m01 * other.m12 + this.m02 * other.m22 + this.m03 * other.m32
    val m03 = this.m00 * other.m03 + this.m01 * other.m13 + this.m02 * other.m23 + this.m03 * other.m33
    //
    val m10 = this.m10 * other.m00 + this.m11 * other.m10 + this.m12 * other.m20 + this.m13 * other.m30
    val m11 = this.m10 * other.m01 + this.m11 * other.m11 + this.m12 * other.m21 + this.m13 * other.m31
    val m12 = this.m10 * other.m02 + this.m11 * other.m12 + this.m12 * other.m22 + this.m13 * other.m32
    val m13 = this.m10 * other.m03 + this.m11 * other.m13 + this.m12 * other.m23 + this.m13 * other.m33
    //
    val m20 = this.m20 * other.m00 + this.m21 * other.m10 + this.m22 * other.m20 + this.m23 * other.m30
    val m21 = this.m20 * other.m01 + this.m21 * other.m11 + this.m22 * other.m21 + this.m23 * other.m31
    val m22 = this.m20 * other.m02 + this.m21 * other.m12 + this.m22 * other.m22 + this.m23 * other.m32
    val m23 = this.m20 * other.m03 + this.m21 * other.m13 + this.m22 * other.m23 + this.m23 * other.m33
    //
    val m30 = this.m30 * other.m00 + this.m31 * other.m10 + this.m32 * other.m20 + this.m33 * other.m30
    val m31 = this.m30 * other.m01 + this.m31 * other.m11 + this.m32 * other.m21 + this.m33 * other.m31
    val m32 = this.m30 * other.m02 + this.m31 * other.m12 + this.m32 * other.m22 + this.m33 * other.m32
    val m33 = this.m30 * other.m03 + this.m31 * other.m13 + this.m32 * other.m23 + this.m33 * other.m33
    //
    this.m00 = m00; this.m01 = m01; this.m02 = m02; this.m03 = m03
    this.m10 = m10; this.m11 = m11; this.m12 = m12; this.m13 = m13
    this.m20 = m20; this.m21 = m21; this.m22 = m22; this.m23 = m23
    this.m30 = m30; this.m31 = m31; this.m32 = m32; this.m33 = m33
}

internal fun MutableMatrix.identity() {
    m00 = 1.0; m01 = 0.0; m02 = 0.0; m03 = 0.0
    m10 = 0.0; m11 = 1.0; m12 = 0.0; m13 = 0.0
    m20 = 0.0; m21 = 0.0; m22 = 1.0; m23 = 0.0
    m30 = 0.0; m31 = 0.0; m32 = 0.0; m33 = 1.0
}

internal fun MutableMatrix.rxyz(
    aX: Double,
    aY: Double,
    aZ: Double,
) {
    val cX = kotlin.math.cos(aX)
    val cY = kotlin.math.cos(aY)
    val cZ = kotlin.math.cos(aZ)
    val sX = kotlin.math.sin(aX)
    val sY = kotlin.math.sin(aY)
    val sZ = kotlin.math.sin(aZ)
    //
    val x02 = this.m02 * cX - this.m01 * sX
    val x12 = this.m12 * cX - this.m11 * sX
    val x22 = this.m22 * cX - this.m21 * sX
    val x32 = this.m32 * cX - this.m31 * sX
    //
    val y00 = this.m00 * cY - x02 * sY
    val y01 = this.m01 * cX + this.m02 * sX
    val y02 = this.m00 * sY + x02 * cY
    val y10 = this.m10 * cY - x12 * sY
    val y11 = this.m11 * cX + this.m12 * sX
    val y12 = this.m10 * sY + x12 * cY
    val y20 = this.m20 * cY - x22 * sY
    val y21 = this.m21 * cX + this.m22 * sX
    val y22 = this.m20 * sY + x22 * cY
    val y30 = this.m30 * cY - x32 * sY
    val y31 = this.m31 * cX + this.m32 * sX
    val y32 = this.m30 * sY + x32 * cY
    //
    val z00 = y00 * cZ + y01 * sZ
    val z01 = y01 * cZ - y00 * sZ
    val z10 = y10 * cZ + y11 * sZ
    val z11 = y11 * cZ - y10 * sZ
    val z20 = y20 * cZ + y21 * sZ
    val z21 = y21 * cZ - y20 * sZ
    val z30 = y30 * cZ + y31 * sZ
    val z31 = y31 * cZ - y30 * sZ
    //
    this.m00 = z00; this.m01 = z01; this.m02 = y02
    this.m10 = z10; this.m11 = z11; this.m12 = y12
    this.m20 = z20; this.m21 = z21; this.m22 = y22
    this.m30 = z30; this.m31 = z31; this.m32 = y32
}

internal fun MutableMatrix.transpose() {
    val m01 = this.m10; val m02 = this.m20; val m03 = this.m30
    val m10 = this.m01; val m12 = this.m21; val m13 = this.m31
    val m20 = this.m02; val m21 = this.m12; val m23 = this.m32
    val m30 = this.m03; val m31 = this.m13; val m32 = this.m23
    //
    this.m01 = m01; this.m02 = m02; this.m03 = m03
    this.m10 = m10; this.m12 = m12; this.m13 = m13
    this.m20 = m20; this.m21 = m21; this.m23 = m23
    this.m30 = m30; this.m31 = m31; this.m32 = m32
}

internal fun MutableMatrix.ortho(l: Double, t: Double, r: Double, b: Double, n: Double, f: Double) {
    this.m00 = 2.0 / (r - l); this.m01 = 0.0;           this.m02 = 0.0;           this.m03 = (l + r) / (l - r)
    this.m10 = 0.0;           this.m11 = 2.0 / (t - b); this.m12 = 0.0;           this.m13 = (b + t) / (b - t)
    this.m20 = 0.0;           this.m21 = 0.0;           this.m22 = 2.0 / (f - n); this.m23 = (n + f) / (n - f)
    this.m30 = 0.0;           this.m31 = 0.0;           this.m32 = 0.0;           this.m33 = 1.0
}

internal fun MutableMatrix.translate(dX: Double, dY: Double, dZ: Double) {
    m03 += m00 * dX + m01 * dY + m02 * dZ
    m13 += m10 * dX + m11 * dY + m12 * dZ
    m23 += m20 * dX + m21 * dY + m22 * dZ
    m33 += m30 * dX + m31 * dY + m32 * dZ
}

internal fun MutableMatrix.perspective(
    fovY: Double,
    aspect: Double,
    n: Double,
    f: Double,
) {
    val s = 1.0 / kotlin.math.tan(fovY / 2.0)

    m00 = s / aspect
    m01 = 0.0
    m02 = 0.0
    m03 = 0.0

    m10 = 0.0
    m11 = -s
    m12 = 0.0
    m13 = 0.0

    m20 = 0.0
    m21 = 0.0
    m22 = (f + n) / (f - n)
    m23 = 2.0 * f * n / (n - f)

    m30 = 0.0
    m31 = 0.0
    m32 = 1.0
    m33 = 0.0
}

internal fun Matrix.project(point: MutableVertex) {
    val x = m00 * point.x + m01 * point.y + m02 * point.z + m03
    val y = m10 * point.x + m11 * point.y + m12 * point.z + m13
    val z = m20 * point.x + m21 * point.y + m22 * point.z + m23
    val w = m30 * point.x + m31 * point.y + m32 * point.z + m33
    point.x = x / w
    point.y = y / w
    point.z = z / w
}

internal fun Matrix.unproject(point: MutableVertex) {
    val x = (point.x - m03) / m00
    val y = (point.y - m13) / m11
    val z = (point.z - m23) / m22
    point.x = x
    point.y = y
    point.z = z
}
