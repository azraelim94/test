/*
 *	This file is part of aion-lightning <aion-lightning.com>.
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

import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.teleport.TeleportService2;

/**
 * @author Artur
 * @Modified Majka
 */
@QuestID(14046)
public class _14046PiecingTheMemory extends QuestHandler {

	private final static int questId = 14046;
	private final static int[] npc_ids = {278500, 203834, 203786, 203754, 203704};

	public _14046PiecingTheMemory() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerOnEnterZoneMissionEnd(questId);
		qe.registerOnLevelUp(questId);
		qe.registerOnEnterWorld(questId);
		qe.registerOnMovieEndQuest(170, questId);
		for (int npc_id : npc_ids)
			qe.registerQuestNpc(npc_id).addOnTalkEvent(questId);
	}

	@Override
	public boolean onZoneMissionEndEvent(QuestEnv env) {
		return defaultOnZoneMissionEndEvent(env);
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		return defaultOnLvlUpEvent(env, 14040);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		final QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null)
			return false;

		int var = qs.getQuestVarById(0);
		int targetId = 0;
		if (env.getVisibleObject() instanceof Npc)
			targetId = ((Npc) env.getVisibleObject()).getNpcId();

		if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 203704) {
				if (env.getDialog() == DialogAction.USE_OBJECT)
					return sendQuestDialog(env, 10002);
				return sendQuestEndDialog(env);
			}
			return false;
		}
		else if (qs.getStatus() != QuestStatus.START) {
			return false;
		}
		if (targetId == 278500) {
			switch (env.getDialog()) {
				case QUEST_SELECT:
					if (var == 0)
						return sendQuestDialog(env, 1011);
				case SETPRO1:
					if (var == 0) {
						TeleportService2.teleportTo(player, 110010000, 2014f, 1493f, 581.1387f, (byte) 70, TeleportAnimation.BEAM_ANIMATION);
						changeQuestStep(env, 0, 1, false);
						return true;
					}
			}
		}
		else if (targetId == 203834) {
			switch (env.getDialog()) {
				case QUEST_SELECT:
					if (var == 1)
						return sendQuestDialog(env, 1352);
					else if (var == 3)
						return sendQuestDialog(env, 2034);
					else if (var == 5)
						return sendQuestDialog(env, 2716);
				case SELECT_ACTION_1353:
					playQuestMovie(env, 102);
					break;
				case SETPRO2:
					if (var == 1) {
						changeQuestStep(env, 1, 2, false);
						return closeDialogWindow(env);
					}
				case SETPRO4:
					if (var == 3) {
						TeleportService2.teleportTo(player, 310070000, 214f, 279f, 1387.241f, (byte) 69, TeleportAnimation.BEAM_ANIMATION);
						changeQuestStep(env, 3, 4, false);
						return true;
					}
				case SETPRO6:
					if (var == 5) {
						changeQuestStep(env, 5, 6, false);
						return closeDialogWindow(env);
					}
			}
		}
		else if (targetId == 203786) {
			switch (env.getDialog()) {
				case QUEST_SELECT:
					if (var == 2)
						return sendQuestDialog(env, 1693);
				case CHECK_USER_HAS_QUEST_ITEM:
					return checkQuestItems(env, 2, 3, false, 10000, 10001, 182215354, 1);
			}
		}
		else if (targetId == 203754) {
			switch (env.getDialog()) {
				case QUEST_SELECT:
					if (var == 6)
						return sendQuestDialog(env, 3057);
				case SET_SUCCEED:
					if (var == 6) {
						removeQuestItem(env, 182215354, 1);
						changeQuestStep(env, 6, 6, true);
						return closeDialogWindow(env);
					}
			}
		}
		return false;
	}

	@Override
	public boolean onEnterWorldEvent(QuestEnv env) {
		final QuestState qs = env.getPlayer().getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START || qs.getQuestVarById(0) != 4)
			return false;
		return playQuestMovie(env, 170);
	}

	@Override
	public boolean onMovieEndEvent(QuestEnv env, int movieId) {
		TeleportService2.teleportTo(env.getPlayer(), 110010000, 2014f, 1493f, 581.1387f, (byte) 92, TeleportAnimation.BEAM_ANIMATION);
		final QuestState qs = env.getPlayer().getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START)
			return false;
		changeQuestStep(env, 4, 5, false);
		return true;
	}

}
