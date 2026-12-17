package org.stansamples.lwjgl

import org.lwjgl.BufferUtils
import org.lwjgl.Version
import org.lwjgl.glfw.Callbacks.glfwFreeCallbacks
import org.lwjgl.glfw.GLFW
import org.lwjgl.glfw.GLFWErrorCallback
import org.lwjgl.glfw.GLFWFramebufferSizeCallbackI
import org.lwjgl.glfw.GLFWKeyCallbackI
import org.lwjgl.glfw.GLFWWindowSizeCallbackI
import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL11
import org.lwjgl.system.MemoryStack.stackPush
import org.lwjgl.system.MemoryUtil
import org.lwjgl.util.freetype.FT_Face
import org.lwjgl.util.freetype.FreeType
import org.lwjgl.util.freetype.FreeType.FT_Done_Face
import org.lwjgl.util.freetype.FreeType.FT_Done_FreeType
import org.lwjgl.util.freetype.FreeType.FT_Init_FreeType
import org.lwjgl.util.freetype.FreeType.FT_Load_Char
import org.lwjgl.util.freetype.FreeType.FT_New_Memory_Face
import org.lwjgl.util.freetype.FreeType.FT_Set_Pixel_Sizes
import java.nio.ByteBuffer
import java.nio.DoubleBuffer
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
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

private fun getTexture(width: Int, height: Int): Int {
    val id = GL11.glGenTextures()
    GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1)
    GL11.glBindTexture(GL11.GL_TEXTURE_2D, id)
    val buffer: ByteBuffer? = null
    GL11.glTexImage2D(
        GL11.GL_TEXTURE_2D,
        0,
        GL11.GL_ALPHA,
        width,
        height,
        0,
        GL11.GL_ALPHA,
        GL11.GL_UNSIGNED_BYTE,
        buffer,
    )
    GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR)
    GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR)
    return id
}

private fun font(name: String, fontHeight: Int): FTAtlas {
    val fontBytes = Thread.currentThread()
        .contextClassLoader
        .getResourceAsStream(name)!!.use { it.readBytes() }
    val buffer = ByteBuffer
        .allocateDirect(fontBytes.size)
        .put(fontBytes)
        .flip()
    stackPush().use { stack ->
        val lib = stack.mallocPointer(1)
        FT_Init_FreeType(lib) // todo FreeType.FT_Err_Ok
        val pointer = stack.mallocPointer(1)
        val faceIndex: Long = 0
        FT_New_Memory_Face(lib.get(0), buffer, faceIndex, pointer) // todo FreeType.FT_Err_Ok
        val ftFace = FT_Face.create(pointer.get(0))
        //
        FT_Set_Pixel_Sizes(ftFace, 0, fontHeight) // todo FreeType.FT_Err_Ok
        val size = ftFace.size() ?: TODO("FTTextDrawer:getAtlas: no size!")
        val metrics = size.metrics()
        val ascender = metrics.ascender() shr 6
        val descender = metrics.descender() shr 6
        val glyphs = mutableMapOf<Int, FTGlyph>()
        var width = 0
        val padding = 4
        for (code in 0..127) {
            FT_Load_Char(ftFace, code.toLong(), FreeType.FT_LOAD_DEFAULT)  // todo FreeType.FT_Err_Ok
            val glyph = ftFace.glyph() ?: continue
            val index = FreeType.FT_Get_Char_Index(ftFace, code.toLong())
            if (index == 0) continue
            val bitmap = glyph.bitmap()
            val advance = glyph.advance().x() shr 6
            val bw = bitmap.width()
            val bh = bitmap.rows()
            glyphs[code] = FTGlyph(
                width = bw,
                height = bh,
                x = width,
                advance = advance,
                left = glyph.bitmap_left(),
                top = glyph.bitmap_top(),
            )
            if (bw > 0 && bh > 0) {
                width += bw + padding
            }
        }
        val height = glyphs.values.maxOfOrNull { it.height } ?: TODO()
        val id = getTexture(height = height, width = width)
        for ((code, glyph) in glyphs) {
            if (glyph.width == 0 || glyph.height == 0) continue
            FT_Load_Char(ftFace, code.toLong(), FreeType.FT_LOAD_RENDER)  // todo FreeType.FT_Err_Ok
            val bitmap = ftFace.glyph()?.bitmap() ?: TODO()
            val buffer = bitmap.buffer(glyph.width * glyph.height) ?: TODO()
            GL11.glTexSubImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                glyph.x,
                0,
                glyph.width,
                glyph.height,
                GL11.GL_ALPHA,
                GL11.GL_UNSIGNED_BYTE,
                buffer,
            )
        }
        //
        FT_Done_Face(ftFace) // todo FreeType.FT_Err_Ok
        FT_Done_FreeType(lib.get(0)) // todo FreeType.FT_Err_Ok
        return FTAtlas(
            id = id,
            width = width,
            height = height,
            ascender = ascender,
            descender = descender,
            glyphs = glyphs,
        )
    }
}

private fun draw(
    atlas: FTAtlas,
    glyph: FTGlyph,
    x: Double,
    y: Double,
    z: Double,
) {
    val ipw = 1.0 / atlas.width
    val iph = 1.0 / atlas.height
    //
    val x0 = x + glyph.left
    val y0 = y + (atlas.ascender - glyph.top)
    val x1 = x0 + glyph.width
    val y1 = y0 + glyph.height
    val s0 = glyph.x * ipw
    val t0 = 0.0
    val s1 = (glyph.x + glyph.width) * ipw
    val t1 = glyph.height * iph
    //
    GL11.glTexCoord2d(s0, t0)
    GL11.glVertex3d(x0, y0, z)
    GL11.glTexCoord2d(s1, t0)
    GL11.glVertex3d(x1, y0, z)
    GL11.glTexCoord2d(s1, t1)
    GL11.glVertex3d(x1, y1, z)
    GL11.glTexCoord2d(s0, t1)
    GL11.glVertex3d(x0, y1, z)
}

private fun draw(
    atlas: FTAtlas,
    x: Double = 0.0,
    y: Double = 0.0,
    z: Double = 0.0,
    text: CharSequence,
) {
    var i = x
    GL11.glEnable(GL11.GL_TEXTURE_2D)
    GL11.glBindTexture(GL11.GL_TEXTURE_2D, atlas.id)
    GL11.glColor4ub(0x00.toByte(), 0xff.toByte(), 0x00.toByte(), 0xff.toByte())
    GL11.glBegin(GL11.GL_QUADS)
    for (char in text) {
        val glyph = atlas.glyphs[char.code] ?: continue
        draw(
            atlas = atlas,
            glyph = glyph,
            x = i,
            y = y,
            z = z,
        )
        i += glyph.advance
    }
    GL11.glEnd()
    GL11.glDisable(GL11.GL_TEXTURE_2D)
}

fun main() {
    println("Hello Lwjgl:${Version.getVersion()}!")
    //
    GLFWErrorCallback.createPrint(System.err).set()
    if (!GLFW.glfwInit()) TODO()
    val monitorId = GLFW.glfwGetPrimaryMonitor()
    GLFW.glfwDefaultWindowHints()
    GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_TRUE)
    GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE)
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
    val atlas = font(name = "jb.ttf", fontHeight = 24)
//    val atlas = font(name = "roboto.ttf", fontHeight = 24)
    //
    val fbWidth = IntArray(1)
    val fbHeight = IntArray(1)
    GLFW.glfwGetFramebufferSize(windowId, fbWidth, fbHeight)
    GL11.glViewport(0, 0, fbWidth[0], fbHeight[0])
    //
    val camera = MutableOffset(dX = 512.0, dY = 512.0, dZ = 512.0)
    val angle = MutableOffset(
        dX = 0.955,
        dY = 0.0,
        dZ = 2.356,
    )
    var isPerspective = false
    var fovY = 1.047
    val ydown = MutableMatrix()
    val matrix = MutableMatrix()
    val proj = BufferUtils.createDoubleBuffer(16)
    val view = BufferUtils.createDoubleBuffer(16)
    val offset = MutableOffset(dX = 0.0, dY = 0.0, dZ = 0.0)
    val gh = MutableVertex(x = 0.0, y = 0.0, z = 0.0)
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
                GLFW.GLFW_KEY_R -> {
                    if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS) {
                        angle.dX = 0.955
                        angle.dY = 0.0
                        angle.dZ = 2.356
                        camera.dX = 512.0
                        camera.dY = 512.0
                        camera.dZ = 512.0
                        fovY = 1.047
                    }
                }
                GLFW.GLFW_KEY_P -> {
                    if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS) {
                        isPerspective = !isPerspective
                    }
                }
            }
        }
    }
    GLFW.glfwSetKeyCallback(windowId, onKeyCallback)
    val onSizeCallback = object : GLFWWindowSizeCallbackI {
        override fun invoke(window: Long, width: Int, height: Int) {
            windowWidth = width
            windowHeight = height
            ydown.ortho(l = 0.0, t = 0.0, r = width.toDouble(), b = height.toDouble(), n = -1024.0, f = 1024.0)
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
    val refreshRate = mode.refreshRate().toDouble()
    println("refreshRate: $refreshRate")
    val timeMax = 100.milliseconds
    var timeMarkNow = TimeSource.Monotonic.markNow()
    var timeMarkLast = timeMarkNow
    GLFW.glfwSwapBuffers(windowId)
    var fpsElapsed = Duration.ZERO
    var fpsFrames = 0
    var fps = 0.0
    do {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT or GL11.GL_DEPTH_BUFFER_BIT)
        GLFW.glfwPollEvents()
        GL11.glEnable(GL11.GL_DEPTH_TEST)
        //
        timeMarkNow = TimeSource.Monotonic.markNow()
        var timeDiff = timeMarkNow - timeMarkLast
        fpsElapsed += timeDiff
        fpsFrames++
        if (fpsElapsed >= 500.milliseconds) {
            fps = fpsFrames * (1.seconds / fpsElapsed)
            fpsElapsed = Duration.ZERO
            fpsFrames = 0
        }
        if (timeDiff > timeMax) timeDiff = timeMax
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
                camera.move(magnitude = 64.0, duration = timeDiff, radians = radians + angle.dZ)
            }
//            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_LEFT) == GLFW.GLFW_PRESS) {
//                angle.dY += distance(magnitude = 2.0, duration = timeDiff)
//                angle.dY %= (kotlin.math.PI * 2.0)
//            } else if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_RIGHT) == GLFW.GLFW_PRESS) {
//                angle.dY -= distance(magnitude = 2.0, duration = timeDiff)
//                angle.dY %= (kotlin.math.PI * 2.0)
//            }
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_UP) == GLFW.GLFW_PRESS) {
                angle.dX += distance(magnitude = 2.0, duration = timeDiff)
                angle.dX %= (kotlin.math.PI * 2.0)
                angle.dX = kotlin.math.min(angle.dX, kotlin.math.PI / 16 * 7)
            } else if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_DOWN) == GLFW.GLFW_PRESS) {
                angle.dX -= distance(magnitude = 2.0, duration = timeDiff)
                angle.dX %= (kotlin.math.PI * 2.0)
                angle.dX = kotlin.math.max(angle.dX, kotlin.math.PI / 16)
            }
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_Q) == GLFW.GLFW_PRESS) {
                angle.dZ += distance(magnitude = 2.0, duration = timeDiff)
                angle.dZ %= (kotlin.math.PI * 2.0)
            } else if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_E) == GLFW.GLFW_PRESS) {
                angle.dZ -= distance(magnitude = 2.0, duration = timeDiff)
                angle.dZ %= (kotlin.math.PI * 2.0)
            }
            if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_X) == GLFW.GLFW_PRESS) {
                fovY += distance(magnitude = 2.0, duration = timeDiff)
                fovY = kotlin.math.min(fovY, kotlin.math.PI / 2)
            } else if (GLFW.glfwGetKey(windowId, GLFW.GLFW_KEY_Z) == GLFW.GLFW_PRESS) {
                fovY -= distance(magnitude = 2.0, duration = timeDiff)
                fovY = kotlin.math.max(fovY, kotlin.math.PI / 6)
            }
        }
        //
        GL11.glMatrixMode(GL11.GL_PROJECTION)
        matrix.identity()
        val maxZ = camera.dZ
        val minZ = maxZ - 1024.0
        val maxNear = 2048.0
        val maxFar = 2048.0
        val dc = kotlin.math.cos(angle.dX)
        var n: Double
        var f: Double
        if (isPerspective) {
            val st = kotlin.math.sin(angle.dX) * kotlin.math.tan(fovY / 2.0)
            n = (camera.dZ - maxZ) / (dc + st)
            f = if (dc > st) (camera.dZ - minZ) / (dc - st) else maxFar
            n = kotlin.math.max(n, 1.0)
        } else {
            n = (camera.dZ - maxZ) / dc - windowHeight / 2.0 * kotlin.math.tan(angle.dX)
            f = (camera.dZ - minZ) / dc + windowHeight / 2.0 * kotlin.math.tan(angle.dX)
            n = kotlin.math.max(n, -maxNear)
            f = kotlin.math.max(f, -maxFar)
        }
        n = kotlin.math.min(n, maxNear)
        f = kotlin.math.min(f, maxFar)
        if (isPerspective) {
            matrix.perspective(
                fovY = fovY,
                aspect = windowWidth.toDouble() / windowHeight.toDouble(),
                n = n,
                f = f,
            )
        } else {
            matrix.ortho(
                l = -windowWidth / 2.0,
                t = windowHeight / 2.0,
                r = windowWidth / 2.0,
                b = -windowHeight / 2.0,
                n = n,
                f = f,
            )
        }
        proj.write(matrix = matrix)
        GL11.glLoadMatrixd(proj)
        //
        GL11.glMatrixMode(GL11.GL_MODELVIEW)
        matrix.identity()
        matrix.rxyz(aX = -angle.dX, aY = -angle.dY, aZ = -angle.dZ)
        offset.set(that = camera)
        offset *= -1.0
        matrix.translate(offset = offset)
        view.write(matrix = matrix)
        GL11.glLoadMatrixd(view)
        //
        drawRect(x = 32.0 * 1, y = 32.0 * 1, z = 32.0 * 0, w = 32.0, red = 0xff.toByte())
        drawRect(x = 32.0 * 3, y = 32.0 * 1, z = 32.0 * 1, w = 32.0, green = 0xff.toByte())
        drawRect(x = 32.0 * 1, y = 32.0 * 3, z = 32.0 * 0, w = 32.0, blue = 0xff.toByte())
        drawRect(x = 32.0 * 3, y = 32.0 * 3, z = 32.0 * 0, w = 32.0, red = 0xff.toByte(), green = 0xff.toByte())
        drawLine(x2 = 320.0, red = 0xff.toByte())
        drawLine(y2 = 320.0, green = 0xff.toByte())
        drawLine(z2 = 320.0, blue = 0xff.toByte())
        //
        val cX = kotlin.math.cos(angle.dX)
        val cY = kotlin.math.cos(angle.dY)
        val sX = kotlin.math.sin(angle.dX)
        val sY = kotlin.math.sin(angle.dY)
        val cp = camera.dZ / (cX * cY)
        gh.x = -cp * cX * sY
        gh.y =  cp * sX
        gh.rz(angle.dZ)
        gh.x += camera.dX
        gh.y += camera.dY
        drawRect(x = gh.x - 8.0, y = gh.y - 8.0, w = 16.0, red = 0xff.toByte(), blue = 0xff.toByte())
        //
        GL11.glDisable(GL11.GL_DEPTH_TEST)
        GL11.glMatrixMode(GL11.GL_PROJECTION)
        matrix.identity()
        matrix *= ydown
        proj.write(matrix = matrix)
        GL11.glLoadMatrixd(proj)
        GL11.glMatrixMode(GL11.GL_MODELVIEW)
        matrix.identity()
        view.write(matrix = matrix)
        GL11.glLoadMatrixd(view)
        drawRect(x = windowWidth / 2.0 - 2.0, y = windowHeight / 2.0 - 2.0, w = 4.0, green = 0xff.toByte())
        draw(atlas = atlas, text = String.format("%6.2f", fps))
        draw(atlas = atlas, y = 32.0 * 1, text = String.format("aX:%5.2f", angle.dX))
        draw(atlas = atlas, y = 32.0 * 2, text = String.format("aY:%5.2f", angle.dY))
        draw(atlas = atlas, y = 32.0 * 3, text = String.format("aZ:%5.2f", angle.dZ))
        draw(atlas = atlas, y = 32.0 * 4, text = String.format("x:%5.2f", camera.dX))
        draw(atlas = atlas, y = 32.0 * 5, text = String.format("y:%5.2f", camera.dY))
        draw(atlas = atlas, y = 32.0 * 6, text = String.format("z:%5.2f", camera.dZ))
        draw(atlas = atlas, y = 32.0 * 7, text = String.format("n:%5.2f", n))
        draw(atlas = atlas, y = 32.0 * 8, text = String.format("f:%5.2f", f))
        draw(atlas = atlas, y = 32.0 * 9, text = String.format("fov:%5.2f", fovY))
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
