package de.sudoq.model.sudoku

fun map(cell: CellWithOptionalSolution): Cell {
    return cell.toCell()
}

fun CellWithOptionalSolution.toCell(): Cell {
    require(this.solution >= 0) { "CellWithOptionalSolition can only be transformed if a solution is known!" }
    return Cell(this.isEditable, this.solution, this.id, this.numberOfValues)
        //copy notes
        .also { (0 until this.numberOfValues)
            .filter(this::isNoteSet)
            .forEach(it::toggleNote) }
        //copy values
        .also { it.currentValue = this.currentValue }
}

fun Cell.toCellWithOptionalSolution(): CellWithOptionalSolution {
    return CellWithOptionalSolution(this.isEditable, this.solution, this.id, this.numberOfValues)
        //copy notes
        .also { (0 until this.numberOfValues)
            .filter(this::isNoteSet)
            .forEach(it::toggleNote) }
        //copy values
        .also {
            if (isEditable)
                it.currentValue = this.currentValue
        }
}

@JvmName("mapFromOptional")
fun map(cells: HashMap<Position, CellWithOptionalSolution>): HashMap<Position, Cell> {
    return HashMap(cells.mapValues { it.value.toCell() })
}

@JvmName("mapToOptional")
fun map(cells: HashMap<Position, Cell>): HashMap<Position, CellWithOptionalSolution> {
    return HashMap(cells.mapValues { it.value.toCellWithOptionalSolution() })
}

