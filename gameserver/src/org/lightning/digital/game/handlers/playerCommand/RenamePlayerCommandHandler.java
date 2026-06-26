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

import org.lightning.digital.game.engines.commands.player.GeneralPlayerCommandHandler;
import org.lightning.digital.game.engines.commands.player.PlayerCommandName;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.RenameService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("rename_player")
public class RenamePlayerCommandHandler extends GeneralPlayerCommandHandler {

	private static final String SYNTAX = "Syntax: .rename_player <NewName>";
	
	@Override
	public void execute(Player player, String... params) {
		try {
			if(params.length < 1) {
				PacketSendUtility.sendMessage(player, SYNTAX);
				return;
			}
			String newName = params[0];
			if (player.getInventory().getItemCountByItemId(186000177) < 2000) {
				TranslationService.getInstance().sendMessage(player, "Нехватает Монет.", "Not enough Coins.");
				return;
			}
			if (RenameService.renamePlayer(player, player.getName(), newName, 0, true)) {
				player.getInventory().decreaseByItemId(186000177, 2000);
			}
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, SYNTAX);
		}
	}

}
