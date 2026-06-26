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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.quests;

import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;

/**
 * @Author Majka
 */
@QuestID(18739)
public class _18739UrgentDeedGetTheSeed extends QuestHandler {

	private final static int questId = 18739;

	public _18739UrgentDeedGetTheSeed() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerQuestNpc(804707).addOnTalkEvent(questId); // Averse
		qe.registerOnEnterZone(ZoneName.get("TORMENTS_FORGE_300610000"), questId);
	}
	
	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if(qs == null || qs.getStatus() == QuestStatus.NONE )
			return false;
		
		DialogAction dialog = env.getDialog();
		int targetId = env.getTargetId();
		
		if(targetId == 804707) { // Averse
			int var = qs.getQuestVarById(0);
			if (var == 0 && qs.getStatus() == QuestStatus.START) {
				switch(dialog) {
					case QUEST_SELECT:
						return sendQuestDialog(env, 1011);
					case CHECK_USER_HAS_QUEST_ITEM:
						if(QuestService.collectItemCheck(env, true)) {
							changeQuestStep(env, var, var+1, false);
							qs.setStatus(QuestStatus.REWARD);
							updateQuestStatus(env);
							return sendQuestDialog(env, 10000);
						} else {
							return sendQuestDialog(env, 10001);
						}
				}
			} else if (qs.getStatus() == QuestStatus.REWARD) {
				if (dialog == DialogAction.USE_OBJECT) {
					return sendQuestDialog(env, 10002);
				}
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}
	
	@Override
	public boolean onEnterZoneEvent(QuestEnv env, ZoneName zoneName) {
		if (zoneName == ZoneName.get("TORMENTS_FORGE_300610000")) {
			Player player = env.getPlayer();
			QuestState qs = player.getQuestStateList().getQuestState(questId);
			if(qs == null || qs.getStatus() == QuestStatus.NONE || qs.canRepeat()) {
				env.setQuestId(questId);
				QuestService.startQuest(env);
			}
		}
		return false;
	}
}
