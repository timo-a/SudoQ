package de.sudoq.model.solverGenerator.FastSolver.BranchAndBound;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import de.sudoq.model.solverGenerator.RegressionBoards16;
import de.sudoq.model.sudoku.complexity.Complexity;

class Standard16x16RegressionTest {


    @Test
    @Timeout(value = 6, unit = TimeUnit.SECONDS)
    void r2(){

        FastBranchAndBound solver = new FastBranchAndBound(RegressionBoards16.loadR2(), Complexity.arbitrary);
        solver.solveAll();//todo test solveAll2 here too
    }
}
