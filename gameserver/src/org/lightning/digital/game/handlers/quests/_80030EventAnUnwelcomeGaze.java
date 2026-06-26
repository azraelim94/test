/* This file is part of aion-lightning <aion-lightning.com>.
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

import org.lightning.digital.game.engines.quests.handler.HandlerResult;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.services.EventClientService;
import org.lightning.digital.game.services.QuestService;

/**
 * @author Rolandas
 */
@QuestID(80030)
public class _80030EventAnUnwelcomeGaze extends QuestHandler {

	private final static int questId = 80030;

	public _80030EventAnUnwelcomeGaze() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerQuestNpc(799766).addOnQuestStart(questId);
		qe.registerQuestNpc(799766).addOnTalkEvent(questId);
		qe.registerOnLevelUp(questId);
		qe.registerQuestItem(188051133, questId); // [Event] Charm Card
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		int targetId = env.getTargetId();
		QuestState qs = player.getQuestStateList().getQuestState(questId);

		if (qs == null || qs.getStatus() == QuestStatus.NONE)
			return false;

		if (qs.getStatus() == QuestStatus.START) {
			if (targetId == 799766) {
				if (env.getDialog() == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 1011);
				else if (env.getDialog() == DialogAction.QUEST_ACCEPT_1) {
					Storage storage = player.getInventory();
					if (storage.getItemCountByItemId(164002015) > 0)
						return sendQuestDialog(env, 2375);
					else
						return sendQuestDialog(env, 2716);
				}
				else if (env.getDialog() == DialogAction.SELECT_QUEST_REWARD) {
					if (qs.getQuestVarById(0) == 0)
						defaultCloseDialog(env, 0, 1, true, true, 0, 0, 164002015, 1);
					return sendQuestDialog(env, 5);
				}
				else if (env.getDialog() == DialogAction.SELECTED_QUEST_NOREWARD)
					return sendQuestRewardDialog(env, 799766, 5);
				else
					return sendQuestStartDialog(env);
			}
		}
		return sendQuestRewardDialog(env, 799766, 0);
	}

	@Override
	public HandlerResult onItemUseEvent(final QuestEnv env, Item item) {
		// check if the parent quest is active (you get Charm Cards)
		if (!EventClientService.getInstance().checkQuestIsActive(80029))
			return HandlerResult.UNKNOWN;

		final Player player = env.getPlayer();

		if (item.getItemId() == 188051133 && player.getCommonData().getRace().equals(Race.ELYOS)) {
			ThreadPoolManager.getInstance().schedule(() -> {
				Storage storage = player.getInventory();
				QuestStatus status = QuestStatus.NONE;

				if (storage.getItemCountByItemId(164002015) > 0) {
					status = getQuestUpdateStatus(player, questId);
					// got a Beritra's Gaze, then start me
					QuestService.startEventQuest(new QuestEnv(null, player, questId, 0), status);
				}
				if (storage.getItemCountByItemId(164002016) > 9) // Israphel's Glory
				{
					status = getQuestUpdateStatus(player, 80034);
					QuestService.startEventQuest(new QuestEnv(null, player, 80034, 0), status);
				}
				if (storage.getItemCountByItemId(164002017) > 4) // Siel's Gift
				{
					status = getQuestUpdateStatus(player, 80035);
					QuestService.startEventQuest(new QuestEnv(null, player, 80035, 0), status);
				}
				if (storage.getItemCountByItemId(164002018) > 0) // Aion's Grace
				{
					status = getQuestUpdateStatus(player, 80036);
					QuestService.startEventQuest(new QuestEnv(null, player, 80036, 0), status);
				}
			}, 10000);
			return HandlerResult.SUCCESS;
		}
		return HandlerResult.UNKNOWN;
	}

	final QuestStatus getQuestUpdateStatus(Player player, int questid) {
		QuestState qs = player.getQuestStateList().getQuestState(questid);
		QuestStatus status = qs == null ? QuestStatus.START : qs.getStatus();

		if (qs != null && questid != questId && status == QuestStatus.COMPLETE)
			status = QuestStatus.START;
		return status;
	}
	
	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (!EventClientService.getInstance().checkQuestIsActive(questId) && qs != null)
			QuestService.abandonQuest(player, questId);
		return true;
	}

}
