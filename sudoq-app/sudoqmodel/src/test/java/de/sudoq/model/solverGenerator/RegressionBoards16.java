package de.sudoq.model.solverGenerator;

import java.nio.file.Paths;

import de.sudoq.model.solverGenerator.solver.SolverSudoku;
import de.sudoq.model.sudoku.complexity.Complexity;
import de.sudoq.model.testutils.PrettySudoku16Repo;
import de.sudoq.model.testutils.SudokuTypeRepo4Tests;

public class RegressionBoards16 {

    private static SudokuTypeRepo4Tests sudokuTypeRepo = new SudokuTypeRepo4Tests();

    private static PrettySudoku16Repo sudokuRepo = new PrettySudoku16Repo(sudokuTypeRepo);


    public static SolverSudoku loadR2() {
        return sudokuRepo.readSolverSudoku(Paths.get("persistence/solversudoku/16_regression_1.pretty"), Complexity.easy);

    }

}
