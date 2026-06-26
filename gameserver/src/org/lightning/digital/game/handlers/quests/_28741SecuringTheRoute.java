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

import java.util.ArrayList;
import java.util.List;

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
@QuestID(28741)
public class _28741SecuringTheRoute extends QuestHandler {

	private final static int questId = 28741;
	private final static List<Integer> mobs = new ArrayList<>();

	static {
		mobs.add(236018);
		mobs.add(236019);
		mobs.add(236020);
		mobs.add(236021);
		mobs.add(236096);
		mobs.add(236097);
		mobs.add(236098);
	}

	public _28741SecuringTheRoute() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerQuestNpc(804732).addOnTalkEvent(questId); // Cenute
		for(int mob : mobs) {
			qe.registerQuestNpc(mob).addOnKillEvent(questId);
		}
		qe.registerOnEnterZone(ZoneName.get("HELLPATH_300610000"), questId);
	}
	
	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if(qs == null || qs.getStatus() == QuestStatus.NONE )
			return false;
		
		DialogAction dialog = env.getDialog();
		int targetId = env.getTargetId();
		
		if(targetId == 804732) { // Cenute
			int var = qs.getQuestVarById(0);
			if (var == 1 && qs.getStatus() == QuestStatus.REWARD) {
				if (dialog == DialogAction.USE_OBJECT) {
					return sendQuestDialog(env, 10002);
				}
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}
	
	@Override
	public boolean onKillEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START)
			return false;

		int var = qs.getQuestVarById(0);
		int targetId = env.getTargetId();
		if (var == 0 && mobs.contains(targetId)) {
			int var1 = qs.getQuestVarById(1);
			changeQuestStep(env, var1, var1 + 1, false, 1);
			
			if((var1+1) >= 50) {
				qs.setQuestVar(1);
				qs.setStatus(QuestStatus.REWARD);
				updateQuestStatus(env);
			}
			return true;
		}
		return false;
	}
	
	@Override
	public boolean onEnterZoneEvent(QuestEnv env, ZoneName zoneName) {
		if (zoneName == ZoneName.get("HELLPATH_300610000")) {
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
