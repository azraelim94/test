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
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.List;

import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author Rolandas
 */
public class SM_QUEST_REPEAT extends AionServerPacket {

	List<Integer> repeatableQuests;

	public SM_QUEST_REPEAT(List<Integer> repeatableQuests) {
		this.repeatableQuests = repeatableQuests;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeH(repeatableQuests.size());
		for (int i = 0; i < repeatableQuests.size(); i++) {
			writeH(repeatableQuests.get(0));
		}

		// There are following messages after this packet:
		// You can receive the daily quest. - STR_MSG_QUEST_LIMIT_RESET_DAILY = 1400854
		// You can receive the daily quest again at %0 in the morning. - STR_MSG_QUEST_LIMIT_START_DAILY = 1400855
		// You can receive the weekly quest. - STR_MSG_QUEST_LIMIT_RESET_WEEK = 1400856
		// You can receive the weekly quest again at %1 in the morning on %0. - STR_MSG_QUEST_LIMIT_START_WEEK = 1400857
	}
}
