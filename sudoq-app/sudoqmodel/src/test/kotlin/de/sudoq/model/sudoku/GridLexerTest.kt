package de.sudoq.model.sudoku

import de.sudoq.model.testutils.sudokuloading.impl.GridLexer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class GridLexerTest {

    private val lexer = GridLexer()

    @Test
    fun `parses 16x16 grid with 4x4 blocks`() {
        val input = """
            9  1  .  3 | .  .  .  . | .  6  .  . | .  7  4  .
            .  A  .  . | 9  .  B  . | 3  .  7  . | C  .  G  .
            .  .  7  . | 2  E  .  1 | .  .  .  D | .  .  9  .
            .  .  .  . | 3  4  .  . | .  .  .  . | 8  .  B  .
            -----------+------------+------------+-----------
            1  .  C  E | .  .  .  . | 2  4  .  . | A  B  .  .
            .  .  G  . | 6  8  .  B | .  .  .  . | .  .  C  .
            3  2  .  7 | G  .  A  9 | E  .  C  . | .  .  .  4
            .  .  .  . | .  .  .  2 | .  .  A  . | .  .  .  9
            -----------+------------+------------+-----------
            E  .  .  9 | .  .  .  G | .  .  .  . | .  .  A  B
            C  .  .  . | 5  7  .  4 | .  .  1  . | .  .  E  8
            .  B  .  2 | D  .  .  . | .  9  3  . | .  .  .  .
            4  .  .  D | .  .  .  3 | .  7  .  E | .  C  .  .
            -----------+------------+------------+-----------
            .  E  D  4 | 8  G  .  . | 1  .  6  . | .  .  .  .
            .  .  .  . | .  .  .  . | .  .  .  . | .  .  .  D
            5  .  2  C | .  .  D  7 | .  .  .  . | B  .  .  .
            .  .  .  F | .  .  3  . | .  2  .  . | .  4  5  .
        """.trimIndent()

        val result = lexer.parse(input, gridWidth = 16)

        assertEquals(16, result.cells.size)
        assertEquals(16, result.cells[0].size)

        assertEquals("9", result.cells[0][0])
        assertEquals("1", result.cells[0][1])
        assertEquals(".", result.cells[0][2])
        assertEquals("3", result.cells[0][3])

        assertEquals("A", result.cells[1][1])
        assertEquals("B", result.cells[1][6])
        assertEquals("C", result.cells[1][12])
        assertEquals("G", result.cells[1][14])
        assertEquals("F", result.cells[15][3])
    }

    @Test
    fun `parses 9x9 grid with 3x3 blocks`() {
        val input = """
            9   8    4  |  .2   .7  3   |  .3   6    5
            3   .7   2  |  5    .1  .6  |  .9   4    .8
            .5  .6   1  |  9    .8  4   |  3    .7   2
            ------------+---------------+--------------
            .8  .5   6  |  .4   9   7   |  2    3    .8
            .7  .4   3  |  6    .4  2   |  5    .8   .9
            2   4    9  |  .8   3   5   |  6    1    .7
            ------------+---------------+--------------
            1   9    5  |  7    6   8   |  4    2    3
            4   2    7  |  3    5   1   |  8    9    6
            6   3    8  |  .4   2   9   |  7    5    1
        """.trimIndent()

        val result = lexer.parse(input, gridWidth = 9)

        assertEquals(9, result.cells.size)

        assertEquals("9", result.cells[0][0])
        assertEquals(".2", result.cells[0][3])
        assertEquals("3", result.cells[0][5])
    }

    @Test
    fun `throws IllegalArgumentException when block row line count does not match block size`() {
        val input = """
            .6  .6 | .6  .6
            56  56 | 56  56
            BC  BC | BC  BC
            -------+-------
            .6  .6 | .6  .6
            56  56 | 56  56
            BC  BC | BC  BC
        """.trimIndent()

        assertThrows(IllegalArgumentException::class.java) {
            lexer.parse(input, gridWidth = 4)
        }
    }

    @Test
    fun `throws IllegalArgumentException when data line pipes do not match separator plusses`() {
        val input = """
            .6  .6  | .6  .6
            --------+-------
            .6  .6  | .6  .6
        """.trimIndent()

        assertThrows(IllegalArgumentException::class.java) {
            lexer.parse(input, gridWidth = 4)
        }
    }

    @Test
    fun `throws IllegalArgumentException when cell starts with invalid character`() {
        val input = """
            Z  1  .  3 | .  .  .  . | .  6  .  . | .  7  4  .
            .  A  .  . | 9  .  B  . | 3  .  7  . | C  .  G  .
            .  .  7  . | 2  E  .  1 | .  .  .  D | .  .  9  .
            .  .  .  . | 3  4  .  . | .  .  .  . | 8  .  B  .
            -----------+------------+------------+-----------
            1  .  C  E | .  .  .  . | 2  4  .  . | A  B  .  .
            .  .  G  . | 6  8  .  B | .  .  .  . | .  .  C  .
            3  2  .  7 | G  .  A  9 | E  .  C  . | .  .  .  4
            .  .  .  . | .  .  .  2 | .  .  A  . | .  .  .  9
            -----------+------------+------------+-----------
            E  .  .  9 | .  .  .  G | .  .  .  . | .  .  A  B
            C  .  .  . | 5  7  .  4 | .  .  1  . | .  .  E  8
            .  B  .  2 | D  .  .  . | .  9  3  . | .  .  .  .
            4  .  .  D | .  .  .  3 | .  7  .  E | .  C  .  .
            -----------+------------+------------+-----------
            .  E  D  4 | 8  G  .  . | 1  .  6  . | .  .  .  .
            .  .  .  . | .  .  .  . | .  .  .  . | .  .  .  D
            5  .  2  C | .  .  D  7 | .  .  .  . | B  .  .  .
            .  .  .  F | .  .  3  . | .  2  .  . | .  4  5  .
        """.trimIndent()

        assertThrows(IllegalArgumentException::class.java) {
            lexer.parse(input, gridWidth = 16)
        }
    }

    @Test
    fun `throws IllegalArgumentException when separator lines are not identical`() {
        val input = """
            .6  .6 | .6  .6
            -------+-------
            .6  .6 | .6  .6
            -------+------x
            .6  .6 | .6  .6
        """.trimIndent()

        assertThrows(IllegalArgumentException::class.java) {
            lexer.parse(input, gridWidth = 4)
        }
    }
}
