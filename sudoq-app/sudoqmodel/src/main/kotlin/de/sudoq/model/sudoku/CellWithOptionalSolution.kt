/*
 * SudoQ is a Sudoku-App for Android Devices with Version 2.2 at least.
 * Copyright (C) 2012  Heiko Klare, Julian Geppert, Jan-Bernhard Kordaß, Jonathan Kieling, Tim Zeitz, Timo Abele
 * This program is free software; you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation; either version 3 of the License, or (at your option) any later version. 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details. 
 * You should have received a copy of the GNU General Public License along with this program; if not, see <http://www.gnu.org/licenses/>.
 */
package de.sudoq.model.sudoku

import java.util.BitSet
import java.util.Objects

/**
 * A Cell describes an atomic unit in a sudoku board. It holds information about the current value,
 * editability, notes and the correct solution.
 */
class CellWithOptionalSolution(editable: Boolean, solution: Int, id: Int, numberOfValues: Int) :
    ICell {

    /** A unique number identifying the cell in the scope of the sudoku */
    val id: Int

    /** The correct solution for this cell */
    val solution: Int

    /** The current value in this cell */
    private var currentVal: Int

    /** The editability of this cell; false for prefilled cell */
    val isEditable: Boolean

    /** The set notes in this cell; Symbol $n$ is represented by bit number n-1 being set */
    private var noticeFlags: BitSet

    /** The highest value this cell can take */
    private val maxValue: Int

    /**
     * Intantiates a new editable cell object.
     *
     * @param id id of this cell
     * @param numberOfValues the number of values this cell can take (e.g. 9 for regular sudoku)
     */
    @Deprecated("Use the other constructor instead")
    constructor(id: Int, numberOfValues: Int) : this(true, EMPTYVAL//todo emptyval as solution is weird, should be UNKNOWN, or nullable?
        , id, numberOfValues)

    /** Wrapper around the internal `currentVal` so we can have two setters setValue
     * and setValueL until the latter is obsolete */
    var currentValue: Int
        get() = currentVal

        /**
         * Sets the current value of the cell to the specified and notifies listeners.
         * If the cell is not editable, an exception is thrown
         *
         * @param value The new value for this cell
         * @throws IllegalStateException if cell is not editable
         * @throws IllegalArgumentException if `value` out of permitted range
         */
        set(value) {
            check(isEditable)
            setCurrentValueBypassEditableCheck(value)
        }

    /**
     * Sets the current value of the cell to the specified.
     * If the cell is not editable, nothing happens.
     *
     * @param value the new value for this cell
     * @throws IllegalArgumentException
     * if `value` not in `[0,maxValue] U EMPTYVAL`
     */
    fun setCurrentValueBypassEditableCheck(value: Int) {
        // The value should only be set when the cell is editable,
        // that's why the setter throws an exception.
        // But for legacy code we keep this function with silent fail to bypass the check.
        if (isEditable) {
            require(value >= 0 || value == EMPTYVAL) {
                ("value must not be negative (except is $EMPTYVAL for empty) but is $value")
            }
            require(value <= maxValue) {
                ("maxValue is $maxValue parameter value is $value")
            }
            currentVal = value
        }
    }

    /**
     * Clears the current value in this cell and notifies listeners.
     * If the cell is not editable nothing happens.
     */
    fun clearCurrentValue() {
        if (isEditable) {
            currentVal = EMPTYVAL
        }
    }

    /**
     * Returns the number of symbols this cell can take.
     *
     * @return the number of symbols this cell can take
     */
    val numberOfValues: Int
        get() = maxValue + 1

    /**
     * Checks whether the cell is occupied with any solution
     *
     * @return true, if the current solution is not 'empty'
     */
    val isSolved: Boolean
        get() = currentVal != EMPTYVAL

    /**
     * Checks whether the cell is occupied with any solution
     *
     * @return true, if the current solution is 'empty'
     */
    val isNotSolved: Boolean
        get() = currentVal == EMPTYVAL

    /**
     * Checks whether no solution nor notice flags are set.
     * @return true iff no solution is filled in and no notes are set
     */
    val isCompletelyEmpty: Boolean
        get() = isNotSolved && noticeFlags.isEmpty

    /**
     * Returns whether the passed note is set.
     *
     * @param value
     * note value
     * @return true if the note is set, false otherwise
     */
    fun isNoteSet(value: Int): Boolean {
        return value >= 0 && noticeFlags[value]
    }

    /**
     * toggles the specified symbol as note. If the parameter is below 0, nothing happens.
     *
     * @param value
     * the note to toggle
     */
    fun toggleNote(value: Int) {
        if (value >= 0) {
            noticeFlags.flip(value)
        }
    }

    /**
     * Checks if the cell is solved correctly, i.e. if the filled in value is correct.
     *
     * @return true, iff the cell is solved correctly
     */
    val isSolvedCorrect: Boolean
        get() = currentVal == solution && currentVal != EMPTYVAL

    /**
     * Checks that the cell is not solved wrong i.e. either solved correct or empty
     *
     * @return true, iff the cell is solved correctly or empty
     */
    val isNotWrong: Boolean
        get() = currentVal == solution || currentVal == EMPTYVAL

    /**
     * {@inheritDoc}
     */
    override fun equals(other: Any?): Boolean {
        if (other != null && other is CellWithOptionalSolution) {
            return id == other.id
                    && solution == other.solution
                    && currentVal == other.currentVal
                    && isEditable == other.isEditable
                    && noticeFlags == other.noticeFlags
        }
        return false
    }

    /**
     * {@inheritDoc}
     */
    override fun hashCode(): Int {
        return Objects.hash(id, solution, currentVal, isEditable, noticeFlags)
    }

    /**
     * {@inheritDoc}
     */
    override fun toString(): String {
        return currentVal.toString()
    }

    companion object {
        /** The value representing an empty cell */
        const val EMPTYVAL = -1
    }

    init {
        require(!(solution < 0 && solution != EMPTYVAL)) { "Solution has to be positive." }
        noticeFlags = BitSet()
        maxValue = numberOfValues - 1
        this.id = id
        isEditable = editable
        this.solution = solution
        currentVal = if (editable) EMPTYVAL else solution
    }
}
