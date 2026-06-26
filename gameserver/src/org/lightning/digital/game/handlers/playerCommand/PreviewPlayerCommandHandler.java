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

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.commands.player.GeneralPlayerCommandHandler;
import org.lightning.digital.game.engines.commands.player.PlayerCommandName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_UPDATE_PLAYER_APPEARANCE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.ChatUtil;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("preview")
public class PreviewPlayerCommandHandler extends GeneralPlayerCommandHandler {
	
	private static final String SYNTAX = "Syntax: .preview <itemID>";

	@Override
	public void execute(Player player, String... params) {
		try {
			int itemId = 0;
			if(params[0].contains("item")) {
				itemId = ChatUtil.getItemId(params[0]);
			}
			else {
				itemId = Integer.parseInt(params[0]);
			}
			
			if(params.length == 1) { //.preview itemId
				ItemTemplate template = DataManager.ITEM_DATA.getItemTemplate(itemId);
				if(template == null) {
					TranslationService.getInstance().sendMessage(player, "Предмета с айди "+itemId+" не существует", "Item with id "+itemId+" doesnt exists.");
					return;
				}
				PacketSendUtility.sendPacket(player, new SM_UPDATE_PLAYER_APPEARANCE(player.getObjectId(), template));
				ThreadPoolManager.getInstance().schedule(() -> { 
					PacketSendUtility.sendPacket(player, new SM_UPDATE_PLAYER_APPEARANCE(player.getObjectId(), player.getEquipment().getEquippedForApparence()));
				}, 10000);
			}
			else if(params.length == 2) { //.preview itemId itemGroup
				String itemGroup = params[1];
				PacketSendUtility.sendPacket(player, new SM_UPDATE_PLAYER_APPEARANCE(player.getObjectId(), itemId, itemGroup));
				ThreadPoolManager.getInstance().schedule(() -> {
					PacketSendUtility.sendPacket(player, new SM_UPDATE_PLAYER_APPEARANCE(player.getObjectId(), player.getEquipment().getEquippedForApparence()));
				}, 10000);
			}
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, SYNTAX);
		}
	}

}
