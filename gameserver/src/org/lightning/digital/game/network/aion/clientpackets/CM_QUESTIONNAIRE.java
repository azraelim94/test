/*
 * This file is part of aion-lightning <aion-lightning.org>.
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

package org.lightning.digital.game.network.aion.clientpackets;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.engines.html.HTMLEngine;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;

/**
 * @author xTz
 */
public class CM_QUESTIONNAIRE extends AionClientPacket {

	private int objectId;
	private int itemId;
	private String answers;
	private int itemSize;
	private List<Integer> items;

	public CM_QUESTIONNAIRE(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		objectId = readD();
		itemSize = readH();
		items = new ArrayList<Integer>();
		for (int i = 0; i < itemSize; i++) {
			itemId = readD();
			items.add(itemId);
		}
		answers = readS();
	}

	@Override
	protected void runImpl() {
		if (objectId > 0) {
			HTMLEngine.getInstance().handle(getConnection().getActivePlayer(), objectId, items, answers);
		}
	}
}
