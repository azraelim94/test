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
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("morph")
public class MorphAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params == null || params.length != 1) {
			PacketSendUtility.sendMessage(player, "syntax //morph <NPC Id | cancel> ");
			return;
		}

		Player target = player;
		int param = 0;

		if (player.getTarget() instanceof Player)
			target = (Player) player.getTarget();

		if (!("cancel").startsWith(params[0].toLowerCase())) {
			try {
				param = Integer.parseInt(params[0]);

			}
			catch (NumberFormatException e) {
				PacketSendUtility.sendMessage(player, "Parameter must be an integer, or cancel.");
				return;
			}
		}

		/*if ((param != 0 && param < 200000) || param > 298021) {
			PacketSendUtility.sendMessage(admin, "Something wrong with the NPC Id!");
			return;
		}*/

		target.getTransformModel().apply(param);

		if (param == 0) {
			if (target.equals(player)) {
				PacketSendUtility.sendMessage(target, "Morph successfully cancelled.");
			}
			else {
				PacketSendUtility.sendMessage(target, "Your morph has been cancelled by " + player.getName() + ".");
				PacketSendUtility.sendMessage(player, "You have cancelled " + target.getName() + "'s morph.");
			}
		}
		else {
			if (target.equals(player)) {
				PacketSendUtility.sendMessage(target, "Successfully morphed to npcId " + param + ".");
			}
			else {
				PacketSendUtility.sendMessage(target, player.getName() + " morphs you into an NPC form.");
				PacketSendUtility.sendMessage(player, "You morph " + target.getName() + " to npcId " + param + ".");
			}
		}
	}

}
