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
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.services.QuestService;

/**
 * @author Bobobear
 */
@QuestID(19600)
public class _19600WelcomeToWisplightAbbey extends QuestHandler {

	private final static int questId = 19600;
	private final static int endNpc = 804651; // Lena
	private final static int itemId = 164000335; // Abbey Return Stone (30 days)

	public _19600WelcomeToWisplightAbbey() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerOnEnterWorld(questId);
		qe.registerQuestNpc(endNpc).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(getQuestId());
		
		if (qs == null || qs.getStatus() == QuestStatus.NONE)
			return false;

		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();

		if (endNpc == targetId) {
			if(qs.getStatus() == QuestStatus.START) {
				if(dialog == DialogAction.QUEST_SELECT) {
					return this.sendQuestDialog(env, 1011);
				}
				
				if(dialog == DialogAction.SETPRO1) {
					this.changeQuestStep(env, 0, 1, false);
					qs.setStatus(QuestStatus.REWARD);
					this.updateQuestStatus(env);
					return this.sendQuestSelectionDialog(env);
				}
			}
			
			if (qs.getStatus() == QuestStatus.REWARD) {
				if(dialog == DialogAction.USE_OBJECT) {
					return this.sendQuestDialog(env, 10002);
				}
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}

	@Override
	public boolean onEnterWorldEvent(QuestEnv env) {
		Player player = env.getPlayer();
		if (player.getCommonData().getRace() != Race.ELYOS)
			return false;
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() == QuestStatus.NONE || qs.canRepeat()) {
			long lastOnline = player.getCommonData().getLastOnline().getTime();
			int secondsOffline = (int)((System.currentTimeMillis() / 1000) - lastOnline / 1000);
			if (secondsOffline <= 2592000 ) // 30 days
				return false;
			Storage storage = player.getInventory();
			if (storage.getItemCountByItemId(itemId) > 0) 
				return false;

			env.setQuestId(questId);
			if (QuestService.startQuest(env)) {
				giveQuestItem(env, itemId, 1, true);
				return true;
			}
		}
		return false;
	}

}
