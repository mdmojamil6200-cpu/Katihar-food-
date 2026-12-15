package com.example.util

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code Model 2 encoder (ECC Level L, Byte mode, Versions 1..6).
 * Supports payloads up to 134 UTF-8 bytes with zero external dependencies.
 */
object QrCodeGenerator {
    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val dataCodewords: Int,
        val ecCodewordsPerBlock: Int,
        val blocks: Int,
        val alignmentCenters: IntArray
    )

    private val versions = listOf(
        VersionSpec(1, 21, 19, 7, 1, intArrayOf()),
        VersionSpec(2, 25, 34, 10, 1, intArrayOf(6, 18)),
        VersionSpec(3, 29, 55, 15, 1, intArrayOf(6, 22)),
        VersionSpec(4, 33, 80, 20, 1, intArrayOf(6, 26)),
        VersionSpec(5, 37, 108, 26, 1, intArrayOf(6, 30)),
        VersionSpec(6, 41, 136, 18, 2, intArrayOf(6, 34))
    )

    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return gfExp[gfLog[a] + gfLog[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val factor = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], factor)
            }
            poly = next
        }
        return poly
    }

    private fun rsComputeEc(data: IntArray, ecLen: Int): IntArray {
        val gen = rsGeneratorPoly(ecLen)
        val res = IntArray(ecLen)
        for (b in data) {
            val factor = b xor res[0]
            System.arraycopy(res, 1, res, 0, ecLen - 1)
            res[ecLen - 1] = 0
            for (j in 0 until ecLen) {
                res[j] = res[j] xor gfMul(gen[j + 1], factor)
            }
        }
        return res
    }

    fun encode(text: String): Array<BooleanArray>? {
        val bytes = text.toByteArray(Charsets.UTF_8)
        val spec = versions.firstOrNull { bytes.size <= it.dataCodewords - 2 } ?: return null

        // Build bit stream: Byte mode (0100), 8-bit length, payload, terminator, pad bytes
        val bits = ArrayList<Int>(spec.dataCodewords * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        appendBits(0b0100, 4)
        appendBits(bytes.size, 8)
        for (b in bytes) {
            appendBits(b.toInt() and 0xFF, 8)
        }
        val totalDataBits = spec.dataCodewords * 8
        val terminator = minOf(4, totalDataBits - bits.size)
        appendBits(0, terminator)
        while (bits.size % 8 != 0) bits.add(0)
        var padToggle = true
        while (bits.size < totalDataBits) {
            appendBits(if (padToggle) 0xEC else 0x11, 8)
            padToggle = !padToggle
        }

        val dataCodewords = IntArray(spec.dataCodewords) { idx ->
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or bits[idx * 8 + b]
            }
            v
        }

        val blockDataSize = spec.dataCodewords / spec.blocks
        val dataBlocks = Array(spec.blocks) { b ->
            dataCodewords.copyOfRange(b * blockDataSize, (b + 1) * blockDataSize)
        }
        val ecBlocks = Array(spec.blocks) { b ->
            rsComputeEc(dataBlocks[b], spec.ecCodewordsPerBlock)
        }

        val finalBytes = ArrayList<Int>(spec.dataCodewords + spec.blocks * spec.ecCodewordsPerBlock)
        for (i in 0 until blockDataSize) {
            for (b in 0 until spec.blocks) finalBytes.add(dataBlocks[b][i])
        }
        for (i in 0 until spec.ecCodewordsPerBlock) {
            for (b in 0 until spec.blocks) finalBytes.add(ecBlocks[b][i])
        }

        val n = spec.size
        val isFunction = Array(n) { BooleanArray(n) }
        val baseModules = Array(n) { BooleanArray(n) }

        fun setFunc(r: Int, c: Int, dark: Boolean) {
            baseModules[r][c] = dark
            isFunction[r][c] = true
        }

        fun drawFinder(top: Int, left: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val r = top + dr
                    val c = left + dc
                    if (r !in 0 until n || c !in 0 until n) continue
                    val dark = dr in 0..6 && dc in 0..6 &&
                        (dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4))
                    setFunc(r, c, dark)
                }
            }
        }

        fun drawAlignment(centerR: Int, centerC: Int) {
            for (dr in -2..2) {
                for (dc in -2..2) {
                    val dark = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
                    setFunc(centerR + dr, centerC + dc, dark)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, n - 7)
        drawFinder(n - 7, 0)

        for (r in spec.alignmentCenters) {
            for (c in spec.alignmentCenters) {
                if (!isFunction[r][c]) drawAlignment(r, c)
            }
        }

        // Timing patterns
        for (i in 8 until n - 8) {
            if (!isFunction[6][i]) setFunc(6, i, i % 2 == 0)
            if (!isFunction[i][6]) setFunc(i, 6, i % 2 == 0)
        }

        // Dark module & reserve format info strips
        setFunc(n - 8, 8, true)
        for (i in 0..8) {
            if (i != 6) {
                isFunction[8][i] = true
                isFunction[i][8] = true
            }
        }
        for (i in n - 8 until n) isFunction[8][i] = true
        for (i in n - 7 until n) isFunction[i][8] = true

        // Place data bits in zig-zag columns
        val allBits = ArrayList<Int>(finalBytes.size * 8)
        for (cw in finalBytes) {
            for (b in 7 downTo 0) allBits.add((cw ushr b) and 1)
        }
        var bitIdx = 0
        var upward = true
        var col = n - 1
        while (col > 0) {
            if (col == 6) col--
            for (step in 0 until n) {
                val r = if (upward) n - 1 - step else step
                for (dc in 0..1) {
                    val c = col - dc
                    if (!isFunction[r][c]) {
                        val bit = if (bitIdx < allBits.size) allBits[bitIdx++] else 0
                        baseModules[r][c] = bit == 1
                    }
                }
            }
            upward = !upward
            col -= 2
        }

        // Evaluate masks 0..7 and pick lowest penalty
        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        var bestGrid = baseModules

        for (mask in 0..7) {
            val grid = Array(n) { r ->
                BooleanArray(n) { c ->
                    if (isFunction[r][c]) baseModules[r][c]
                    else baseModules[r][c] xor maskBit(mask, r, c)
                }
            }
            applyFormatBits(grid, mask)
            val p = computePenalty(grid)
            if (p < bestPenalty) {
                bestPenalty = p
                bestMask = mask
                bestGrid = grid
            }
        }
        applyFormatBits(bestGrid, bestMask)
        return bestGrid
    }

    private fun maskBit(mask: Int, r: Int, c: Int): Boolean = when (mask) {
        0 -> (r + c) % 2 == 0
        1 -> r % 2 == 0
        2 -> c % 3 == 0
        3 -> (r + c) % 3 == 0
        4 -> ((r / 2) + (c / 3)) % 2 == 0
        5 -> (r * c) % 2 + (r * c) % 3 == 0
        6 -> ((r * c) % 2 + (r * c) % 3) % 2 == 0
        else -> ((r + c) % 2 + (r * c) % 3) % 2 == 0
    }

    private fun applyFormatBits(grid: Array<BooleanArray>, mask: Int) {
        val n = grid.size
        // ECC L = 01
        val data = (0b01 shl 3) or mask
        var rem = data shl 10
        for (i in 14 downTo 10) {
            if (((rem ushr i) and 1) != 0) {
                rem = rem xor (0x537 shl (i - 10))
            }
        }
        val format = ((data shl 10) or rem) xor 0x5412

        for (i in 0..5) grid[8][i] = ((format ushr (14 - i)) and 1) == 1
        grid[8][7] = ((format ushr 8) and 1) == 1
        grid[8][8] = ((format ushr 7) and 1) == 1
        grid[7][8] = ((format ushr 6) and 1) == 1
        for (i in 0..5) grid[5 - i][8] = ((format ushr (5 - i)) and 1) == 1

        for (i in 0..6) grid[n - 1 - i][8] = ((format ushr (14 - i)) and 1) == 1
        for (i in 0..7) grid[8][n - 8 + i] = ((format ushr (7 - i)) and 1) == 1
    }

    private fun computePenalty(grid: Array<BooleanArray>): Int {
        val n = grid.size
        var penalty = 0
        for (r in 0 until n) {
            var run = 1
            for (c in 1 until n) {
                if (grid[r][c] == grid[r][c - 1]) run++ else {
                    if (run >= 5) penalty += 3 + (run - 5)
                    run = 1
                }
            }
            if (run >= 5) penalty += 3 + (run - 5)
        }
        for (c in 0 until n) {
            var run = 1
            for (r in 1 until n) {
                if (grid[r][c] == grid[r - 1][c]) run++ else {
                    if (run >= 5) penalty += 3 + (run - 5)
                    run = 1
                }
            }
            if (run >= 5) penalty += 3 + (run - 5)
        }
        for (r in 0 until n - 1) {
            for (c in 0 until n - 1) {
                val color = grid[r][c]
                if (grid[r][c + 1] == color && grid[r + 1][c] == color && grid[r + 1][c + 1] == color) {
                    penalty += 3
                }
            }
        }
        return penalty
    }
}

@Composable
fun QrCodeView(
    payload: String,
    modifier: Modifier = Modifier,
    moduleColor: Color = Color(0xFF1C1917),
    backgroundColor: Color = Color.White
) {
    val matrix = remember(payload) { QrCodeGenerator.encode(payload) }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .padding(12.dp)
    ) {
        val grid = matrix ?: return@Canvas
        val n = grid.size
        val cellSize = minOf(size.width, size.height) / n
        val offsetX = (size.width - cellSize * n) / 2f
        val offsetY = (size.height - cellSize * n) / 2f

        for (r in 0 until n) {
            for (c in 0 until n) {
                if (grid[r][c]) {
                    drawRect(
                        color = moduleColor,
                        topLeft = Offset(offsetX + c * cellSize, offsetY + r * cellSize),
                        size = Size(cellSize + 0.5f, cellSize + 0.5f)
                    )
                }
            }
        }
    }
}
