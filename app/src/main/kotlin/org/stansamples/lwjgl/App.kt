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
import java.util.concurrent.TimeUnit

private operator fun MutableMatrix.timesAssign(other: Matrix) {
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

private fun MutableMatrix.identity() {
    m00 = 1.0; m01 = 0.0; m02 = 0.0; m03 = 0.0
    m10 = 0.0; m11 = 1.0; m12 = 0.0; m13 = 0.0
    m20 = 0.0; m21 = 0.0; m22 = 1.0; m23 = 0.0
    m30 = 0.0; m31 = 0.0; m32 = 0.0; m33 = 1.0
}

private fun MutableMatrix.rotationY(radians: Double) {
    val c = kotlin.math.cos(radians)
    val s = kotlin.math.sin(radians)
    m00 = c;   m01 = 0.0; m02 = s;   m03 = 0.0
    m10 = 0.0; m11 = 1.0; m12 = 0.0; m13 = 0.0
    m20 = -s;  m21 = 0.0; m22 = c;   m23 = 0.0
    m30 = 0.0; m31 = 0.0; m32 = 0.0; m33 = 1.0
}

private fun MutableMatrix.rotationZ(radians: Double) {
    val c = kotlin.math.cos(radians)
    val s = kotlin.math.sin(radians)
    m00 = c;   m01 = -s;  m02 = 0.0; m03 = 0.0
    m10 = s;   m11 = c;   m12 = 0.0; m13 = 0.0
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
        .put(1,  matrix.m10)
        .put(2,  matrix.m20)
        .put(3,  matrix.m30)
        .put(4,  matrix.m01)
        .put(5,  matrix.m11)
        .put(6,  matrix.m21)
        .put(7,  matrix.m31)
        .put(8,  matrix.m02)
        .put(9,  matrix.m12)
        .put(10, matrix.m22)
        .put(11, matrix.m32)
        .put(12, matrix.m03)
        .put(13, matrix.m13)
        .put(14, matrix.m23)
        .put(15, matrix.m33)
}

private fun MutableMatrix.ortho(l: Double, t: Double, r: Double, b: Double, n: Double, f: Double) {
    this.m00 = 2.0 / (r - l); this.m01 = 0.0;           this.m02 = 0.0;           this.m03 = (l + r) / (l - r)
    this.m10 = 0.0;           this.m11 = 2.0 / (t - b); this.m12 = 0.0;           this.m13 = (b + t) / (b - t)
    this.m20 = 0.0;           this.m21 = 0.0;           this.m22 = 2.0 / (n - f); this.m23 = (n + f) / (n - f)
    this.m30 = 0.0;           this.m31 = 0.0;           this.m32 = 0.0;           this.m33 = 1.0
}

private fun MutableMatrix.translate(offset: Offset) {
    m03 += m00 * offset.dX + m01 * offset.dY + m02 * offset.dZ
    m13 += m10 * offset.dX + m11 * offset.dY + m12 * offset.dZ
    m23 += m20 * offset.dX + m21 * offset.dY + m22 * offset.dZ
    m33 += m30 * offset.dX + m31 * offset.dY + m32 * offset.dZ
}

private fun drawRect(x: Double, y: Double, z: Double = 0.0, w: Double, red: Byte = 0x00.toByte(), green: Byte = 0x00.toByte()) {
    GL11.glColor4ub(red, green, 0x00.toByte(), 0xff.toByte())
    GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
    GL11.glVertex3d(x, y, z)
    GL11.glVertex3d(x + w, y, z)
    GL11.glVertex3d(x, y + w, z)
    GL11.glVertex3d(x + w, y + w, z)
    GL11.glEnd()
}

private fun drawLine(x1: Double, y1: Double, x2: Double, y2: Double, red: Byte = 0x00.toByte(), green: Byte = 0x00.toByte()) {
    GL11.glColor4ub(red, green, 0x00.toByte(), 0xff.toByte())
    GL11.glBegin(GL11.GL_LINES)
    GL11.glVertex3d(x1, y1, 0.0)
    GL11.glVertex3d(x2, y2, 0.0)
    GL11.glEnd()
}

private fun distance(magnitude: Double, nanoseconds: Long): Double {
    val raw = magnitude / TimeUnit.SECONDS.toNanos(1)
    return raw * nanoseconds
}

private fun MutableOffset.move(magnitude: Double, nanoseconds: Long, radians: Double) {
    val raw = magnitude / TimeUnit.SECONDS.toNanos(1)
    val distance = raw * nanoseconds
    dX += distance * kotlin.math.cos(radians)
    dY += distance * kotlin.math.sin(radians)
}

private fun MutableOffset.set(that: Offset) {
    this.dX = that.dX
    this.dY = that.dY
    this.dZ = that.dZ
}

private operator fun MutableOffset.timesAssign(value: Double) {
    this.dX *= value
    this.dY *= value
    this.dZ *= value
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
    val picOffset = MutableOffset(dX = width / 2.0, dY = height / 2.0, dZ = 0.0)
    val camera = MutableOffset(dX = 0.0, dY = 0.0, dZ = 0.0)
    var aZ = 0.0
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
    val matrix = MutableMatrix()
    val proj = BufferUtils.createDoubleBuffer(16)
    val view = BufferUtils.createDoubleBuffer(16)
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
    val refreshRate = mode.refreshRate().toDouble()
    println("refreshRate: $refreshRate")
    val timeMax = 100_000_000L // 100ms
    var timeNow = System.nanoTime()
    var timeLast = timeNow
    val offset = MutableOffset(dX = 0.0, dY = 0.0, dZ = 0.0)
    val rotation = MutableMatrix()
    val projection = MutableMatrix()
    while (!GLFW.glfwWindowShouldClose(windowId)) {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT or GL11.GL_DEPTH_BUFFER_BIT)
        GLFW.glfwPollEvents()
        //
        timeNow = System.nanoTime()
        val timeDiff = kotlin.math.min(timeNow - timeLast, timeMax)
        if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS) {
            var dX = 0.0
            var dY = 0.0
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_D) == GLFW.GLFW_PRESS) {
                dX += 1.0
            }
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_A) == GLFW.GLFW_PRESS) {
                dX -= 1.0
            }
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_W) == GLFW.GLFW_PRESS) {
                dY += 1.0
            }
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_S) == GLFW.GLFW_PRESS) {
                dY -= 1.0
            }
            if (dX != 0.0 || dY != 0.0) {
                val radians = kotlin.math.atan2(x = dX, y = dY)
                camera.move(magnitude = 64.0, nanoseconds = timeDiff, radians = radians + aZ)
            }
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_Q) == GLFW.GLFW_PRESS) {
                aZ += distance(magnitude = 1.0, nanoseconds = timeDiff)
            } else if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_E) == GLFW.GLFW_PRESS) {
                aZ -= distance(magnitude = 1.0, nanoseconds = timeDiff)
            }
        }
        //
        GL11.glMatrixMode(GL11.GL_PROJECTION)
//        projection.ortho(l = 0.0, t = 0.0, r = width, b = height, n = -1024.0, f = 1024.0) // ydown
        projection.ortho(l = 0.0, t = height, r = width, b = 0.0, n = -1024.0, f = 1024.0) // yup
        matrix.identity()
        matrix *= projection
        proj.write(matrix = matrix)
        GL11.glLoadMatrixd(proj)
        //
        GL11.glMatrixMode(GL11.GL_MODELVIEW)
        matrix.identity()
        matrix.translate(offset = picOffset)
        rotation.rotationZ(radians = -aZ)
        matrix *= rotation
        offset.set(that = camera)
        offset *= -1.0
        matrix.translate(offset = offset)
        view.write(matrix = matrix)
        GL11.glLoadMatrixd(view)
        //
        drawRect(x = 32.0 * 1, y = 32.0 * 1, w = 32.0, red = 0xff.toByte())
        drawRect(x = 32.0 * 3, y = 32.0 * 1, w = 32.0, red = 0xff.toByte(), green = 0x40.toByte())
        drawRect(x = 32.0 * 1, y = 32.0 * 3, w = 32.0, red = 0xff.toByte(), green = 0x80.toByte())
        drawRect(x = 32.0 * 3, y = 32.0 * 3, w = 32.0, red = 0xff.toByte(), green = 0xb0.toByte())
        drawLine(x1 = 0.0, y1 = 0.0, x2 = 320.0, y2 = 0.0, red = 0xff.toByte())
        drawLine(x1 = 0.0, y1 = 0.0, x2 = 0.0, y2 = 320.0, green = 0xff.toByte())
        //
        matrix.identity()
        matrix.translate(offset = picOffset)
        view.write(matrix = matrix)
        GL11.glLoadMatrixd(view)
        drawRect(x = -4.0, y = -4.0, w = 8.0, z = 1.0, green = 0xff.toByte())
        //
        timeLast = timeNow
        GLFW.glfwSwapBuffers(windowId)
    }
    //
    glfwFreeCallbacks(windowId)
    GLFW.glfwDestroyWindow(windowId)
    GLFW.glfwTerminate()
    GLFW.glfwSetErrorCallback(null)?.free()
}
