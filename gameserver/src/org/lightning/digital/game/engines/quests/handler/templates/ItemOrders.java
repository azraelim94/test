/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.engines.quests.handler.templates;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.quests.handler.HandlerResult;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Altaress, Bobobear
 */
public class ItemOrders extends QuestHandler {

	private static final Logger log = LoggerFactory.getLogger(ItemOrders.class);

	private int startItemId;
	private final int talkNpc1;
	private final int talkNpc2;
	private final Set<Integer> endNpcs = new HashSet<Integer>();

	public ItemOrders(int questId, int talkNpc1, int talkNpc2, List<Integer> endNpcIds) {
		super(questId);
		this.talkNpc1 = talkNpc1;
		this.talkNpc2 = talkNpc2;
		if (endNpcIds != null) {
			endNpcs.addAll(endNpcIds);
			endNpcs.remove(0);
		}
	}

	@Override
	protected void onWorkItemsLoaded() {
		if (workItems == null) {
			log.warn("Q{} is not ItemOrders quest.", questId);
			return;
		}
		if (workItems.size() > 1) {
			log.warn("Q{} has more than 1 work item.", questId);
		}
		this.startItemId = workItems.get(0).getItemId();
	}

	@Override
	public void register() {
		qe.registerQuestItem(startItemId, questId);
		if (talkNpc1 != 0) {
			qe.registerQuestNpc(talkNpc1).addOnTalkEvent(questId);
		}
		if (talkNpc2 != 0) {
			qe.registerQuestNpc(talkNpc2).addOnTalkEvent(questId);
		}
		Iterator<Integer> iterator = endNpcs.iterator();
		while (iterator.hasNext()) {
			int endNpc = iterator.next();
			qe.registerQuestNpc(endNpc).addOnTalkEvent(getQuestId());
		}
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();
		int targetId = env.getTargetId();

		if (qs == null || qs.getStatus() == QuestStatus.NONE || qs.canRepeat()) {
			if (targetId == 0) { 
				if (dialog == DialogAction.QUEST_ACCEPT_1) {
					if (player.getInventory().getItemCountByItemId(startItemId) > 0) {
						QuestService.startQuest(env);
					}
					else {
						int requiredItemNameId = DataManager.ITEM_DATA.getItemTemplate(startItemId).getNameId();
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_QUEST_ACQUIRE_ERROR_INVENTORY_ITEM(new DescriptionId(requiredItemNameId)));
					}
					return closeDialogWindow(env);
				}
			}
		}
		else if (qs != null && qs.getStatus() == QuestStatus.START) {
			if ((targetId == talkNpc1 && talkNpc1 != 0) || ( targetId == talkNpc2 && talkNpc2 != 0)) { 
				if (dialog == DialogAction.QUEST_SELECT) {
					return sendQuestDialog(env, 1352);
				}
				else if (dialog == DialogAction.SETPRO1) {
					return defaultCloseDialog(env, 0, 1, true, false);
				}
			}
			else	if ((talkNpc1 == 0) && (talkNpc2 == 0) && endNpcs.contains(targetId)) { 
				if (dialog == DialogAction.QUEST_SELECT) {
					return sendQuestDialog(env, 2375);
				}
				else if (dialog == DialogAction.SELECT_QUEST_REWARD) {
					return defaultCloseDialog(env, 0, 1, true, true);
				}
			}
		}
		else if (qs != null && qs.getStatus() == QuestStatus.REWARD) {
			if (endNpcs.contains(targetId)) {
				switch (dialog) {
					case USE_OBJECT: {
						return sendQuestDialog(env, 2375);
					}
					default: {
						return sendQuestEndDialog(env);
					}
				}
			}
		}
		return false;
	}
	
	@Override
	public HandlerResult onItemUseEvent(QuestEnv env, Item item) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() == QuestStatus.NONE || qs.canRepeat()) {
			return HandlerResult.fromBoolean(sendQuestDialog(env, 4));
		}
		return HandlerResult.FAILED;
	}

	@Override
	public HashSet<Integer> getNpcIds() {
		if (constantSpawns == null) {
			constantSpawns = new HashSet<>();
			if (talkNpc1 != 0)
				constantSpawns.add(talkNpc1);
			if (talkNpc2 != 0)
				constantSpawns.add(talkNpc2);
			if (endNpcs != null)
				constantSpawns.addAll(endNpcs);
		}
		return constantSpawns;
	}

}
