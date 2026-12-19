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

private fun drawTriangle(
    x1: Double = 0.0, x2: Double = x1, x3: Double = x1,
    y1: Double = 0.0, y2: Double = y1, y3: Double = y1,
    z1: Double = 0.0, z2: Double = z1, z3: Double = z1,
    red: Byte = 0x00, green: Byte = 0x00, blue: Byte = 0x00,
) {
    GL11.glColor4ub(red, green, blue, 0xff.toByte())
    GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
    GL11.glVertex3d(x1, y1, z1)
    GL11.glVertex3d(x2, y2, z2)
    GL11.glVertex3d(x3, y3, z3)
    GL11.glEnd()
}

private fun drawLine(
    x1: Double = 0.0, y1: Double = 0.0, z1: Double = 0.0,
    x2: Double = 0.0, y2: Double = 0.0, z2: Double = 0.0,
    red: Byte = 0x00, green: Byte = 0x00, blue: Byte = 0x00,
) {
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
    val w2n = MutableMatrix()
    val buffer = BufferUtils.createDoubleBuffer(16)
    val angles = MutableVertex(x = -0.7, y = 0.0, z = 2.356)
    val camera = MutableVertex(x = 512.0, y = 512.0, z = 512.0)
    var fov = 1.047
    //
    ydown.ortho(l = 0.0, t = 0.0, r = windowWidth.toDouble(), b = windowHeight.toDouble(), n = -1.0, f = 1024.0)
    //
    val onKeyCallback = object : GLFWKeyCallbackI {
        override fun invoke(window: Long, key: Int, scancode: Int, action: Int, mods: Int) {
            if (action != GLFW.GLFW_RELEASE) return
            when (key) {
                GLFW.GLFW_KEY_ESCAPE -> {
                    GLFW.glfwSetWindowShouldClose(windowId, true)
                }
                GLFW.GLFW_KEY_R -> {
                    if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS) {
                        angles.x = -0.7
                        angles.y = 0.0
                        angles.z = 2.356
                        camera.x = 512.0
                        camera.y = 512.0
                        camera.z = 512.0
                        fov = 1.047
                    }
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
            var dX = 0.0
            var dY = 0.0
            var dZ = 0.0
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
            camera.move(magnitude = 128.0, duration = timeDiff, dX = dX, dY = dY, dZ = dZ, aX = angles.x, aY = angles.y, aZ = angles.z)
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_UP) == GLFW.GLFW_PRESS) {
                angles.x += distance(magnitude = 2.0, duration = timeDiff)
                angles.x %= (kotlin.math.PI * 2.0)
            } else if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_DOWN) == GLFW.GLFW_PRESS) {
                angles.x -= distance(magnitude = 2.0, duration = timeDiff)
                angles.x %= (kotlin.math.PI * 2.0)
            }
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_LEFT) == GLFW.GLFW_PRESS) {
                angles.z += distance(magnitude = 2.0, duration = timeDiff)
                angles.z %= (kotlin.math.PI * 2.0)
            } else if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_RIGHT) == GLFW.GLFW_PRESS) {
                angles.z -= distance(magnitude = 2.0, duration = timeDiff)
                angles.z %= (kotlin.math.PI * 2.0)
            }
        }
        //
        GL11.glEnable(GL11.GL_DEPTH_TEST)
        GL11.glMatrixMode(GL11.GL_PROJECTION)
        matrix.identity()
        matrix.perspective(
            fovY = fov,
            aspect = windowWidth.toDouble() / windowHeight.toDouble(),
            n = 1.0,
            f = 2048.0,
        )
        matrix.rxyz(aX = kotlin.math.PI / 2.0, aY = 0.0, aZ = 0.0)
        buffer.write(matrix = matrix)
        w2n.identity()
        w2n *= matrix
        GL11.glLoadMatrixd(buffer)
        GL11.glMatrixMode(GL11.GL_MODELVIEW)
        matrix.identity()
        matrix.rxyz(aX = -angles.x, aY = -angles.y, aZ = -angles.z)
        matrix.translate(dX = -camera.x, dY = -camera.y, dZ = -camera.z)
        buffer.write(matrix = matrix)
        w2n *= matrix
        GL11.glLoadMatrixd(buffer)
        drawLine(x2 = 320.0, red = 0xff.toByte())
        drawLine(y2 = 320.0, green = 0xff.toByte())
        drawLine(z2 = 320.0, blue = 0xff.toByte())
        drawTriangle(x1 = 32.0 * 1, y1 = 32.0 * 1, x2 = 32.0 * 2, y3 = 32.0 * 2, red = 0xff.toByte())
        drawTriangle(z1 = 32.0 * 1, y1 = 32.0 * 1, z2 = 32.0 * 2, y3 = 32.0 * 2, green = 0xff.toByte())
        drawTriangle(x1 = 32.0 * 1, z1 = 32.0 * 1, x2 = 32.0 * 2, z3 = 32.0 * 2, blue = 0xff.toByte())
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
        draw(atlas = atlas, y = 32.0 * 0, text = String.format("aX:%5.2f", angles.x))
        draw(atlas = atlas, y = 32.0 * 1, text = String.format("aZ:%5.2f", angles.z))
        draw(atlas = atlas, y = 32.0 * 2, text = String.format("x:%5.2f", camera.x))
        draw(atlas = atlas, y = 32.0 * 3, text = String.format("y:%5.2f", camera.y))
        draw(atlas = atlas, y = 32.0 * 4, text = String.format("z:%5.2f", camera.z))
        val xAxis = MutableVertex(x = 320.0, y = 0.0, z = 0.0)
        w2n.project(xAxis)
        ydown.unproject(xAxis)
        val yAxis = MutableVertex(x = 0.0, y = 320.0, z = 0.0)
        w2n.project(yAxis)
        ydown.unproject(yAxis)
        val zAxis = MutableVertex(x = 0.0, y = 0.0, z = 320.0)
        w2n.project(zAxis)
        ydown.unproject(zAxis)
        draw(atlas = atlas, x = xAxis.x, y = xAxis.y, text = "x")
        draw(atlas = atlas, x = yAxis.x, y = yAxis.y, text = "y")
        draw(atlas = atlas, x = zAxis.x, y = zAxis.y, text = "z")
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
