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
package org.lightning.digital.game.engines.quests.handler.templates;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Majka, Bobobear
 */

public class ReportOnLevelUp extends QuestHandler {

	private static final Logger log = LoggerFactory.getLogger(ReportOnLevelUp.class);

	private final Set<Integer> endNpcs = new HashSet<Integer>();
	@SuppressWarnings("unused")
	private final int endDialog;

	/**
	 * @param id
	 * @param endNpcIds
	 * @param endDialog
	 */
	public ReportOnLevelUp(int questId, List<Integer> endNpcIds, int endDialog) {
		super(questId);
		if (endNpcIds != null) {
			endNpcs.addAll(endNpcIds);
			endNpcs.remove(0);
		}
		this.endDialog = endDialog;
	}


	@Override
	public void register() {
		Iterator<Integer> iterator;
		iterator = endNpcs.iterator();
		while (iterator.hasNext()) {
			int endNpc = iterator.next();
			qe.registerQuestNpc(endNpc).addOnTalkEvent(getQuestId());
		}
		qe.registerOnEnterWorld(questId);
		qe.registerOnLevelUp(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(getQuestId());
		
		if (qs == null)
			return false;

		int targetId = env.getTargetId();

		if (qs.getStatus() == QuestStatus.REWARD) {
			if (endNpcs.contains(targetId)) {
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}

	@Override
	public HashSet<Integer> getNpcIds() {
		if (constantSpawns == null) {
			constantSpawns = new HashSet<>();
			if (endNpcs != null)
				constantSpawns.addAll(endNpcs);
		}
		return constantSpawns;
	}
	
	@Override
	public boolean onEnterWorldEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null && player.getLevel() >= DataManager.QUEST_DATA.getQuestById(env.getQuestId()).getMinlevelPermitted()) {
			env.setQuestId(questId);
			env.setPlayer(player);
			if(QuestService.startQuest(env, QuestStatus.REWARD)) {
				log.warn("Q{} (ReportTo) level up event.", questId);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null && player.getLevel() >= DataManager.QUEST_DATA.getQuestById(env.getQuestId()).getMinlevelPermitted()) {
			env.setQuestId(questId);
			env.setPlayer(player);
			if(QuestService.startQuest(env, QuestStatus.REWARD)) {
				log.warn("Q{} (ReportTo) level up event.", questId);
				return true;
			}
		}
		return false;
	}
}
