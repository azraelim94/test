/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.adminCommands;

import java.util.Arrays;

import org.lightning.digital.game.configs.main.GSConfig;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_TITLE_INFO;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("set")
public class SetAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		Player target = null;
		VisibleObject creature = player.getTarget();

		if (player.getTarget() instanceof Player) {
			target = (Player) creature;
		}

		if (target == null) {
			PacketSendUtility.sendMessage(player, "You should select a target first!");
			return;
		}

		if (params.length < 2) {
			PacketSendUtility.sendMessage(player, "You should enter second params!");
			return;
		}
		String paramValue = params[1];

		if (params[0].equals("class")) {
			byte newClass;
			try {
				newClass = Byte.parseByte(paramValue);
			}
			catch (NumberFormatException e) {
				PacketSendUtility.sendMessage(player, "You should enter valid second params!");
				return;
			}

			PlayerClass oldClass = target.getPlayerClass();
			setClass(target, oldClass, newClass);
		}
		else if (params[0].equals("exp")) {
			long exp;
			try {
				exp = Long.parseLong(paramValue);
			}
			catch (NumberFormatException e) {
				PacketSendUtility.sendMessage(player, "You should enter valid second params!");
				return;
			}

			target.getCommonData().setExp(exp);
			PacketSendUtility.sendMessage(player, "Set exp of target to " + paramValue);
		}
		else if (params[0].equals("ap")) {
			int ap;
			try {
				ap = Integer.parseInt(paramValue);
			}
			catch (NumberFormatException e) {
				PacketSendUtility.sendMessage(player, "You should enter valid second params!");
				return;
			}

			AbyssPointsService.getInstance().increase(target, ap);
			if (target == player) {
				PacketSendUtility.sendMessage(player, "Set your Abyss Points to " + ap + ".");
			}
			else {
				PacketSendUtility.sendMessage(player, "Set " + target.getName() + " Abyss Points to " + ap + ".");
				PacketSendUtility.sendMessage(target, "Admin set your Abyss Points to " + ap + ".");
			}
		}
		else if (params[0].equals("gp")) {
			int gp;
			try {
				gp = Integer.parseInt(paramValue);
			}
			catch (NumberFormatException e) {
				PacketSendUtility.sendMessage(player, "You should enter valid second params!");
				return;
			}

			GloryPointsService.getInstance().increase(target, gp);
			if (target == player) {
				PacketSendUtility.sendMessage(player, "Set your Glory Points to " + gp + ".");
			}
			else {
				PacketSendUtility.sendMessage(player, "Set " + target.getName() + " Glory Points to " + gp + ".");
				PacketSendUtility.sendMessage(target, "Admin set your Glory Points to " + gp + ".");
			}
		}
		else if (params[0].equals("level")) {

			int level;
			try {
				level = Integer.parseInt(paramValue);
			}
			catch (NumberFormatException e) {
				PacketSendUtility.sendMessage(player, "You should enter valid second params!");
				return;
			}

			if (level <= GSConfig.PLAYER_MAX_LEVEL) {
				int questId = target.getRace() == Race.ELYOS ? 1007 : 2009;
				QuestState qs = target.getQuestStateList().getQuestState(questId);

				if (!target.getPlayerClass().isStartingClass() && level >= 10) {
					if (qs == null) {
						target.getQuestStateList().addQuest(questId, new QuestState(questId, QuestStatus.COMPLETE, 0, 0, null, 0, null));
						PacketSendUtility.sendPacket(target, new SM_QUEST_ACTION(questId, QuestStatus.COMPLETE.value(), 0, 0));
					}
					else if (qs.getStatus() != QuestStatus.COMPLETE) {
						qs.setStatus(QuestStatus.COMPLETE);
						PacketSendUtility.sendPacket(target, new SM_QUEST_ACTION(questId, qs.getStatus(), qs.getQuestVars()
							.getQuestVars(), qs.getFlags()));
					}
					target.getCommonData().setDaeva(true);
					target.getController().upgradePlayer();
				}
				else if (level < 10 && qs == null) {
					// don't delete ceremony quest
					target.getCommonData().setDaeva(false);
				}
				target.getCommonData().setLevel(level);
			}
			
			PacketSendUtility.sendMessage(player, "Set " + target.getCommonData().getName() + " level to " + level);
		}
		else if (params[0].equals("title")) {

			int titleId;
			try {
				titleId = Integer.parseInt(paramValue);
			}
			catch (NumberFormatException e) {
				PacketSendUtility.sendMessage(player, "You should enter valid second params!");
				return;
			}

			if (titleId <= 160)
				setTitle(target, titleId);
			PacketSendUtility.sendMessage(player, "Set " + target.getCommonData().getName() + " title to " + titleId);

		}
	}

	private void setTitle(Player player, int value) {
		PacketSendUtility.sendPacket(player, new SM_TITLE_INFO(value));
		PacketSendUtility.broadcastPacket(player, (new SM_TITLE_INFO(player, value)));
		player.getCommonData().setTitleId(value);
	}

	private void setClass(Player player, PlayerClass oldClass, byte value) {
		PlayerClass playerClass = PlayerClass.getPlayerClassById(value);
		int level = player.getLevel();
		if (level < 9) {
			PacketSendUtility.sendMessage(player, "You can only switch class after reach level 9");
			return;
		}
		if (Arrays.asList(1, 2, 4, 5, 7, 8, 10, 11, 13, 14, 16).contains(oldClass.ordinal())) {
			PacketSendUtility.sendMessage(player, "You already switched class");
			return;
		}
		int newClassId = playerClass.ordinal();
		switch (oldClass.ordinal()) {
			case 0:
				if (newClassId == 1 || newClassId == 2)
					break;
			case 3:
				if (newClassId == 4 || newClassId == 5)
					break;
			case 6:
				if (newClassId == 7 || newClassId == 8)
					break;
			case 9:
				if (newClassId == 10 || newClassId == 11)
					break;
			case 12:
				if (newClassId == 13 || newClassId == 14)
					break;
			case 15:
				if (newClassId == 16)
					break;
			default:
				PacketSendUtility.sendMessage(player, "Invalid class switch chosen");
				return;
		}
		player.getCommonData().setPlayerClass(playerClass);
		player.getController().upgradePlayer();
		PacketSendUtility.sendMessage(player, "You have successfuly switched class");
	}

}
