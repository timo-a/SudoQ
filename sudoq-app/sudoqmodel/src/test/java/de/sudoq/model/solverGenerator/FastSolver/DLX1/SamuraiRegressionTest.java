package de.sudoq.model.solverGenerator.FastSolver.DLX1;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.file.Paths;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import de.sudoq.model.solverGenerator.FastSolver.DLX2.SamuraiSolver;
import de.sudoq.model.solverGenerator.FastSolver.FastSolver;
import de.sudoq.model.solverGenerator.solver.SolverSudoku;
import de.sudoq.model.sudoku.complexity.Complexity;
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes;
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService;

class SamuraiRegressionTest {

    private final SolverSudokuLoadingService sudokuLoadingService = new SolverSudokuLoadingService();

    @Test
    void samurai1() {
        SolverSudoku s = sudokuLoadingService.readSolverSudoku(
                Paths.get("persistence/solversudoku/samurai_regression1_2.pretty"),
                Complexity.arbitrary
        );
        FastSolver fs = new SamuraiSolver(s);
        assertTrue(fs.isAmbiguous());
    }

    @Test
    void samurai2() {
        SolverSudoku s = sudokuLoadingService.readSolverSudoku(
                Paths.get("persistence/solversudoku/samurai_regression1_3.pretty"),
                Complexity.arbitrary
        );
        FastSolver fs = new SamuraiSolver(s);
        assertTrue(fs.isAmbiguous());
    }

    @ParameterizedTest
    @MethodSource("samuraiAsFoundPatterns")
    void samuraiAsFound(String pattern) {
        SolverSudoku s = sudokuLoadingService.readSolverSudoku(pattern, SudokuTypes.samurai);
        FastSolver fs = new SamuraiSolver(s);
        assertTrue(fs.isAmbiguous());
    }

    static Stream<String> samuraiAsFoundPatterns() {
        SolverSudokuLoadingService service = new SolverSudokuLoadingService();
        String basePattern = service.readSolverSudokuPattern(
                Paths.get("persistence/solversudoku/samurai_regression1_1.pretty")
        );
        return IntStream.range(0, 9)
                .mapToObj(i -> permutePattern(basePattern, i));
    }

    private static String permutePattern(String pattern, int decreaseBy) {
        StringBuilder sb = new StringBuilder();
        for (char c : pattern.toCharArray()) {
            if (c >= '1' && c <= '9') {
                sb.append(decreaseBy(c, decreaseBy));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static char decreaseBy(char c, int decreaseBy) {
        int val = c - '1';//transform to start at 0
        int newVal = Math.floorMod(val - decreaseBy, 9);
        return (char) ('1' + newVal);
    }
}
