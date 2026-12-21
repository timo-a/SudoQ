package de.sudoq.model.solverGenerator

import de.sudoq.model.testutils.PrettySudokuRepo
import de.sudoq.model.testutils.SudokuTypeRepo4Tests
import org.amshove.kluent.`should not be null`
import org.junit.jupiter.api.Test

class LoadTest2 {


    @Test
    fun loading() {
        val sudokuRepo = PrettySudokuRepo(SudokuTypeRepo4Tests())
        sudokuRepo.`should not be null`()

    }

}