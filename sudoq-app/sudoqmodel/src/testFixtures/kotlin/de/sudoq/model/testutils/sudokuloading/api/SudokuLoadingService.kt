package de.sudoq.model.testutils.sudokuloading.api

import de.sudoq.model.sudoku.Sudoku
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudoku16Repo
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudoku4Repo
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudoku9Repo
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudokuSamuraiRepo
import java.nio.file.Path

class SudokuLoadingService {

    private val PRETTY_FILENAME_REGEX = Regex("""^(4|9|16)_.*_(\d+)\.pretty$""")

    private val type16x16Repo = PrettySudoku16Repo()

    private val type9x9Repo = PrettySudoku9Repo()

    private val type4x4Repo = PrettySudoku4Repo()

    private val typeSamuraiRepo = PrettySudokuSamuraiRepo()

    fun readSudoku(path: Path, complexity: Complexity): Sudoku {
        val filename = path.fileName.toString()
        val matchResult = requireNotNull(PRETTY_FILENAME_REGEX.matchEntire(filename)) {
            "Filename '$filename' does not match expected pattern (4|9|16)_.*_<number>.pretty"
        }

        val (typeToken, numberToken) = matchResult.destructured
        return when (typeToken) {
            "4" -> type4x4Repo.readSudoku(path, complexity, numberToken.toInt())
            "9" -> type9x9Repo.readSudoku(path, complexity, numberToken.toInt())
            "16" -> type16x16Repo.readSudoku(path, complexity, numberToken.toInt())
            else -> {
                throw NotImplementedError("sudoku type cannot be derived from $filename")
            }
        }
    }

    fun readSudokuPattern(path: Path): String {
        val resourcePath = path.toString().replace('\\', '/')
        val inputStream = javaClass.classLoader.getResourceAsStream(resourcePath)
            ?: throw IllegalArgumentException("Resource not found: $resourcePath")
        return inputStream.bufferedReader().use { it.readText() }
    }

    @JvmOverloads
    fun readSudoku(
        pattern: String,
        type: SudokuTypes,
        complexity: Complexity = Complexity.arbitrary,
        id: Int
    ): Sudoku {
        return when (type) {
            SudokuTypes.standard4x4 -> type4x4Repo.readSudoku(pattern, complexity, id)
            SudokuTypes.standard9x9 -> type9x9Repo.readSudoku(pattern, complexity, id)
            SudokuTypes.standard16x16 -> type16x16Repo.readSudoku(pattern, complexity, id)
            else -> throw NotImplementedError("sudoku type $type is not implemented for pattern loading")
        }
    }
}
