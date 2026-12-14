package org.stansamples.lwjgl

import org.lwjgl.BufferUtils
import org.lwjgl.Version
import org.lwjgl.glfw.Callbacks.glfwFreeCallbacks
import org.lwjgl.glfw.GLFW
import org.lwjgl.glfw.GLFWErrorCallback
import org.lwjgl.glfw.GLFWKeyCallback
import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL11
import org.lwjgl.system.MemoryUtil
import java.nio.DoubleBuffer

private fun MutableMatrix.identity() {
    m00 = 1.0; m01 = 0.0; m02 = 0.0; m03 = 0.0
    m10 = 0.0; m11 = 1.0; m12 = 0.0; m13 = 0.0
    m20 = 0.0; m21 = 0.0; m22 = 1.0; m23 = 0.0
    m30 = 0.0; m31 = 0.0; m32 = 0.0; m33 = 1.0
}

private fun MutableMatrix.transpose() {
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

private fun DoubleBuffer.write(matrix: Matrix) {
         put(0,  matrix.m00)
        .put(1,  matrix.m01)
        .put(2,  matrix.m02)
        .put(3,  matrix.m03)
        .put(4,  matrix.m10)
        .put(5,  matrix.m11)
        .put(6,  matrix.m12)
        .put(7,  matrix.m13)
        .put(8,  matrix.m20)
        .put(9,  matrix.m21)
        .put(10, matrix.m22)
        .put(11, matrix.m23)
        .put(12, matrix.m30)
        .put(13, matrix.m31)
        .put(14, matrix.m32)
        .put(15, matrix.m33)
}

private fun MutableMatrix.ortho(l: Double, t: Double, r: Double, b: Double, n: Double, f: Double) {
    val a00 = 2.0 / (r - l); val a01 = 0.0;           val a02 = 0.0;           val a03 = (l + r) / (l - r)
    val a10 = 0.0;           val a11 = 2.0 / (t - b); val a12 = 0.0;           val a13 = (b + t) / (b - t)
    val a20 = 0.0;           val a21 = 0.0;           val a22 = 2.0 / (n - f); val a23 = (n + f) / (n - f)
    val a30 = 0.0;           val a31 = 0.0;           val a32 = 0.0;           val a33 = 1.0
    //
    val m00 = this.m00 * a00 + this.m01 * a10 + this.m02 * a20 + this.m03 * a30
    val m01 = this.m00 * a01 + this.m01 * a11 + this.m02 * a21 + this.m03 * a31
    val m02 = this.m00 * a02 + this.m01 * a12 + this.m02 * a22 + this.m03 * a32
    val m03 = this.m00 * a03 + this.m01 * a13 + this.m02 * a23 + this.m03 * a33
    val m10 = this.m10 * a00 + this.m11 * a10 + this.m12 * a20 + this.m13 * a30
    val m11 = this.m10 * a01 + this.m11 * a11 + this.m12 * a21 + this.m13 * a31
    val m12 = this.m10 * a02 + this.m11 * a12 + this.m12 * a22 + this.m13 * a32
    val m13 = this.m10 * a03 + this.m11 * a13 + this.m12 * a23 + this.m13 * a33
    val m20 = this.m20 * a00 + this.m21 * a10 + this.m22 * a20 + this.m23 * a30
    val m21 = this.m20 * a01 + this.m21 * a11 + this.m22 * a21 + this.m23 * a31
    val m22 = this.m20 * a02 + this.m21 * a12 + this.m22 * a22 + this.m23 * a32
    val m23 = this.m20 * a03 + this.m21 * a13 + this.m22 * a23 + this.m23 * a33
    val m30 = this.m30 * a00 + this.m31 * a10 + this.m32 * a20 + this.m33 * a30
    val m31 = this.m30 * a01 + this.m31 * a11 + this.m32 * a21 + this.m33 * a31
    val m32 = this.m30 * a02 + this.m31 * a12 + this.m32 * a22 + this.m33 * a32
    val m33 = this.m30 * a03 + this.m31 * a13 + this.m32 * a23 + this.m33 * a33
    //
    this.m00 = m00; this.m01 = m01; this.m02 = m02; this.m03 = m03
    this.m10 = m10; this.m11 = m11; this.m12 = m12; this.m13 = m13
    this.m20 = m20; this.m21 = m21; this.m22 = m22; this.m23 = m23
    this.m30 = m30; this.m31 = m31; this.m32 = m32; this.m33 = m33
}

private fun MutableMatrix.ortho(
    width: Double,
    height: Double,
    zNear: Double,
    zFar: Double,
) {
    m00 = 2.0 / width
    m01 = 0.0
    m02 = 0.0
    m03 = 0.0
    m10 = 0.0
    m11 = -2.0 / height
    m12 = 0.0
    m13 = 0.0
    m20 = 0.0
    m21 = 0.0
    m22 = 2.0 / (zNear - zFar)
    m23 = 0.0
    m30 = -1.0
    m31 = 1.0
    m32 = (zNear + zFar) / (zNear - zFar)
    m33 = 1.0
}

private fun drawRect(x: Double, y: Double, green: Byte) {
    GL11.glColor4ub(0xff.toByte(), green, 0x00.toByte(), 0xff.toByte())
    GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
    GL11.glVertex3d(x, y, 0.0)
    GL11.glVertex3d(x + 32.0, y, 0.0)
    GL11.glVertex3d(x, y + 32.0, 0.0)
    GL11.glVertex3d(x + 32.0, y + 32.0, 0.0)
    GL11.glEnd()
}

fun main() {
    println("Hello Lwjgl:${Version.getVersion()}!")
    //
    GLFWErrorCallback.createPrint(System.err).set()
    if (!GLFW.glfwInit()) TODO()
    val monitorId = GLFW.glfwGetPrimaryMonitor()
    GLFW.glfwDefaultWindowHints()
    GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_TRUE)
    GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_FALSE)
    val width = 640.0 // todo
    val height = 480.0 // todo
    val windowId = GLFW.glfwCreateWindow(
        width.toInt(),
        height.toInt(),
        "Samples.Lwjgl",
        MemoryUtil.NULL,
        MemoryUtil.NULL,
    )
    val mode = GLFW.glfwGetVideoMode(monitorId) ?: TODO()
    GLFW.glfwSetWindowPos(
        windowId,
        mode.width().minus(width).div(2).toInt(),
        mode.height().minus(height).div(2).toInt(),
    )
    GLFW.glfwMakeContextCurrent(windowId)
    GL.createCapabilities()
    GLFW.glfwSwapInterval(1)
    val onKeyCallback = object : GLFWKeyCallback() {
        override fun invoke(window: Long, key: Int, scancode: Int, action: Int, mods: Int) {
            if (action != GLFW.GLFW_RELEASE) return
            when (key) {
                GLFW.GLFW_KEY_ESCAPE -> {
                    GLFW.glfwSetWindowShouldClose(windowId, true)
                }
            }
        }
    }
    GLFW.glfwSetKeyCallback(windowId, onKeyCallback)
    // todo size callback
    GLFW.glfwShowWindow(windowId)
    //
    val buffer = BufferUtils.createDoubleBuffer(16)
    val zNear: Double = -1024.0
    val zFar: Double = 1024.0
    val matrix = MutableMatrix()
    matrix.identity()
//    matrix.ortho(width = width, height = height, zNear = zNear, zFar = zFar)
    matrix.ortho(l = 0.0, t = 0.0, r = width, b = height, n = zNear, f = zFar)
    matrix.transpose()
    buffer.write(matrix = matrix)
    //
    GL11.glLineWidth(1f)
    GL11.glEnable(GL11.GL_BLEND)
    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
    GL11.glShadeModel(GL11.GL_SMOOTH)
    GL11.glDisable(GL11.GL_POINT_SMOOTH)
    GL11.glDisable(GL11.GL_LINE_SMOOTH)
    GL11.glDisable(GL11.GL_POLYGON_SMOOTH)
    GL11.glEnable(GL11.GL_DEPTH_TEST)
    GL11.glDepthFunc(GL11.GL_LESS)
    //
    GL11.glMatrixMode(GL11.GL_PROJECTION)
    GL11.glLoadMatrixd(buffer)
    GL11.glMatrixMode(GL11.GL_MODELVIEW)
    GL11.glLoadIdentity()
    //
    while (!GLFW.glfwWindowShouldClose(windowId)) {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT or GL11.GL_DEPTH_BUFFER_BIT)
        GLFW.glfwPollEvents()
        //
        drawRect(x = 32.0 * 1, y = 32.0 * 1, green = 0x00.toByte())
        drawRect(x = 32.0 * 3, y = 32.0 * 1, green = 0x40.toByte())
        drawRect(x = 32.0 * 1, y = 32.0 * 3, green = 0x80.toByte())
        drawRect(x = 32.0 * 3, y = 32.0 * 3, green = 0xb0.toByte())
        //
        GLFW.glfwSwapBuffers(windowId)
    }
    //
    glfwFreeCallbacks(windowId)
    GLFW.glfwDestroyWindow(windowId)
    GLFW.glfwTerminate()
    GLFW.glfwSetErrorCallback(null)?.free()
}
