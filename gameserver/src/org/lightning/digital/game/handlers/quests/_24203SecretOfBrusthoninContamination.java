/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.quests;

import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @Author Majka
 */
@QuestID(24203)
public class _24203SecretOfBrusthoninContamination extends QuestHandler {

	private final static int questId = 24203;
	private final static int[] npc_ids = { 205150, 205192, 205155, 730164, 204057 };

	public _24203SecretOfBrusthoninContamination() {
		super(questId);
	}

	@Override
	public void register() {
		// Surt 205150
		// Sahnu 205192
		// Heintz 205155
		// Sigyn 204057
		qe.registerQuestNpc(205150).addOnQuestStart(questId);
		for (int npc_id : npc_ids)
			qe.registerQuestNpc(npc_id).addOnTalkEvent(questId);
		qe.registerQuestNpc(214700).addOnKillEvent(questId); // Suspicious person
	}

	@Override
	public boolean onKillEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() == QuestStatus.REWARD)
			return false;

		int var = qs.getQuestVarById(0);
		int targetId = env.getTargetId();

		switch (targetId) {
			case 214700:
				if (var == 4) {
					changeQuestStep(env, var, var+1, false);
					playQuestMovie(env, 425);
					return true;
				}
		}
		return false;
	}

	@Override
	public boolean onDialogEvent(final QuestEnv env) {
		final Player player = env.getPlayer();
		final QuestState qs = player.getQuestStateList().getQuestState(questId);
		
		int targetId = env.getTargetId();

		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if (targetId == 205150) {
				if (env.getDialog() == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 4762);
				else
					return sendQuestStartDialog(env);
			}
		} else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			if (targetId == 205150) { // Surt
				switch (env.getDialog()) {
					case QUEST_SELECT:
						if (var == 0)
							return sendQuestDialog(env, 1011);
						break;
					case SETPRO1:
						return defaultCloseDialog(env, var, var+1);
				}
			}
			
			if (targetId == 205192) { // Sahnu
				switch (env.getDialog()) {
					case QUEST_SELECT:
						if (var == 1)
							return sendQuestDialog(env, 1352);
						if (var == 2)
							return sendQuestDialog(env, 1693);
						if (var == 3)
							return sendQuestDialog(env, 2034);
						break;
					case SELECT_ACTION_2035:
						return playQuestMovie(env, 399);
					case SETPRO2:
						return defaultCloseDialog(env, var, var+1);
					case SETPRO4:
						giveQuestItem(env, 182215467, 1);
						return defaultCloseDialog(env, var, var+1);
					case CHECK_USER_HAS_QUEST_ITEM:
						return checkQuestItems(env, var, var+1, false, 10000, 10001);
				}
			}
			
			if (targetId == 205155) { // Heintz
				switch (env.getDialog()) {
					case QUEST_SELECT:
						if (var == 5)
							return sendQuestDialog(env, 2716);
					case SETPRO6:
						return defaultCloseDialog(env, var, var+1);
				}
			}
			
			if (targetId == 730164) {
				switch (env.getDialog()) {
					case USE_OBJECT:
						if (var == 6) {
							int npcObjectId = env.getVisibleObject().getObjectId();
							PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), npcObjectId, targetId, 1500, 0, 0), true);
							ThreadPoolManager.getInstance().schedule(() -> {
								PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), npcObjectId, targetId, 0, 1, 0), true);
								playQuestMovie(env, 401);
								defaultCloseDialog(env, var, var, true, false);
							}, 1500);
							return true;
						}
				}
			}
		} else if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 204057) {
				if (env.getDialog() == DialogAction.USE_OBJECT) {
					return sendQuestDialog(env, 10002);
				}
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}
}
