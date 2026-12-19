package org.stansamples.lwjgl

import org.lwjgl.BufferUtils
import org.lwjgl.glfw.Callbacks.glfwFreeCallbacks
import org.lwjgl.glfw.GLFW
import org.lwjgl.glfw.GLFWErrorCallback
import org.lwjgl.glfw.GLFWFramebufferSizeCallbackI
import org.lwjgl.glfw.GLFWKeyCallbackI
import org.lwjgl.glfw.GLFWWindowSizeCallbackI
import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL11
import org.lwjgl.system.MemoryUtil
import java.nio.DoubleBuffer
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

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

private fun drawRect(x: Double, y: Double, z: Double = 0.0, w: Double, red: Byte = 0x00, green: Byte = 0x00, blue: Byte = 0x00) {
    GL11.glColor4ub(red, green, blue, 0xff.toByte())
    GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
    GL11.glVertex3d(x, y, z)
    GL11.glVertex3d(x + w, y, z)
    GL11.glVertex3d(x, y + w, z)
    GL11.glVertex3d(x + w, y + w, z)
    GL11.glEnd()
}

private fun drawLine(x1: Double = 0.0, y1: Double = 0.0, z1: Double = 0.0, x2: Double = 0.0, y2: Double = 0.0, z2: Double = 0.0, red: Byte = 0x00, green: Byte = 0x00, blue: Byte = 0x00) {
    GL11.glColor4ub(red, green, blue, 0xff.toByte())
    GL11.glBegin(GL11.GL_LINES)
    GL11.glVertex3d(x1, y1, z1)
    GL11.glVertex3d(x2, y2, z2)
    GL11.glEnd()
}

private fun distance(magnitude: Double, duration: Duration): Double {
    return magnitude * duration.inWholeNanoseconds / 1_000_000_000.0
}

fun main() {
    GLFWErrorCallback.createPrint(System.err).set()
    if (!GLFW.glfwInit()) TODO()
    val monitorId = GLFW.glfwGetPrimaryMonitor()
    GLFW.glfwDefaultWindowHints()
    GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_TRUE)
    GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_FALSE)
    var windowWidth = 640 // todo
    var windowHeight = 480 // todo
    val windowId = GLFW.glfwCreateWindow(
        windowWidth,
        windowHeight,
        "Samples.Lwjgl",
        MemoryUtil.NULL,
        MemoryUtil.NULL,
    )
    val mode = GLFW.glfwGetVideoMode(monitorId) ?: TODO()
    GLFW.glfwSetWindowPos(
        windowId,
        mode.width().minus(windowWidth).div(2),
        mode.height().minus(windowHeight).div(2),
    )
    GLFW.glfwMakeContextCurrent(windowId)
    GL.createCapabilities()
    GLFW.glfwSwapInterval(1)
    //
    val fbWidth = IntArray(1)
    val fbHeight = IntArray(1)
    GLFW.glfwGetFramebufferSize(windowId, fbWidth, fbHeight)
    GL11.glViewport(0, 0, fbWidth[0], fbHeight[0])
    //
    val atlas = font(name = "jb.ttf", fontHeight = 24)
    val matrix = MutableMatrix()
    val ydown = MutableMatrix()
    val buffer = BufferUtils.createDoubleBuffer(16)
    val angles = MutableVertex(x = 0.0, y = 0.0, z = 0.0)
    //
    ydown.ortho(l = 0.0, t = 0.0, r = windowWidth.toDouble(), b = windowHeight.toDouble(), n = -1024.0, f = 1024.0)
    //
    val onKeyCallback = object : GLFWKeyCallbackI {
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
    val onSizeCallback = object : GLFWWindowSizeCallbackI {
        override fun invoke(window: Long, width: Int, height: Int) {
            // todo
        }
    }
    GLFW.glfwSetWindowSizeCallback(windowId, onSizeCallback)
    val onFramebufferCallback = object : GLFWFramebufferSizeCallbackI {
        override fun invoke(window: Long, width: Int, height: Int) {
            GL11.glViewport(0, 0, width, height)
        }
    }
    GLFW.glfwSetFramebufferSizeCallback(windowId, onFramebufferCallback)
    //
    GLFW.glfwShowWindow(windowId)
    //
    GL11.glLineWidth(1f)
    GL11.glEnable(GL11.GL_BLEND)
    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
    GL11.glShadeModel(GL11.GL_SMOOTH)
    GL11.glDisable(GL11.GL_POINT_SMOOTH)
    GL11.glDisable(GL11.GL_LINE_SMOOTH)
    GL11.glDisable(GL11.GL_POLYGON_SMOOTH)
    GL11.glDepthFunc(GL11.GL_LESS)
    //
    val timeMax = 100.milliseconds
    var timeMarkNow = TimeSource.Monotonic.markNow()
    var timeMarkLast = timeMarkNow
    GLFW.glfwSwapBuffers(windowId)
    do {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT or GL11.GL_DEPTH_BUFFER_BIT)
        GLFW.glfwPollEvents()
        //
        timeMarkNow = TimeSource.Monotonic.markNow()
        var timeDiff = timeMarkNow - timeMarkLast
        if (timeDiff > timeMax) timeDiff = timeMax
        //
        if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS) {
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_UP) == GLFW.GLFW_PRESS) {
                angles.x += distance(magnitude = 2.0, duration = timeDiff)
                angles.x %= (kotlin.math.PI * 2.0)
            } else if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_DOWN) == GLFW.GLFW_PRESS) {
                angles.x -= distance(magnitude = 2.0, duration = timeDiff)
                angles.x %= (kotlin.math.PI * 2.0)
            }
        }
        //
        GL11.glEnable(GL11.GL_DEPTH_TEST)
        GL11.glMatrixMode(GL11.GL_PROJECTION)
        matrix.identity()
        matrix *= ydown
        matrix.translate(dX = windowWidth / 2.0, dY = windowHeight / 2.0, dZ = 0.0)
        matrix.rxyz(aX = angles.x, aY = angles.y, aZ = angles.z)
        buffer.write(matrix = matrix)
        GL11.glLoadMatrixd(buffer)
        GL11.glMatrixMode(GL11.GL_MODELVIEW)
        matrix.identity()
        buffer.write(matrix = matrix)
        GL11.glLoadMatrixd(buffer)
        drawRect(x = 32.0 * 1, y = 32.0 * 1, z = 32.0 * 0, w = 32.0, green = 0xff.toByte())
        //
        GL11.glDisable(GL11.GL_DEPTH_TEST)
        GL11.glMatrixMode(GL11.GL_PROJECTION)
        matrix.identity()
        matrix *= ydown
        buffer.write(matrix = matrix)
        GL11.glLoadMatrixd(buffer)
        GL11.glMatrixMode(GL11.GL_MODELVIEW)
        matrix.identity()
        buffer.write(matrix = matrix)
        GL11.glLoadMatrixd(buffer)
        drawRect(x = windowWidth / 2.0 - 4.0, y = windowHeight / 2.0 - 4.0, w = 8.0, red = 0xff.toByte(), green = 0xff.toByte(), blue = 0xff.toByte())
        draw(atlas = atlas, text = String.format("aX:%5.2f", angles.x))
        //
        timeMarkLast = timeMarkNow
        GLFW.glfwSwapBuffers(windowId)
    } while (!GLFW.glfwWindowShouldClose(windowId))
    //
    glfwFreeCallbacks(windowId)
    GLFW.glfwDestroyWindow(windowId)
    GLFW.glfwTerminate()
    GLFW.glfwSetErrorCallback(null)?.free()
}
