/*
 * This file is part of aion-unique <aionu-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.List;

import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author WeRn
 */
public class SM_QUEST_COMPLETED_LIST extends AionServerPacket {

	private final int unk;
	private final boolean negative;
	private List<QuestState> questState;

	public SM_QUEST_COMPLETED_LIST(List<QuestState> questState) {
		this.unk = 0x01;
		this.negative = true;
		this.questState = questState;
	}

	public SM_QUEST_COMPLETED_LIST(int unk, boolean negative, List<QuestState> questState) {
		this.unk = unk;
		this.negative = negative;
		this.questState = questState;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeH(unk); // 2.1
		writeH((negative ? -1 : 1) * (questState.size() & 0xFFFF));
		for (QuestState qs : questState) {
			writeD(qs.getQuestId());
			writeC(qs.getCompleteCount());
			// complete count after the counter reset procedure
			writeC(qs.canRepeat() ? 0 : 1);
		}
	}
}
