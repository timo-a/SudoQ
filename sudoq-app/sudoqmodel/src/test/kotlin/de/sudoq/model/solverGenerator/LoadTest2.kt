package de.sudoq.model.solverGenerator

import de.sudoq.model.testutils.sudokuloading.api.SudokuTypeRepo4Tests
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudokuRepo
import org.amshove.kluent.`should not be null`
import org.junit.jupiter.api.Test

class LoadTest2 {


    @Test
    fun loading() {
        val sudokuRepo = PrettySudokuRepo(SudokuTypeRepo4Tests())
        sudokuRepo.`should not be null`()

    }

}