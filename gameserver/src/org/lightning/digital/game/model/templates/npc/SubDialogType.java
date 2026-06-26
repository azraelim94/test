/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.templates.npc;

/**
 * @author Rolandas
 */
public enum SubDialogType {

	ALL_ALLOWED,
	FORT_CAPTURE,	// Allow when fort was captured
	SKILL_ID,	// Allow when player skill is present
	ITEM_ID,	// Allow when item in the inventory exists
	RETURN,	// Arena return ?
	PCBANG,	// Allow when some event is active
	PAID_USER,	// Allow for players with certain membership
	NEWBIE,	// Allow for new players
	ABYSSRANK,
	ABYSSRANKING,
	LEVEL,
	LEVEL_LOW,
	LEVEL_HIGH,
	LEGION_DOMINION_NPC,
	TARGET_LEGION_DOMINION,
	PACK_3,
	PACK_4,
	CASH
}
