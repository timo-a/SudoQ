package de.sudoq.model.solverGenerator.FastSolver;

import static de.sudoq.model.sudoku.CellMapperKt.map;
import static de.sudoq.model.sudoku.CellMapperKt.mapToOptional;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.nio.file.Paths;

import de.sudoq.model.solverGenerator.GenerationAlgo;
import de.sudoq.model.sudoku.Cell;
import de.sudoq.model.sudoku.Position;
import de.sudoq.model.sudoku.PositionMap;
import de.sudoq.model.sudoku.Sudoku;
import de.sudoq.model.sudoku.SudokuBuilderNew;
import de.sudoq.model.sudoku.SudokuUnderConstruction;
import de.sudoq.model.sudoku.complexity.Complexity;
import de.sudoq.model.testutils.sudokuloading.api.SudokuTypeRepo4Tests;
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudokuRepo;


class SudokuTest {

    private static SudokuTypeRepo4Tests sudokuTypeRepo = new SudokuTypeRepo4Tests();

    private PrettySudokuRepo sudokuRepo = new PrettySudokuRepo(sudokuTypeRepo);

    //todo this test doesn't have any assertions...
    @Test
    void solveSudoku() {
        Path sudokuPath = Paths.get("persistence/sudoku/9_lockedCandidates_1.pretty");
        Sudoku s_ = sudokuRepo.read(sudokuPath, Complexity.easy);
        SudokuUnderConstruction s = new SudokuUnderConstruction(-1, s_.getSudokuType(), s_.getComplexity(), mapToOptional(s_.getCells()));
        System.out.println(s);
        FastSolver fs = FastSolverFactory.getSolver(s_);

        if (fs.hasSolution()) {
            System.out.println("Fast finds solution");
            //System.out.println("Fast finds solution");
            PositionMap<Integer> solution = fs.getSolutions();
            SudokuBuilderNew sub = new SudokuBuilderNew(s.getSudokuType());
            for(Position p : GenerationAlgo.getPositions(s)) {
			    if (solution.get(p) < 0)
			        System.out.println("hier");
                sub.addSolution(p, solution.get(p));//fill in all solutions
            }
			SudokuUnderConstruction sudoku = sub.build();
            for (Position p: GenerationAlgo.getPositions(sudoku)) {
                Cell f = map(sudoku.getCell(p));
                f.setCurrentValue(f.getSolution());
            }
			System.out.println(sudoku );
        }


        //fs = new BranchAndBoundSolver(s);
        //System.out.println(fs.hasSolution());
    }


}
