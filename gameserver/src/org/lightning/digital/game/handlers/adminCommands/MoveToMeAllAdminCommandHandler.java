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
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_SPAWN;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
@AdminCommandName("movetomeall")
public class MoveToMeAllAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params == null || params.length < 1) {
			PacketSendUtility.sendMessage(player, "syntax //movetomeall < all | elyos | asmos >");
			return;
		}

		if (params[0].equals("all")) {
			for (final Player p : World.getInstance().getAllPlayers()) {
				if (!p.equals(player)) {
					TeleportService2.teleportTo(p, player.getWorldId(), player.getInstanceId(), player.getX(), player.getY(),
							player.getZ(), player.getHeading());
					PacketSendUtility.sendPacket(p, new SM_PLAYER_SPAWN(p));

					PacketSendUtility.sendMessage(player, "Player " + p.getName() + " teleported.");
					PacketSendUtility.sendMessage(p, "Teleportd by " + player.getName() + ".");
				}
			}
		}

		if (params[0].equals("elyos")) {
			for (final Player p : World.getInstance().getAllPlayers()) {
				if (!p.equals(player)) {
					if (p.getRace() == Race.ELYOS) {
						TeleportService2.teleportTo(p, player.getWorldId(), player.getInstanceId(), player.getX(), player.getY(),
								player.getZ(), player.getHeading());
						PacketSendUtility.sendPacket(p, new SM_PLAYER_SPAWN(p));

						PacketSendUtility.sendMessage(player, "Player " + p.getName() + " teleported.");
						PacketSendUtility.sendMessage(p, "Teleportd by " + player.getName() + ".");
					}
				}
			}
		}

		if (params[0].equals("asmos")) {
			for (final Player p : World.getInstance().getAllPlayers()) {
				if (!p.equals(player)) {
					if (p.getRace() == Race.ASMODIANS) {
						TeleportService2.teleportTo(p, player.getWorldId(), player.getInstanceId(), player.getX(), player.getY(),
								player.getZ(), player.getHeading());
						PacketSendUtility.sendPacket(p, new SM_PLAYER_SPAWN(p));

						PacketSendUtility.sendMessage(player, "Player " + p.getName() + " teleported.");
						PacketSendUtility.sendMessage(p, "Teleportd by " + player.getName() + ".");
					}
				}
			}
		}
	}

}
