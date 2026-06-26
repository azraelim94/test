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
package org.lightning.digital.game.handlers.quests;

import org.lightning.digital.game.engines.quests.handler.HandlerResult;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author Ritsu
 *
 */
@QuestID(16909)
public class _16909AMarkofDistinction extends QuestHandler {

	private final static int questId = 16909;

	public _16909AMarkofDistinction() {
		super(questId);
	}

	public void register() {
		qe.registerQuestItem(182213274, questId);
		qe.registerQuestNpc(801203).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();
		int targetId = env.getTargetId();
		
		if (qs == null || qs.getStatus() == QuestStatus.NONE)
		{
			if (targetId == 0)
			{ 
				if (dialog == DialogAction.QUEST_ACCEPT_1)
				{
					QuestService.startQuest(env);
					return closeDialogWindow(env);
				}
			}
		}

		if (qs == null)
			return false;
			
			if (qs.getStatus() == QuestStatus.START)
			{
			if (targetId == 801203)
			{ 
				if (dialog == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 2375);
				else if (dialog == DialogAction.SELECT_QUEST_REWARD)
				{
					removeQuestItem(env, 182213274, 1);
					return defaultCloseDialog(env, 0, 1, true, true);
				}
			}
		}	
		else if (qs.getStatus() == QuestStatus.REWARD)
		{
			if (targetId == 801203)
						return sendQuestEndDialog(env);
		}
		return false;
	}
	
	@Override
	public HandlerResult onItemUseEvent(final QuestEnv env, Item item) {
		final Player player = env.getPlayer();
		final int id = item.getItemTemplate().getTemplateId();
		final int itemObjId = item.getObjectId();

		if (id != 182213274)
			return HandlerResult.UNKNOWN;
		PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), itemObjId, id, 3000, 0,
			0), true);
		ThreadPoolManager.getInstance().schedule(() -> {
			PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), itemObjId, id, 0,
				1, 0), true);
			sendQuestDialog(env, 4);
		}, 3000);
		return HandlerResult.SUCCESS;
	}
}
