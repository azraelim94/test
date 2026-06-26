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

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.CubeExpandService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.Util;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
@AdminCommandName("addcube")
public class AddCubeAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params.length != 1) {
			PacketSendUtility.sendMessage(player, "Syntax: //addcube <player name>");
			return;
		}

		Player receiver = null;

		receiver = World.getInstance().findPlayer(Util.convertName(params[0]));

		if (receiver == null) {
			PacketSendUtility.sendMessage(player, "The player " + Util.convertName(params[0]) + " is not online.");
			return;
		}

		if (CubeExpandService.canExpand(receiver)) {
			CubeExpandService.npcExpand(receiver);
			PacketSendUtility.sendMessage(player,
					"9 cube slots successfully added to player " + receiver.getName() + "!");
			PacketSendUtility.sendMessage(receiver, "Admin " + player.getName() + " gave you a cube expansion!");
		} else {
			PacketSendUtility.sendMessage(player, "Cube expansion cannot be added to " + receiver.getName()
					+ "!\nReason: player cube already fully expanded.");
			return;
		}
	}

}
