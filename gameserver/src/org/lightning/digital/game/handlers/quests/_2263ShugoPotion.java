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
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;

/**
 * @Author Majka
 */
@QuestID(2263)
public class _2263ShugoPotion extends QuestHandler {

	private final static int questId = 2263; // Altgard - Shugo Potion
	private final static int questDropItemId = 182203242; // Malodor Pollen
	private final static int questStartNpcId = 798036; // Mabrunerk

	public _2263ShugoPotion() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerQuestNpc(questStartNpcId).addOnQuestStart(questId); // Mabrunerk
		qe.registerQuestNpc(questStartNpcId).addOnTalkEvent(questId); // Mabrunerk
		qe.registerOnQuestTimerEnd(questId);
		qe.registerOnLogOut(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		int targetId = 0;
		if (env.getVisibleObject() instanceof Npc) {
			targetId = ((Npc) env.getVisibleObject()).getNpcId();
		}
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();

		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if (targetId == questStartNpcId) { // Mabrunerk
				switch (dialog) {
					case QUEST_ACCEPT_1:
						if (QuestService.startQuest(env)) {
							QuestService.questTimerStart(env, 300);
							return sendQuestDialog(env, 1003);
						}
						break;
					case QUEST_SELECT:
						return sendQuestDialog(env, 1011);
					default:
						return sendQuestStartDialog(env);
				}
			}
		} else if (qs.getStatus() == QuestStatus.START) {

			if (targetId == questStartNpcId) { // Mabrunerk
				switch (dialog) {
					case QUEST_SELECT:
						return sendQuestDialog(env, 2375);

					case CHECK_USER_HAS_QUEST_ITEM:
						// Checks if player has 3 Malodor Pollens [ID: 182203242]
						if (QuestService.collectItemCheck(env, true)) {
							qs.setStatus(QuestStatus.REWARD);
							updateQuestStatus(env);
							QuestService.questTimerEnd(env);
							return sendQuestDialog(env, 5);
						} else {
							return sendQuestDialog(env, 2716);
						}
				}
			}
		} else if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == questStartNpcId) { // Mabrunerk
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}

	// On time end if not in reward status delete quest items and quest itself
	@Override
	public boolean onQuestTimerEndEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);

		if (qs != null && qs.getStatus() == QuestStatus.START) {
			long malodorPollen = player.getInventory().getItemCountByItemId(questDropItemId);
			removeQuestItem(env, questDropItemId, malodorPollen);
			QuestService.abandonQuest(player, questId);
			return true;
		}
		return false;
	}

	// On logout if not in reward status delete quest items and quest itself
	@Override
	public boolean onLogOutEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);

		if (qs != null && qs.getStatus() == QuestStatus.START) {
			long malodorPollen = player.getInventory().getItemCountByItemId(questDropItemId);
			removeQuestItem(env, questDropItemId, malodorPollen);
			QuestService.abandonQuest(player, questId);
			return true;
		}
		return false;
	}
}
