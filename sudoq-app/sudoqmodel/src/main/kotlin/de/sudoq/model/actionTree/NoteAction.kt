/*
 * SudoQ is a Sudoku-App for Android Devices with Version 2.2 at least.
 * Copyright (C) 2012  Heiko Klare, Julian Geppert, Jan-Bernhard Kordaß, Jonathan Kieling, Tim Zeitz, Timo Abele
 * This program is free software; you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation; either version 3 of the License, or (at your option) any later version. 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details. 
 * You should have received a copy of the GNU General Public License along with this program; if not, see <http://www.gnu.org/licenses/>.
 */
package de.sudoq.model.actionTree

import de.sudoq.model.sudoku.Cell

/**
 * This class represents an action that adds or removes notes from a [cell].
 */
class NoteAction(diff: Int, val actionType: Action, cell: Cell) : Action(diff, cell) {

    enum class Action {SET, REMOVE}

    override val cellId = cell.id
    override val xmlAttributeName: String = XML_ATTRIBUTE_NAME

    /**
     * {@inheritDoc}
     */
    override fun execute() {
        val note = diff + 1
        if (actionType == Action.SET && !cell.isNoteSet(note)) {
            cell.setNote(note)
        } else if(actionType == Action.REMOVE && cell.isNoteSet(note)) {
            cell.unsetNote(note)
        }
    }

    /**
     * {@inheritDoc}
     */
    override fun undo() {
        val note = diff + 1
        if (actionType == Action.SET && cell.isNoteSet(note)) {
            cell.unsetNote(note)
        } else if(actionType == Action.REMOVE && !cell.isNoteSet(note)) {
            cell.setNote(note)
        }
    }

    override fun inverse(a: de.sudoq.model.actionTree.Action): Boolean {
        //ensure type, inherited equals can be reused as NoteActions are self inverse.
        if (a !is NoteAction) return false
        return equals(a) && actionType == a.actionType
    }

    override fun equals(other: Any?): Boolean {
        if (other == null) return false
        return when (other) {
            is NoteAction -> diff == other.diff
                    && cell == other.cell
                    && actionType == other.actionType
            else -> false
        }
    }

    companion object {
        const val XML_ATTRIBUTE_NAME: String = "NoteAction"
    }
}