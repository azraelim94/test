/*
 * This file is part of Aion Lightning <aion-lightning.org>.
 *
 *  Aion Lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Aion Lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Aion Lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.instances.cromedesTrial;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.instance.handler.InstanceHandler;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author Gigi
 * @Modified bobobear, Majka
 */
@AIName("krmagas")
public class KromedesMagasAI2 extends NpcAI2 {
	
	@Override
	public boolean onDialogSelect(final Player player, int dialogId, int questId, int extendedRewardIndex) {
		InstanceHandler instanceHandler = getPosition().getWorldMapInstance().getInstanceHandler();

		// If player is running quest 18602 (Elyos) or 28602 (Asmodians) dialog id is SETPRO2
		if(questId == 18602 || questId == 28602) {
			QuestState qs = player.getQuestStateList().getQuestState(questId);
			
			if(qs != null && qs.getStatus() == QuestStatus.START) {					
				if(qs.getQuestVarById(0) == 1) {
					QuestEnv env = new QuestEnv(getOwner(), player, questId, dialogId);
					if (QuestEngine.getInstance().onDialog(env)) {
            return true;
					}
				}
			}
		}
		
		if (dialogId == DialogAction.SETPRO1.id())
			instanceHandler.handleUseItemFinish(player, getOwner());
		else if (dialogId == DialogAction.SELECT_ACTION_1012.id())
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 1012));
		return true;
	}

	@Override
	protected void handleDialogStart(Player player) {
		// If player is running quest 18602 (Elyos) or 28602 (Asmodians) dialog id is 1352
		int questId = 0;
		if(player.getRace() == Race.ELYOS) {
			questId = 18602;
		} else if(player.getRace() == Race.ASMODIANS) {
			questId = 28602;
		}
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		
		if(qs != null && qs.getStatus() == QuestStatus.START) {
			if(qs.getQuestVarById(0) == 1) {
				QuestEnv env = new QuestEnv(getOwner(), player, questId, -1);
				if (QuestEngine.getInstance().onDialog(env))
					return;
			}
		}
		
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 1011));
	}
}
