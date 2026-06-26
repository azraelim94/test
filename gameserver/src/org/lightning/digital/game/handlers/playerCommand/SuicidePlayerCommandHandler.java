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
package org.lightning.digital.game.handlers.playerCommand;

import org.lightning.digital.game.controllers.observer.ItemUseObserver;
import org.lightning.digital.game.engines.commands.player.GeneralPlayerCommandHandler;
import org.lightning.digital.game.engines.commands.player.PlayerCommandName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.player.CommandCooldown;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_USE_OBJECT;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("suicide")
public class SuicidePlayerCommandHandler extends GeneralPlayerCommandHandler {
	
	private static final String SYNTAX = "Syntax: .suicide";

	@Override
	public void execute(Player player, String... params) {
		CommandCooldown cc = player.getCommandCooldown("suicide");
		
		if (cc != null) {
			if (cc.getEndTimeToSeconds() > System.currentTimeMillis() / 1000) {
				TranslationService.getInstance().sendColorMessage(player, Color.ERROR, 
						"Команду можно использовать не чаще чем раз в 20 минут. Осталось: " + cc.getCooldown() + " cекунд.",
						"The command can be used no more than once every 20 minutes. Left: " + cc.getCooldown() + " second.",
						"该命令每5分钟不能使用一次。 左: " + cc.getCooldown() + " 秒.");
				return;
			}
			else {
				player.removeCommandCooldown("suicide");
			}
		}
		
		try {
			final ItemUseObserver observer = new ItemUseObserver() {
				@Override
				public void abort() {
					player.getController().cancelTask(TaskId.ACTION_ITEM_NPC);
					PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, player.getObjectId()), true);
					PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), player.getObjectId(), 0, 2));
					player.getObserveController().removeObserver(this);
				}
			};
			player.getObserveController().addObserver(observer);
			PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), player.getObjectId(), 15 * 1000, 1));
			PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.START_QUESTLOOT, 0, player.getObjectId()), true);
			player.getController().addTask(TaskId.ACTION_ITEM_NPC, ThreadPoolManager.getInstance().schedule(() -> {
				PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, player.getObjectId()), true);
				PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), player.getObjectId(), 15 * 1000, 2));
				player.getObserveController().removeObserver(observer);
				player.getController().onAttack(player, 300000, true);
				player.createNewCommandCooldown("suicide", 20 * 60, System.currentTimeMillis());
				TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Вы совершили самоубийство.", "You committed suicide.", "你自杀了");
			}, 15 * 1000));	
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, SYNTAX);
		}
	}

}
