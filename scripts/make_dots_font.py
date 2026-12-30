#!/usr/bin/env python3
"""Draws design-nothing's modemade_dots.ttf: Modemade's own figures and capitals, five dots by seven.

Home screen widgets can't draw text themselves, so what Nothing shows in dots has to be a font there.
Android's running clock always writes 01:48. The font leaves out the first zero, as the player does.

    pip install fonttools==4.69.1
    python3 scripts/make_dots_font.py design-nothing/src/main/res/font/modemade_dots.ttf
"""
import math
import sys

from fontTools.feaLib.builder import addOpenTypeFeaturesFromString
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen

PITCH = 100
RADIUS = 42
ROWS = 7

GLYPHS = {
    "0": "01110 10001 10001 10001 10001 10001 01110",
    "1": "00100 01100 00100 00100 00100 00100 01110",
    "2": "01110 10001 00001 00010 00100 01000 11111",
    "3": "01110 10001 00001 00110 00001 10001 01110",
    "4": "00010 00110 01010 10010 11111 00010 00010",
    "5": "11111 10000 11110 00001 00001 10001 01110",
    "6": "00110 01000 10000 11110 10001 10001 01110",
    "7": "11111 00001 00010 00100 00100 01000 01000",
    "8": "01110 10001 10001 01110 10001 10001 01110",
    "9": "01110 10001 10001 01111 00001 00010 01100",
    ":": "0 0 1 0 1 0 0",
    "?": "01110 10001 00001 00010 00100 00000 00100",
    "A": "01110 10001 10001 11111 10001 10001 10001",
    "B": "11110 10001 10001 11110 10001 10001 11110",
    "C": "01110 10001 10000 10000 10000 10001 01110",
    "D": "11110 10001 10001 10001 10001 10001 11110",
    "E": "11111 10000 10000 11110 10000 10000 11111",
    "F": "11111 10000 10000 11110 10000 10000 10000",
    "G": "01110 10001 10000 10111 10001 10001 01110",
    "H": "10001 10001 10001 11111 10001 10001 10001",
    "I": "111 010 010 010 010 010 111",
    "J": "00111 00010 00010 00010 00010 10010 01100",
    "K": "10001 10010 10100 11000 10100 10010 10001",
    "L": "10000 10000 10000 10000 10000 10000 11111",
    "M": "10001 11011 10101 10101 10001 10001 10001",
    "N": "10001 11001 10101 10011 10001 10001 10001",
    "O": "01110 10001 10001 10001 10001 10001 01110",
    "P": "11110 10001 10001 11110 10000 10000 10000",
    "Q": "01110 10001 10001 10001 10101 10010 01101",
    "R": "11110 10001 10001 11110 10100 10010 10001",
    "S": "01111 10000 10000 01110 00001 00001 11110",
    "T": "11111 00100 00100 00100 00100 00100 00100",
    "U": "10001 10001 10001 10001 10001 10001 01110",
    "V": "10001 10001 10001 10001 10001 01010 00100",
    "W": "10001 10001 10001 10101 10101 11011 10001",
    "X": "10001 10001 01010 00100 01010 10001 10001",
    "Y": "10001 10001 01010 00100 00100 00100 00100",
    "Z": "11111 00001 00010 00100 01000 10000 11111",
}

# A zero before another figure and a colon goes, unless more of the time comes before it.
FEATURES = """
@figure = [d0 d1 d2 d3 d4 d5 d6 d7 d8 d9];
lookup drop { sub d0 by none; } drop;
feature calt {
    ignore sub [@figure colon] d0' @figure colon;
    sub d0' lookup drop @figure colon;
} calt;
"""


def glyph_name(char):
    return {":": "colon", "?": "question"}.get(char) or ("d" + char if char.isdigit() else char)


def dot(pen, x, y):
    sides = 8
    out = RADIUS / math.cos(math.pi / sides)
    on = [(round(x + RADIUS * math.cos(a)), round(y + RADIUS * math.sin(a))) for a in (-2 * math.pi * i / sides for i in range(sides))]
    off = [(round(x + out * math.cos(a)), round(y + out * math.sin(a))) for a in (-2 * math.pi * (i + 0.5) / sides for i in range(sides))]
    pen.moveTo(on[0])
    for i in range(sides):
        pen.qCurveTo(off[i], on[(i + 1) % sides])
    pen.closePath()


def main(path):
    order = [".notdef", "space", "none"]
    glyphs = {name: TTGlyphPen(None).glyph() for name in order}
    widths = {".notdef": 6 * PITCH, "space": 3 * PITCH, "none": 0}
    characters = {ord(" "): "space"}
    for char, drawing in GLYPHS.items():
        rows = drawing.split()
        pen = TTGlyphPen(None)
        for y, row in enumerate(rows):
            for x, lit in enumerate(row):
                if lit == "1":
                    dot(pen, (x + 0.5) * PITCH, (ROWS - y - 0.5) * PITCH)
        name = glyph_name(char)
        order.append(name)
        glyphs[name] = pen.glyph()
        widths[name] = (len(rows[0]) + 1) * PITCH
        characters[ord(char)] = name
        characters[ord(char.lower())] = name

    font = FontBuilder(ROWS * PITCH, isTTF=True)
    font.setupGlyphOrder(order)
    font.setupCharacterMap(characters)
    font.setupGlyf(glyphs)
    font.setupHorizontalMetrics({name: (widths[name], font.font["glyf"][name].xMin if glyphs[name].numberOfContours else 0) for name in order})
    font.setupHorizontalHeader(ascent=ROWS * PITCH, descent=0)
    font.setupNameTable({"familyName": "Modemade Dots", "styleName": "Regular", "copyright": "Copyright 2026 Greg King. MIT License."})
    font.setupOS2(sTypoAscender=ROWS * PITCH, sTypoDescender=0, usWinAscent=ROWS * PITCH, usWinDescent=0)
    font.setupPost()
    addOpenTypeFeaturesFromString(font.font, FEATURES)
    font.font["head"].created = font.font["head"].modified = 0
    font.font.recalcTimestamp = False
    font.save(path)


if __name__ == "__main__":
    main(sys.argv[1])
