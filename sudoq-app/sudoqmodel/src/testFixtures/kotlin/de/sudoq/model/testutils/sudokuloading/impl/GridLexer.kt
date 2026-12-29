package de.sudoq.model.testutils.sudokuloading.impl

import kotlin.math.sqrt

/**
 * Lexer for Sudoku grid strings (e.g., .pretty format).
 *
 * Supports 2x2 (4 blocks), 3x3 (9 blocks), and 4x4 (16 blocks) grid configurations,
 * where gridWidth determines the number of blocks and total cells per row/column.
 *
 * Blocks are separated horizontally by lines containing '-' and '+' and vertically by '|'.
 * Inside each block are as many cells as there are blocks. Cells are separated by spaces.
 * Every cell must start with '.' or a character in [1-9,A-G].
 *
 * todo can a parser generator be used, like antlr?
 */
class GridLexer {

    data class Result(
        val cells: List<List<String>> // gridWidth x gridWidth grid of cell strings
    )

    /**
     * Parses the given grid string into a [Result].
     *
     * @param input raw grid text (e.g., .pretty format)
     * @param gridWidth width of the grid in cells / total block count (e.g., 4, 9, or 16)
     * @return [Result] containing grid parameters and parsed cell strings
     * @throws IllegalArgumentException if input fails validation or does not match grid layout
     */
    fun parse(input: String, gridWidth: Int): Result {
        require(input.isNotBlank()) { "Input grid string must not be blank" }
        require(gridWidth in setOf(4, 9, 16)) {
            "Invalid gridWidth $gridWidth. Must be 4, 9, or 16."
        }

        val blockSize = sqrt(gridWidth.toDouble()).toInt()

        val lines = input.lines().map { it.trimEnd() }

        val separatorLines = lines.filter { isSeparatorLine(it) }
        val dataLines = lines.filter { line ->
            line.isNotBlank() && !isSeparatorLine(line)
        }

        require(dataLines.isNotEmpty()) { "No valid data lines found in input" }

        validateSeparatorLines(separatorLines, dataLines)

        // Separate data lines into block rows
        val blockRowSegments = partitionDataLinesIntoBlockRows(lines, dataLines, blockSize)
        require(blockRowSegments.size == blockSize) {
            "Expected $blockSize block rows, but found ${blockRowSegments.size}"
        }

        val grid = mutableListOf<List<String>>()

        for (blockRowLines in blockRowSegments) {
            require(blockRowLines.size == blockSize) {
                "Block row has ${blockRowLines.size} lines, expected exactly $blockSize"
            }

            for (line in blockRowLines) {
                val tokens = parseLineTokens(line, blockSize, gridWidth)
                tokens.forEach { validateCell(it) }
                grid.add(tokens)
            }
        }

        require(grid.size == gridWidth) {
            "Expected $gridWidth total cell rows, but parsed ${grid.size}"
        }

        return Result(grid)
    }

    private fun validateSeparatorLines(separatorLines: List<String>, dataLines: List<String>) {
        require(separatorLines.isNotEmpty())

        val firstSeparator = separatorLines.first()
        require(separatorLines.all { it == firstSeparator }) {
            "All separator lines must be identical"
        }

        val plusIndices = firstSeparator.mapIndexedNotNull { index, char ->
            if (char == '+') index else null
        }

        for (dataLine in dataLines) {
            val pipeIndices = dataLine.mapIndexedNotNull { index, char ->
                if (char == '|') index else null
            }
            require(pipeIndices == plusIndices) {
                "Pipe '|' positions in data line '$dataLine' ($pipeIndices) must match '+' positions in separator lines ($plusIndices)"
            }
        }
    }

    private fun isSeparatorLine(line: String): Boolean {
        val trimmed = line.trim()
        return trimmed.isNotEmpty() && trimmed.all { it == '-' || it == '+' || it.isWhitespace() }
    }

    private fun partitionDataLinesIntoBlockRows(
        allLines: List<String>,
        dataLines: List<String>,
        blockSize: Int
    ): List<List<String>> {
        val hasSeparatorLines = allLines.any { isSeparatorLine(it) }

        if (!hasSeparatorLines) {
            require(dataLines.size % blockSize == 0) {
                "Total data lines (${dataLines.size}) is not divisible by block size $blockSize"
            }
            val chunkSize = dataLines.size / blockSize
            return dataLines.chunked(chunkSize)
        }

        val nonBlankLines = allLines.filter { it.isNotBlank() }
        return nonBlankLines.splitBy { isSeparatorLine(it) }
    }

    private fun <T> List<T>.splitBy(predicate: (T) -> Boolean): List<List<T>> {
        val result = mutableListOf<List<T>>()
        var currentGroup = mutableListOf<T>()

        for (item in this) {
            if (predicate(item)) {
                if (currentGroup.isNotEmpty()) {
                    result.add(currentGroup)
                    currentGroup = mutableListOf()
                }
            } else {
                currentGroup.add(item)
            }
        }
        if (currentGroup.isNotEmpty()) {
            result.add(currentGroup)
        }

        return result
    }

    private fun parseLineTokens(line: String, blockSize: Int, gridWidth: Int): List<String> {
        val blockSections = line.split("|")
        require(blockSections.size == blockSize) {
            "Line '$line' has ${blockSections.size} block sections separated by '|', expected $blockSize"
        }

        val tokens = mutableListOf<String>()
        for (section in blockSections) {
            val sectionTokens = section.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
            require(sectionTokens.size == blockSize) {
                "Block section '$section' contains ${sectionTokens.size} cells, expected $blockSize"
            }
            tokens.addAll(sectionTokens)
        }

        require(tokens.size == gridWidth) {
            "Line '$line' parsed into ${tokens.size} tokens, expected $gridWidth"
        }

        return tokens
    }

    private fun validateCell(cell: String) {
        require(cell.isNotBlank()) { "Cell content must not be blank" }

        val firstChar = cell.first()

        val isValid = firstChar == '.'
                || firstChar in '1'..'9'
                || firstChar in 'A'..'G'
        require(isValid) {
            "Cell '$cell' must start with '.' or a character in [1-9,A-G], but started with '$firstChar'"
        }
    }
}
