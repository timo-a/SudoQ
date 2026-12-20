package de.sudoq.model.solverGenerator.solver

import de.sudoq.model.sudoku.CellWithOptionalSolution
import java.util.Objects

class SolveAction(diff: Int, cell: CellWithOptionalSolution) : Action(diff, cell) {

    override val cellId = cell.id
    override val xmlAttributeName: String = XML_ATTRIBUTE_NAME

    override fun execute() {
        cell.currentValue += diff
    }

    override fun undo() {
        cell.currentValue -= diff
    }

    override fun inverse(a: Action): Boolean {
        if (a !is SolveAction) return false
        return cell == a.cell && diff + a.diff == 0
    }

    fun add(action: SolveAction): SolveAction {
        return SolveAction(diff + action.diff, cell)
    }

    override fun equals(other: Any?): Boolean {
        if (other == null) return false
        return when (other) {
            is SolveAction -> diff == other.diff && cell == other.cell
            else -> false
        }
    }

    override fun hashCode(): Int {
        return Objects.hash(diff, cell)
    }

    companion object {
        const val XML_ATTRIBUTE_NAME: String = "SolveAction"
    }
}
