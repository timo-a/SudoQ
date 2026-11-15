package de.sudoq.model.solverGenerator.patterncreation

import de.sudoq.model.solverGenerator.FastSolver.FastSolverFactory
import de.sudoq.model.solverGenerator.GenerationAlgo
import de.sudoq.model.sudoku.Cell
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.PositionMap
import de.sudoq.model.sudoku.SudokuBuilderNew
import de.sudoq.model.sudoku.SudokuUnderConstruction
import java.util.LinkedList
import java.util.Queue
import java.util.Random

class SudokuPatternCreator(val random: Random,
                           val sudoku: SudokuUnderConstruction,
                           val definedCells: MutableList<Position>,
                           val freeCells: MutableList<Position>) {

    /**
     * Anzahl aktuell definierter Felder
     */
//todo can this be static?
    fun createSudokuPattern(
        cellsToDefine: Int
    ): SudokuUnderConstruction {
        //A mapping from position to solution
        var solution: PositionMap<Int>
        val iteration = 0
        //System.out.println("Fields to define: "+fieldsToDefine);

        //define fields
        repeat(cellsToDefine + 1) { addDefinedCell() }
        var fieldsToDefineDynamic = cellsToDefine

        /* until a solution is found, remove 5 random fields and add new ones */
        var fs = FastSolverFactory.getSolver(sudoku.produceSudoku4Solving())
        while (!fs.hasSolution()) {
            //System.out.println("Iteration: "+(iteration++)+", defined Fields: "+definedFields.size());
            // Remove some fields, because sudoku could not be validated
            removeDefinedCells(5)

            // Define average number of fields
            while (definedCells.size < fieldsToDefineDynamic)
                if (addDefinedCell() == null
                ) //try to add field, if null returned i.e. nospace / invalid
                    removeDefinedCells(5) //remove 5 fields
            if (fieldsToDefineDynamic > 0 && random.nextFloat() < 0.2)
                fieldsToDefineDynamic-- //to avoid infinite loop slowly relax
            fs = FastSolverFactory.getSolver(sudoku.produceSudoku4Solving())
        }

        /* we found a solution i.e. a combination of nxn numbers that fulfill all constraints */

        /* not sure what's happening why tmp-save complexity? is it ever read? maybe in solveall?
           maybe this is from previous debugging, wanting to see if it's invalid here already

           solver.validate is definitely needed

           but the complexity is from the superclass `Sudoku`, SolverSudoku has its own `complexityValue`...
        */

        //PositionMap<Integer> solution2 = solver.getSudoku().getField();

        //solution is filled with correct solution
        solution = fs.solutions

        /* We have (validated) filled `solution` with the right values */

        // Create the sudoku template generated before
        val sub = SudokuBuilderNew(sudoku.sudokuType)
        for (p in GenerationAlgo.getPositions(sudoku))
            sub.addSolution(p, solution[p]) //fill in all solutions
        return sub.build()
    }
    /**
     * Anzahl aktuell definierter Felder
     */

    /**
     * Definiert ein weiteres Feld, sodass weiterhin Constraint Saturation
     * vorhanden ist. Die Position des definierten Feldes wird
     * zurückgegeben. Kann keines gefunden werden, so wird null
     * zurückgegeben.
     *
     * This method is to be used for initialization only, once a solution is found
     * please use addDefinedField2, with just chooses a free field to define
     * and assumes constraint saturation.
     *
     * @return Die Position des definierten Feldes oder null, falls keines
     * gefunden wurde
     */
    private fun addDefinedCell(): Position? {
        //TODO not sure what they do
        val xSize = sudoku.sudokuType.size.x
        val ySize = sudoku.sudokuType.size.y

        // Ein Array von Markierungen zum Testen, welches Felder belegt werden können
        /*true means marked, i.e. already defined or not part of the game e.g. 0,10 for samurai
         *false means can be added
         */
        val markings = Array(xSize) { BooleanArray(ySize) } //all false by default.


        //definierte Felder markieren
        for (p in definedCells) {
            markings[p.x][p.y] = true
        }

        /* avoids infitite while loop*/
        var count = definedCells.size

        //find random {@code Position} p
        var p: Position? = null
        while (p == null && count < xSize * ySize) {
            val x = random.nextInt(xSize)
            val y = random.nextInt(ySize)
            if (!sudoku.hasCell(Position.Companion[x, y])) { //position existiert nicht
                markings[x][y] = true
                count++
            } else if (!markings[x][y]) { //pos existiert und ist unmarkiert
                p = Position.Companion[x, y]
            }
        }
        checkNotNull(p)

        //construct a list of symbols starting at arbitrary point. there is no short way to do this without '%'
        val numSym = sudoku.sudokuType.numberOfSymbols
        val offset = random.nextInt(numSym)
        val symbols: Queue<Int> = LinkedList()
        for (i in 0 until numSym) symbols.add(i)
        for (i in 0 until offset)  //rotate offset times
            symbols.add(symbols.poll())

        //constraint-saturierende belegung suchen
        var valid = false
        for (s in symbols) {
            sudoku.getCell(p).setCurrentValue(s, false)
            //alle constraints saturiert?
            valid = sudoku.sudokuType.all { it.isSaturated(sudoku.produceSudoku4Solving()) }//todo

            if (!valid)
                sudoku.getCell(p).setCurrentValue(Cell.EMPTYVAL, false)


            if (valid) {
                definedCells.add(p)
                freeCells.remove(p) //if it's defined it is no longer free
                break
            }
        }
        if (!valid) p = null
        return p
    }

    /**
     * Tries `numberOfFieldsToRemove` times to remove a defined field
     * @param numberOfCellsToRemove number of fields to remove
     * @return list of removed positions
     */
    private fun removeDefinedCells(numberOfCellsToRemove: Int): List<Position> {
        return (0 until numberOfCellsToRemove).mapNotNull { removeDefinedCell() }
    }

    /**
     * Removes one of the defined fields (random selection)
     *
     * @return position of removed field or null is nothing there to remove
     */
    private fun removeDefinedCell(): Position? {
        if (definedCells.isEmpty()) return null
        val nr = random.nextInt(definedCells.size)
        val p = definedCells.removeAt(nr)
        sudoku.getCell(p).setCurrentValue(Cell.EMPTYVAL, false)
        freeCells.add(p)
        return p
    }
}