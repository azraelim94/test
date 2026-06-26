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

import java.util.NoSuchElementException;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.PrisonService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.Util;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
@AdminCommandName("prison")
public class PrisonAdminCommandHandler extends GeneralAdminCommandHandler {
	
	private static final String SYNTAX = "SYNTAX: //prison add <playerName> <timeInMin>\n//prison delete <playerName>";

	@Override
	public void execute(Player player, String... params) {
		if (params.length == 0 || params.length > 3) {
			PacketSendUtility.sendMessage(player, SYNTAX);
			return;
		}
		
		if ("add".equalsIgnoreCase(params[0])) {
			try {
				Player p = World.getInstance().findPlayer(Util.convertName(params[1]));
				int delay = Integer.parseInt(params[2]);

				if (p != null) {
					PrisonService.getInstance().setIsInPrison(p, true, delay);
					PacketSendUtility.sendMessage(player, "Player " + p.getName() + " sent to prison for " + delay + ".");
				}
			}
			catch (Exception e) {
				PacketSendUtility.sendMessage(player, SYNTAX);
			}
		}
		else if ("delete".equalsIgnoreCase(params[0])) {
			try {
				Player p = World.getInstance().findPlayer(Util.convertName(params[1]));
				if (p != null) {
					PrisonService.getInstance().setIsInPrison(p, false, 0);
					PacketSendUtility.sendMessage(player, "Player " + p.getName() + " removed from prison.");
				}
			}
			catch (NoSuchElementException nsee) {
				PacketSendUtility.sendMessage(player, SYNTAX);
			}
			catch (Exception e) {
				PacketSendUtility.sendMessage(player, SYNTAX);
			}
		}
	}

}
