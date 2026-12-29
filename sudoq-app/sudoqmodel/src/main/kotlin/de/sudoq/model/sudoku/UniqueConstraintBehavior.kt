/*
 * SudoQ is a Sudoku-App for Android Devices with Version 2.2 at least.
 * Copyright (C) 2012  Heiko Klare, Julian Geppert, Jan-Bernhard Kordaß, Jonathan Kieling, Tim Zeitz, Timo Abele
 * This program is free software; you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation; either version 3 of the License, or (at your option) any later version. 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details. 
 * You should have received a copy of the GNU General Public License along with this program; if not, see <http://www.gnu.org/licenses/>.
 */
package de.sudoq.model.sudoku

/** UniqueConstraintBehavior means no symbol may appear twice within a constraint. */
class UniqueConstraintBehavior : ConstraintBehavior {

    /**
     * Checks if the passed Constraint satisfies Unique behaviour, i.e.
     * if no symbol appears twice among the cells in the constraint.
     *
     * Symbols may be missing, the check will still be successful
     *
     * @return true, iff constraint satisfies unique behaviour.
     */
    override fun check(constraint: Constraint, sudoku: ReadableCells): Boolean {
        val positionsWithEntry = constraint.getPositions().filter(sudoku::isSolved)
        return positionsWithEntry.map(sudoku::getCurrentValue).distinct().count() == positionsWithEntry.size
        //todo this constraint allows empty cells, I guess it's good for branch and bound
        //but when do we check for completeness? investigate!
    }

    override fun equals(other: Any?): Boolean {
        return other is UniqueConstraintBehavior
    }

    override fun hashCode(): Int {
        return javaClass.hashCode()
    }
}
