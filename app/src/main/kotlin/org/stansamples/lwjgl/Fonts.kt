package org.stansamples.lwjgl

import org.lwjgl.opengl.GL11
import org.lwjgl.system.MemoryStack.stackPush
import org.lwjgl.util.freetype.FT_Face
import org.lwjgl.util.freetype.FreeType
import org.lwjgl.util.freetype.FreeType.FT_Done_Face
import org.lwjgl.util.freetype.FreeType.FT_Done_FreeType
import org.lwjgl.util.freetype.FreeType.FT_Init_FreeType
import org.lwjgl.util.freetype.FreeType.FT_Load_Char
import org.lwjgl.util.freetype.FreeType.FT_New_Memory_Face
import org.lwjgl.util.freetype.FreeType.FT_Set_Pixel_Sizes
import java.nio.ByteBuffer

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

internal fun font(name: String, fontHeight: Int): FTAtlas {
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
        val size = ftFace.size() ?: TODO("")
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

internal fun draw(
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
