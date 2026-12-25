package de.sudoq.model.solverGenerator.solver

import de.sudoq.model.solverGenerator.Generator
import de.sudoq.model.solverGenerator.solver.BranchingPool.Branching
import de.sudoq.model.sudoku.CandidateSet
import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Constraint
import de.sudoq.model.sudoku.IntermediateSudoku
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.PositionMap
import de.sudoq.model.sudoku.ReadableCells
import de.sudoq.model.sudoku.Sudoku
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuType
import de.sudoq.model.sudoku.toCellWithOptionalSolution
import java.util.BitSet
import java.util.Stack

/**
 * Eine für den Lösungsalgorithmus optimierte und erweiterte Sudoku Klasse
 */
class SolverSudoku : Iterable<CellWithOptionalSolution>, IntermediateSudoku<CellWithOptionalSolution>, ReadableCells {

    var complexity: Complexity? //todo is it ever used?

    /**
     * A list of all [Position]s in this sudoku
     */
    var positions: MutableList<Position>
        private set

    /**
     * Maps each [Position]s in this sudoku to a list of Constraints, that contain it
     */
    var constraints: PositionMap<ArrayList<Constraint>>
         private set

    /**
     * Mappt die Positionen auf ein BitSet, welches die Kandidaten für dieses Feld nach jedem
     * Branching-Schritt repräsentiert
     */
    private var currentCandidates: PositionMap<CandidateSet>

    /**
     * Speichert die Positionen an denen gebrancht wurde. (implizit in den einzelnen branchings )
     * TODO warum nehmen wir nicht branchPool.usedBranchings?
     */
    private val branchings: Stack<Branching> = Stack()

    /**
     * Der BranchingPool zum Verwalten der Branchings.
     */
    private var branchPool: BranchingPool? = null

    /**
     * Der PositionMapPool zum Verwalten der für das Branching benötigten PositionMaps.
     */
    private var positionPool: PositionMapPool? = null
    /**
     * Gibt die Schwierigkeit dieses Sudokus zurück.
     *
     * @return Die Schwierigkeit dieses Sudokus
     */
    /**
     * Die Summe der Schwierigkeit aller auf diesem Sudoku ausgeführten Operationen zum Lösen
     */
    var complexityValue = 0
        private set

    enum class Initialization {
        NEW_CANDIDATES, USE_EXISTING
    }

    /**
     * Instanziiert ein neues SolverSudoku, welches sich auf das spezifizierte Sudoku bezieht.
     *
     * @param sudoku
     * Das Sudoku das zu dem dieses SolverSudoku gehört
     * Parameter and created object will be different objects with independent values,
     * can be modified independently
     */
    constructor(sudoku: Sudoku) : this(sudoku, Initialization.NEW_CANDIDATES)

    /**
     * Instanziiert ein neues SolverSudoku, welches sich auf das spezifizierte Sudoku bezieht.
     * the passed sudoku is neither modified nor stored
     *
     * @param sudoku
     * Das Sudoku das zu dem dieses SolverSudoku gehört
     * Parameter and created object will be different objects with independent values,
     * can be modified independently
     * @param mode
     * The initialization mode
     */
    constructor(sudoku: Sudoku, mode: Initialization) : super(sudoku.sudokuType) {
        complexity = sudoku.complexity //transfer complexity as well

        // initialize the list of positions
        //this.positions = new ArrayList<>(fields.keySet());
        //positions = ArrayList(cells!!.keys) //for debugging we need the same as once

        // For debugging, we need predictable order
        positions = Generator.getPositions(sudoku).toMutableList() //TODO remove again


        // initialize new SolverSudoku with the fields of the specified one
        for (p in positions)
            cells[p] = sudoku.getCell(p).toCellWithOptionalSolution()

        // initialize the constraints lists for each position and the initial
        // candidates for each field
        constraints = PositionMap.Builder<ArrayList<Constraint>>(sudokuType.size).from(positions) { _ -> ArrayList() }


        //if we were functional
        //this.constraints = new PositionMap<>(this.getSudokuType().getSize());
        //this.positions.stream().forEach(p -> this.constraints.put(p, new ArrayList<>()));

        // add the constraints each position belongs to the list
        val allConstraints: Iterable<Constraint> = sudoku.sudokuType
        for (constr in allConstraints)
            for (pos in constr.getPositions())
                constraints[pos].add(constr)

        // initialize the candidates map
        positionPool = PositionMapPool(sudokuType.size, positions)
        branchPool = BranchingPool()
        currentCandidates = positionPool!!.positionMap

        // initialize the candidate lists
        when (mode) {
            Initialization.NEW_CANDIDATES -> resetCandidates()
            Initialization.USE_EXISTING ->                //solverSudoku's fields take the candidates/notes from sudoku
                for (p in positions)
                    if (sudoku.getCell(p).isNotSolved) {
                        for (i in sudokuType.symbolIterator)
                            if (sudoku.getCell(p).isNoteSet(i) != currentCandidates[p][i])
                                currentCandidates[p].flip(i)
                    }
        }
    }
    constructor(sudokuType: SudokuType, complexity: Complexity,
                positionMap: PositionMap<CellWithOptionalSolution>,
                mode: Initialization) : super(sudokuType) {
        this.complexity = complexity //transfer complexity as well

        // initialize the list of positions
        //this.positions = new ArrayList<>(fields.keySet());
        //positions = ArrayList(cells!!.keys) //for debugging we need the same as once

        // For debugging, we need predictable order
        positions = sudokuType.validPositions.toMutableList() //TODO remove again


        // initialize new SolverSudoku with the fields of the specified one
        for (p in positions)
            cells[p] = positionMap[p]

        // initialize the constraints lists for each position and the initial
        // candidates for each field
        constraints = PositionMap.Builder<ArrayList<Constraint>>(sudokuType.size).from(positions) { _ -> ArrayList() }


        //if we were functional
        //this.constraints = new PositionMap<>(this.getSudokuType().getSize());
        //this.positions.stream().forEach(p -> this.constraints.put(p, new ArrayList<>()));

        // add the constraints each position belongs to the list
        val allConstraints: Iterable<Constraint> = sudokuType
        for (constr in allConstraints)
            for (pos in constr.getPositions())
                constraints[pos].add(constr)

        // initialize the candidates map
        positionPool = PositionMapPool(sudokuType.size, positions)
        branchPool = BranchingPool()
        currentCandidates = positionPool!!.positionMap

        // initialize the candidate lists
        when (mode) {
            Initialization.NEW_CANDIDATES -> resetCandidates()
            Initialization.USE_EXISTING ->                //solverSudoku's fields take the candidates/notes from sudoku
                for (p in positions)
                    if (positionMap[p].isNotSolved) {
                        for (i in sudokuType.symbolIterator)
                            if (positionMap[p].isNoteSet(i) != currentCandidates[p][i])
                                currentCandidates[p].flip(i)
                    }
        }
    }

    /**
     * Setzt die Kandidatenlisten aller Felder zurück, sodass alle Kandidatenlisten komplett befüllt sind. "Komplett"
     * wird anhand des größten Constraints in dem sich dieses Feld befindet bemessen. Anschließend werden die
     * Kandidatenlisten bzgl. ConstraintSaturation upgedatet.
     */
    fun resetCandidates() {
        complexityValue = 0

        // delete the branchings
        branchPool!!.recycleAllBranchings()
        positionPool!!.returnAll()
        branchings.clear()
        currentCandidates = positionPool!!.positionMap

        // set the candidate lists of all unsolved cells to 'all possible'
        positions.filter { position -> cells[position]!!.isNotSolved }
            .map(currentCandidates::get)
            .forEach { candidateSet -> candidateSet[0, sudokuType.numberOfSymbols] = true }

        updateCandidates()
    }

    /**
     * Initialisiert einen neuen Zweig, indem der aktuelle Stand der Kandidatenlisten kopiert und auf den
     * Branching-Stack gepusht wird. Der Branch wird an der spezifizierten Position vorgenommen. Dabei wird der
     * spezifizierte Kandidat als temporäre Lösung für das übergebene Feld gesetzt.
     *
     * @param pos
     * Die Position an der gebrancht werden soll
     * @param candidate
     * The candidate that is guessed as start of this branch
     *
     * @throws IllegalArgumentException
     * Wird geworfen, falls die spezifizierte Position nicht in dem Sudoku vorhanden ist
     */
    fun startNewBranch(pos: Position, candidate: Int) {
        requireNotNull(cells[pos]) { "Position does not exist in this sudoku." }

        // initialize a new branch and copy candidate lists of current branch
        val branch = branchPool!!.getBranching(pos, candidate, currentCandidates) //create new branch, store current candidates there
        currentCandidates =
            positionPool!!.positionMap //current candidates in a new (empty) PositionMap
        for (p in positions)
            currentCandidates[p].or(branch.candidates[p]) //fill currentCandidates with candidates from before branching
        branchings.push(branch) //put branch (i.e. a backup of what we had before this method was called) on branchings (which seems to be identical to branchpool.branchesinactiveuse)

        //the candidate given as parameter is entered as a (user solution)
        currentCandidates[pos].clear()
        currentCandidates[pos].set(candidate)
    }

    /**
     * Entfernt den aktuellen Zweig und löscht den gesetzten Wert aus der Kandidatenliste des Feldes, welches für das
     * Branching genutzt wurde. Alles Änderungen in dem Zweig werden zurückgesetzt. Ist kein aktueller Zweig vorhanden,
     * so wird nichts getan.
     *
     * @throws IllegalStateException
     * If this method is called when no branches exist
     */
    fun killCurrentBranch() {
        /* We're talking about two branches here:
		   B the current branch at the start of the method
		   A that which was before B (possibly another branch) */

        //if there are no branches, return early
        require(!branchings.empty()) {"Method should only be called when there is a branch to kill"}
        // delete old branch and remove the candidate used for branching from
        // candidates list
        val lastBranching = branchings.pop()
        currentCandidates = lastBranching!!.candidates //override current branch B with A
        for (p in lastBranching.solutionsSet)
            cells[p]!!.setCurrentValue(CellWithOptionalSolution.EMPTYVAL, false) //remove solutions added in B
        complexityValue -= lastBranching.complexityValue //substract cmplx scores of techniques that are not used after all todo these techniques are still part of the solution journey... average them in somehow?

        //val branchCandidates = this.currentCandidates!!.get(lastBranching.position!!);//candidates of A at critical pos of A
        currentCandidates[lastBranching.position!!].clear(lastBranching.candidate);//since we're deleting B, guessing this candidate led to failure -> it is not part of solution, we need to delete it
        branchPool!!.recycleLastBranching()
        positionPool!!.returnPositionMap()
        //if (branchCandidates.isEmpty()) {
        //    //no candidate was applicable -> backtrack even further
        //	/*return*/ killCurrentBranch();
        //} else {
        //	//return lastBranching.position; //return
        //}
    }

    val lastBranch: Branching
        get() = branchings.peek()
    val firstBranchPosition: Position?
        get() = branchings.peek()!!.position

    /**
     * Updatet die Kandidatenlisten aller Felder dahingehend, dass alle Kandidaten, die die Constraints bei deren
     * Eintragung in ein Feld nicht erfüllen würden aus der jeweiligen Kandidatenliste entfernt werden.
     */
    fun updateCandidates() {
        var updatedConstraints: ArrayList<Constraint>
        var updatedPositions: List<Position>
        var isInvalid = false
        for (position in positions) {
            if (!isInvalid && !getCell(position).isNotSolved) {
                // Update fields in unique constraints
                updatedConstraints = constraints[position]
                for (uConstraint in updatedConstraints) {
                    if (!isInvalid && uConstraint.hasUniqueBehavior()) {
                        updatedPositions = uConstraint.getPositions()
                        var up = 0
                        while (up < updatedPositions.size && !isInvalid) {
                            val updatedPosition: Position = updatedPositions[up]
                            currentCandidates[updatedPosition].clear(getCell(position).currentValue)
                            if (currentCandidates[updatedPosition].isEmpty
                                && getCell(updatedPosition).isNotSolved
                            )
                                isInvalid = true
                            up++
                        }
                    }
                }
            } else {
                /* Update candidates in non-unique constraints */
                updatedConstraints = constraints[position]
                val hasNonUnique = updatedConstraints.any { c -> !c.hasUniqueBehavior() }

                //boolean hasNonUnique = updatedConstraints.stream().anyMatch(c -> !c.hasUniqueBehavior());
                if (hasNonUnique) {
                    val currentCell: CellWithOptionalSolution = cells[position]!!
                    val currentCandidatesSet: BitSet = currentCandidates[position]
                    var currentCandidate = -1
                    val numberOfCandidates = currentCandidatesSet.cardinality()
                    (0 until numberOfCandidates).forEach { _ ->
                        currentCandidate = currentCandidatesSet.nextSetBit(currentCandidate + 1)
                        currentCell.setCurrentValue(currentCandidate, false)
                        for (updatedConstraint in updatedConstraints) if (!updatedConstraint.isSaturated(
                                this
                            )
                        ) currentCandidatesSet.clear(currentCandidate)
                        currentCell.setCurrentValue(CellWithOptionalSolution.EMPTYVAL, false)
                    }
                }
            }
        }
    }

    /**
     * Updatet die Kandidatenlisten aller Felder, die in einem Constraint liegen in dem sich auch die spezifizierte
     * Position befindet dahingehend, dass alle Kandidaten, die die Constraints bei deren Eintragung in ein Feld nicht
     * erfüllen würden aus der jeweiligen Kandidatenliste entfernt werden. Ist die übergebene Position null, so wird
     * nichts getan
     *
     * @param pos
     * Die Position des Feldes, wessen Veränderung ein Update der Kandidatenlisten erfordert
     * @param candidate
     * Der Kandidat, der in dem angegebenen Feld entfernt wurde
     */
    fun updateCandidates(pos: Position?, candidate: Int) {
        if (pos == null) return
        val updatedConstraints = constraints[pos]
        var updatedPositions: List<Position>
        var checkedConstraints: ArrayList<Constraint>
        for (constr in updatedConstraints) {
            updatedPositions = constr.getPositions()
            for (uPos in updatedPositions) {
                if (cells[uPos]!!.isNotSolved && constr.hasUniqueBehavior())
                    currentCandidates[uPos].clear(candidate)
                else {
                    var currentCandidate = -1
                    val numberOfCandidates = currentCandidates[uPos].cardinality()
                    repeat(numberOfCandidates)  {
                        currentCandidate = currentCandidates[uPos].nextSetBit(currentCandidate + 1)
                        cells[uPos]!!.setCurrentValue(currentCandidate, false)
                        checkedConstraints = constraints[uPos]
                        for (checkedConstraint in checkedConstraints) {
                            if (!checkedConstraint.isSaturated(this))
                                //todo this can't be right. the following line is potentially repeated several times... is a break statement missing?
                                currentCandidates[uPos].clear(currentCandidate)
                        }
                        cells[uPos]!!.setCurrentValue(CellWithOptionalSolution.EMPTYVAL, false)
                    }
                }
            }
        }
    }

    /**
     * Setzt die temporären Lösung für das Feld an der spezifizierten Position auf den angegebenen Kandidaten. Es werden
     * alle abhängigen Kandidatenlisten upgedatet. Beim Entfernen des aktuellen Zweiges wird die eingetragene Lösung
     * wieder gelöscht.
     *
     * @param pos
     * Die Position, an der die Lösung eingetragen werden soll
     * @param candidate
     * Die temporäre Lösung, die eingetragen werden soll
     */
    fun setSolution(pos: Position?, candidate: Int) {
        if (pos == null || candidate < 0)
            return
        cells[pos]!!.setCurrentValue(candidate, false)
        currentCandidates[pos].clear()
        if (hasBranch())
            branchings.peek()!!.solutionsSet.add(pos)
        updateCandidates(pos, candidate)
    }

    /**
     * Gibt zurück, ob auf diesem Sudoku ein Branch erzeugt wurde oder nicht.
     *
     * @return true, falls auf diesem Sudoku ein Branch erzeugt wurde, false falls nicht
     */
    fun hasBranch(): Boolean {
        return branchings.isNotEmpty()
    }

    /**
     * Returns the number of branches the sudoku is currently in i.e. the number of guesses that are
     * currently used.
     * @return
     * 0 if no branching has taken place, i.e. all logically derived, no guessing
     * 1 if 1 guess (even if we guess '4' first, run into dead end and guess '5' that's one guess!)
     * ...
     */
    val branchLevel: Int
        get() = branchings.size

    /**
     * Gibt die Kandidatenliste der spezifizierten Position zurück.
     *
     * @param pos
     * Die Position, dessen Kandidatenliste abgerufen werden soll
     * @return Die Kandidatenliste der übergebenen Position
     * @throws IllegalArgumentException
     * Wird geworfen, falls die spezifizierte Position ungültig ist
     */
    fun getCurrentCandidates(pos: Position): CandidateSet {
        return currentCandidates[pos]
    }

    /**
     * Erhöht den Schwierigkeitswert dieses Sudokus um den spezifizierten Wert. Ist dieser kleiner als 0, so wird nichts
     * getan.
     *
     * @param value
     * Der Wert, um den die Schwierigkeit dieses Sudokus erhöht werden soll
     * @param applyToBranch
     * Gibt an, ob der Wert auf den aktuellen Branch oder das gesamte Sudoku angewendet werden soll
     */
    fun addComplexityValue(value: Int, applyToBranch: Boolean) {
        if (value > 0) {
            if (branchings.isNotEmpty())
                branchings.peek()!!.complexityValue += value
            complexityValue += value
        }
    }

    override fun getCurrentValue(pos: Position): Int = getCell(pos).currentValue

    override fun isSolved(pos: Position): Boolean = getCell(pos).isSolved

    override fun createCell(
        id: Int,
        numberOfSymbols: Int,
        editable: Boolean,
        solution: Int
    ): CellWithOptionalSolution = CellWithOptionalSolution(editable, solution, id, numberOfSymbols)

    override fun createEmptyCell(
        id: Int,
        numberOfSymbols: Int
    ): CellWithOptionalSolution = CellWithOptionalSolution(id, numberOfSymbols)

    override fun iterator(): Iterator<CellWithOptionalSolution> {
        return cells.values.iterator()
    }

    /**
     * Diese Klasse stellt einen Pool von PositionMaps auf BitSets zur Verfügung, sodass benutzte PositionMaps nicht
     * verfallen, sondern im Pool behalten und für eine weitere Nutzung vorgehalten werden.
     * @property currentDimension Die Größe der Verwalteten PositionMaps
     * @property Die Positionen
     */
    private class PositionMapPool(
        private val currentDimension: Position,
        private val positions: List<Position>
    ) {


        /**
         * Eine Liste der erstellten, noch nicht vergebenen Maps
         */
        private val unusedMaps: Stack<PositionMap<CandidateSet>> = Stack()

        /**
         * Ein Stack der erstellten und bereits vergebenen Maps
         */
        private val usedMaps: Stack<PositionMap<CandidateSet>> = Stack()


        /**
         * Initialisiert einen neues PositionMapPool mit PositionMaps der spezifizierten Größe. Die dimension sollte
         * nicht null oder gleich 0 sein, die positions sollten ebenfalls nicht null sein und denen des Sudokus
         * entsprechen.
         *
         * @param dimension
         * Die Größe der verwalteten PositionMaps
         */
        init {
            // Keine Überprüfung der Eingabesituation, da nur lokal genutzt
            unusedMaps.push(initialisePositionMap())
            unusedMaps.push(initialisePositionMap())
        }


        /**
         * Gibt eine PositionMap entsprechend der aktuell gesetzten Größe zurück. Ist der Pool leer, so wird seine Größe
         * verdoppelt.
         *
         * @return Eine PositionMap entsprechend der aktuell gesetzten Größe
         */
        val positionMap: PositionMap<CandidateSet>
            get() {
                if (unusedMaps.empty()) {
                    unusedMaps.add(initialisePositionMap())
                }
                val ret = unusedMaps.pop()
                usedMaps.push(ret)
                return ret
            }

        /**
         * Gibt die zuletzt geholte PositionMap an den Pool zurück.
         */
        fun returnPositionMap() {
            if (usedMaps.isNotEmpty()) {
                val returnedMap = usedMaps.pop()
                for (pos in positions) {
                    returnedMap[pos].clear()
                }
                unusedMaps.push(returnedMap)
            }
        }

        /**
         * Initialisiert eine neue PositionMap der im Konstruktor definierten Größe und gibt diese zurück.
         *
         * @return Eine neue PositionMap der im Konstruktor definierten Größe
         */
        private fun initialisePositionMap(): PositionMap<CandidateSet> =
            PositionMap.Builder<CandidateSet>(currentDimension).from(positions) { _ -> CandidateSet() }

        /**
         * Gibt alle PositionMaps an den Pool zurück.
         */
        fun returnAll() {
            while (usedMaps.isNotEmpty()) {
                returnPositionMap()
            }
        }
    }
}
