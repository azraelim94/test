/*
 * This file is part of aion-lightning <aion-lightning.com>.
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
package org.lightning.digital.game.handlers.ai.events;

import org.joda.time.DateTime;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author xTz, modified bobobear
 */
@AIName("code_red_nurse")
public class CodeRedNurserAI2 extends GeneralNpcAI2 {

  	@Override
	protected void handleDialogStart(Player player) {
        switch (getNpcId()) {
            case 831435: //Jorpine (MON-THU)
            case 831436: //Yennu (MON-THU)
            case 831437: //Dalloren (FRI-SAT)
            case 831518: //Dalliea (FRI-SAT)
            case 831441: //Hylian (MON-THU)
            case 831442: //Rordah (MON-THU)
            case 831443: //Mazka (FRI-SAT)
            case 831524: { //Desha (FRI-SAT)
				super.handleDialogStart(player);
				break;
			}
			default: {
				PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 1011));
				break;
			}
		}
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		QuestEnv env = new QuestEnv(getOwner(), player, questId, dialogId);
		env.setExtendedRewardIndex(extendedRewardIndex);
		if (QuestEngine.getInstance().onDialog(env) && dialogId != DialogAction.SETPRO1.id()) {
			return true;
		}
		if (dialogId == DialogAction.SETPRO1.id()) {
			int skillId = 0;
			int RemoveSkillId = 0;
			switch (getNpcId()) {
				case 831435:  //Jorpine (MON-THU)
				case 831441: {//Hylian (MON-THU)
					RemoveSkillId =21281;
					skillId = 21280;
					break;
				}
				case 831436: //Yennu (MON-THU)
				case 831442: { //Rordah (MON-THU)
					RemoveSkillId =21280;
					skillId = 21281;
					break;
				}
				case 831437: //Dalloren (FRI-SAT)
				case 831524: { //Desha (FRI-SAT)
					RemoveSkillId =21283;
					skillId = 21309;
					break;
				}
				case 831518: //Dalliea (FRI-SAT)
				case 831443: { //Mazka (FRI-SAT)
					RemoveSkillId =21309;
					skillId = 21283;
					break;
				}
			}
			//only one buff at the same time
			player.getEffectController().removeEffect(RemoveSkillId);
			SkillEngine.getInstance().getSkill(getOwner(), skillId, 1, player).useWithoutPropSkill();
		}
		else if (dialogId == DialogAction.QUEST_SELECT.id() && questId != 0) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), dialogId, questId));
		}
		return true;
	}

	@Override
	protected void handleSpawned() {
		DateTime now = DateTime.now();
		int currentDay = now.getDayOfWeek();
		switch (getNpcId()) {
			case 831435: //Jorpine (MON-THU)
			case 831436: //Yennu (MON-THU)
			case 831441: //Hylian (MON-THU)
			case 831442:  {//Rordah (MON-THU)
				if (currentDay >= 1 && currentDay <= 4)
					super.handleSpawned();
				else
					if (!isAlreadyDead())
						getOwner().getController().onDelete();
				break;
			}
			case 831437: //Dalloren (FRI-SAT)
			case 831518: //Dalliea (FRI-SAT)
			case 831443: //Mazka (FRI-SAT)
			case 831524: { //Deshna (FRI-SAT)
				if (currentDay >= 5 && currentDay <= 7)
					super.handleSpawned();
				else
					if (!isAlreadyDead())
						getOwner().getController().onDelete();
				break;
			}
		}
	}
}