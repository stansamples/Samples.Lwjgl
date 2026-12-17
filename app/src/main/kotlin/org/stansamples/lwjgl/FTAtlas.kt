package org.stansamples.lwjgl

internal class FTAtlas(
    val id: Int,
    val width: Int,
    val height: Int,
    val ascender: Long,
    val descender: Long,
    val glyphs: Map<Int, FTGlyph>,
)
