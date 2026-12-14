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
    m32 = (zFar + zNear) / (zNear - zFar)
    m33 = 1.0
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
    val width = 640 // todo
    val height = 480 // todo
    val windowId = GLFW.glfwCreateWindow(
        width,
        height,
        "Samples.Lwjgl",
        MemoryUtil.NULL,
        MemoryUtil.NULL,
    )
    val mode = GLFW.glfwGetVideoMode(monitorId) ?: TODO()
    GLFW.glfwSetWindowPos(
        windowId,
        mode.width().minus(width).div(2),
        mode.height().minus(height).div(2),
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
    matrix.ortho(
        width = width.toDouble(),
        height = height.toDouble(),
        zNear = zNear,
        zFar = zFar,
    )
    buffer.write(matrix = matrix)
    //
    GL11.glLineWidth(1f)
    GL11.glEnable(GL11.GL_BLEND)
    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
    GL11.glDisable(GL11.GL_SMOOTH)
    GL11.glDisable(GL11.GL_POINT_SMOOTH)
    GL11.glDisable(GL11.GL_LINE_SMOOTH)
    GL11.glDisable(GL11.GL_POLYGON_SMOOTH)
    GL11.glEnable(GL11.GL_DEPTH_TEST)
    GL11.glDepthFunc(GL11.GL_LESS)
    //
    while (!GLFW.glfwWindowShouldClose(windowId)) {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT or GL11.GL_DEPTH_BUFFER_BIT)
        GLFW.glfwPollEvents()
        GL11.glMatrixMode(GL11.GL_PROJECTION)
        GL11.glLoadMatrixd(buffer)
        //
        GL11.glColor4ub(0xff.toByte(), 0x00.toByte(), 0x00.toByte(), 0xff.toByte())
        GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
        GL11.glVertex3d(32.0, 32.0, 0.0)
        GL11.glVertex3d(32.0 + 32.0, 32.0, 0.0)
        GL11.glVertex3d(32.0, 32.0 + 32.0, 0.0)
        GL11.glVertex3d(32.0 + 32.0, 32.0 + 32.0, 0.0)
        GL11.glEnd()
        //
        GLFW.glfwSwapBuffers(windowId)
    }
    //
    glfwFreeCallbacks(windowId)
    GLFW.glfwDestroyWindow(windowId)
    GLFW.glfwTerminate()
    GLFW.glfwSetErrorCallback(null)?.free()
}
