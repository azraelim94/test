/*
 * This file is part of aion-unique <aion-unique.com>.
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
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.QuestTemplate;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.custom.PlayerStartService;

/**
 * @author WeRn
 */
public class CM_DIALOG_SELECT extends AionClientPacket {

	private int targetObjectId;
	private int dialogId;
	private int extendedRewardIndex;
	private int lastPage;
	private int questId;
	@SuppressWarnings("unused")
	private int unk;

	public CM_DIALOG_SELECT(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		targetObjectId = readD();// empty
		dialogId = readH(); // total no of choice
		extendedRewardIndex = readH();
		lastPage = readH();
		questId = readD();
		unk = readH();// unk 4.7
	}

	@Override
	protected void runImpl() {
		final Player player = getConnection().getActivePlayer();
		QuestTemplate questTemplate = DataManager.QUEST_DATA.getQuestById(questId);
		QuestEnv env = new QuestEnv(null, player, questId, 0);
		if (player.isTrading())
			return;

		if (targetObjectId == 0 || targetObjectId == player.getObjectId()) {
			if (questTemplate != null && !questTemplate.isCannotShare() && (dialogId == DialogAction.QUEST_ACCEPT_1.id()
					|| dialogId == DialogAction.QUEST_ACCEPT_SIMPLE.id())) {
				QuestService.startQuest(env);
				return;
			}
			if (QuestEngine.getInstance().onDialog(new QuestEnv(null, player, questId, dialogId)))
				return;
			// FIXME client sends unk1=1, targetObjectId=0, dialogId=2 (trader) => we miss
			// some packet to close window
			PlayerStartService.getInstance().selectPlayerClass(player, dialogId);
			return;
		}

		VisibleObject obj = player.getKnownList().getObject(targetObjectId);

		if (obj != null && obj instanceof Creature) {
			Creature creature = (Creature) obj;
			creature.getController().onDialogSelect(dialogId, lastPage, player, questId, extendedRewardIndex);
		}
	}
}