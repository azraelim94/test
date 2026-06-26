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
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author Artur, Ritsu
 * @Modified Majka
 */
@QuestID(14054)
public class _14054KrallIngToKralltumagna extends QuestHandler {

	private final static int questId = 14054;
	private final static int[] indratu_runaway = { 214010, 214013, 214014, 214015, 214016, 214017, 214018, 214019, 214020, 214021, 214022, 214023, 214081, 214082, 214083, 214084, 214085, 214086, 214087, 214088};
	private final static int baranath = 702040;
	private final static int vitusa = 233861;
	private final static int[] npc_ids = { 204602, 800413, 802050 };

	public _14054KrallIngToKralltumagna() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerOnEnterZoneMissionEnd(questId);
		qe.registerOnLogOut(questId);
		qe.registerOnLevelUp(questId);
		for (int npc : npc_ids)
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		for (int mob_id : indratu_runaway)
			qe.registerQuestNpc(mob_id).addOnKillEvent(questId);
		qe.registerQuestNpc(baranath).addOnKillEvent(questId);
		qe.registerQuestNpc(vitusa).addOnKillEvent(questId);
	}

	@Override
	public boolean onZoneMissionEndEvent(QuestEnv env) {
		return defaultOnZoneMissionEndEvent(env);
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		return defaultOnLvlUpEvent(env, 14020);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null)
			return false;
		
		int targetId = env.getTargetId();
		int var = qs.getQuestVarById(0);
		DialogAction dialog = env.getDialog();

		if (qs.getStatus() == QuestStatus.START) {
			switch (targetId) {
				case 204602: // Atalante
					switch (dialog) {
						case QUEST_SELECT:
							if (var == 0)
								return sendQuestDialog(env, 1011);
							break;
						case SETPRO1:
							return defaultCloseDialog(env, var, var+1); // 1
					}
					break;
				case 800413: // Javlantia
					switch (dialog) {
						case QUEST_SELECT:
							if (var == 1)
								return sendQuestDialog(env, 1352);
							break;
						case SETPRO2:
							return defaultCloseDialog(env, var, var+1); // 2
						}
						break;
				
				case 802050: // Bartyn
					switch (dialog) {
						case QUEST_SELECT:
							if (var == 2)
								return sendQuestDialog(env, 2034);
							if (var == 4)
								return sendQuestDialog(env, 2716);
							break;
						case SETPRO4:
							return defaultCloseDialog(env, 2, 3); // 3
						case SETPRO6:
							return defaultCloseDialog(env, 4, 5, true, false); // 3
					}
					break;
			}
		}
		if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 800413) // Atalante
				if(dialog == DialogAction.USE_OBJECT)
					return sendQuestDialog(env, 3057);
				return sendQuestEndDialog(env);
		}
		return false;
	}

	@Override
	public boolean onKillEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			if (qs.getQuestVarById(0) == 2) {
				return defaultOnKillEvent(env, indratu_runaway, 0, 6, 1) || defaultOnKillEvent(env, baranath, 0, 3, 2);
			}
			if (qs.getQuestVarById(0) == 3) {
				return defaultOnKillEvent(env, vitusa, 3, 4); // 4
			}
		}
		return false;
	}
}
