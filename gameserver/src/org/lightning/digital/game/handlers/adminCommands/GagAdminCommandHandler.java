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

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.ban.ChatBanService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.Util;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
@AdminCommandName("gag")
public class GagAdminCommandHandler extends GeneralAdminCommandHandler {
	
	private static final String SYNTAX = "SYNTAX: //gag add <playerName> <timeInMin>\n//gag delete <playerName>";

	@Override
	public void execute(Player player, String... params) {
		if (params == null || params.length < 1) {
			PacketSendUtility.sendMessage(player, SYNTAX);
			return;
		}
		
		if ("add".equalsIgnoreCase(params[0])) {
			String name = Util.convertName(params[1]);
			int time = 0;
			if (params.length > 1) {
				try {
					time = Integer.parseInt(params[2]);
				}
				catch (NumberFormatException e) {
					PacketSendUtility.sendMessage(player, SYNTAX);
					return;
				}
			}
			
			final Player p = World.getInstance().findPlayer(name);
			if (p != null) {
				ChatBanService.banOnlinePlayer(p, time * 60000L);
				long expireTime = System.currentTimeMillis() + time * 60000L;
				ChatBanService.saveBan(p.getPlayerAccount().getId(), expireTime);
				PacketSendUtility.sendMessage(player, "Player " + name + " gagged" + (time != 0 ? " for " + time + " minutes" : ""));
				return;
			}
			else {
				int playerId = MySQLDataBaseLoader.get(PlayerDAO.class).getPlayerIdByName(name);
				if(playerId == 0) {
					PacketSendUtility.sendMessage(player, "Player " + name + " was not found!");
					PacketSendUtility.sendMessage(player, SYNTAX);
					return;
				}
				int accountId = MySQLDataBaseLoader.get(PlayerDAO.class).getAccountIdByName(name);
				ChatBanService.banOfflinePlayer(playerId, accountId, time * 60000L);
			}
		}
		else if ("delete".equalsIgnoreCase(params[0])) {
			String name = Util.convertName(params[1]);
			Player p = World.getInstance().findPlayer(name);
			if (p == null) {
				PacketSendUtility.sendMessage(player, "Player " + name + " was not found!");
				PacketSendUtility.sendMessage(player, SYNTAX);
				return;
			}

			ChatBanService.unbanPlayer(p);
			ChatBanService.deleteBan(p.getPlayerAccount().getId());

			PacketSendUtility.sendMessage(player, "Player " + name + " ungagged");
		}


	}

}
