package de.sudoq.model.solverGenerator;

import java.nio.file.Paths;

import de.sudoq.model.solverGenerator.solver.SolverSudoku;
import de.sudoq.model.sudoku.complexity.Complexity;
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService;

public class RegressionBoards16 {

    private static SolverSudokuLoadingService sudokuLoadingService = new SolverSudokuLoadingService();

    public static SolverSudoku loadR2() {
        return sudokuLoadingService.readSolverSudoku(
                Paths.get("persistence/solversudoku/16_regression_1.pretty"), Complexity.easy);
    }

}
