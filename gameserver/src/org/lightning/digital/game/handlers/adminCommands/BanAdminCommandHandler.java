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
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.ban.AccountBanService;
import org.lightning.digital.game.services.ban.HDDBanService;
import org.lightning.digital.game.services.ban.IpBanService;
import org.lightning.digital.game.services.ban.MACBanService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
@AdminCommandName("ban")
public class BanAdminCommandHandler extends GeneralAdminCommandHandler {
	
	private static final String SYNTAX = "SYNTAX: //ban <account|ip|mac|hdd|> <add|delete> <account_id|ip|mac|hdd> <durationMinutes>";

	@Override
	public void execute(Player player, String... params) {
		if (params.length < 1 && params.length > 4 || params.length == 0) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, SYNTAX);
			return;
		}
		
		if (params[0].equals("account")) {
			if (params[1].equals("add")) {
				AccountBanService.getInstance().addBan(Integer.parseInt(params[2]));
				Player b = World.getInstance().findPlayerAccount(Integer.parseInt(params[2]));
				if (b != null) {
					b.getClientConnection().close(false);
				}
				TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Аккаунт: " + params[2] + " успешно заблокирован.");
			}
			else if (params[1].equals("delete")) {
				AccountBanService.getInstance().removeBan(Integer.parseInt(params[2]));
				TranslationService.getInstance().sendColorMessage(player, Color.RED, "Снять блокировку может только главный администратор!");
			}
		}
		else if (params[0].equals("mac")) {
			if (params[1].equals("add")) {
				MACBanService.getInstance().addBan(params[2]);
				TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "MAC: " + params[2] + " успешно заблокирован.");
			}
			else if (params[1].equals("delete")) {
				MACBanService.getInstance().removeBan(params[2]);
				TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Снять блокировку может только главный администратор!");
			}
		}
		else if (params[0].equals("hdd")) {
			if (params[1].equals("add")) {
				
				HDDBanService.getInstance().addBan(params[2]);
				TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "HDD: " + params[2] + " успешно заблокирован.");
			}
			else if (params[1].equals("delete")) {
				HDDBanService.getInstance().removeBan(params[2]);
				TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Снять блокировку может только главный администратор!");
			}
		}
		else if (params[0].equals("ip")) {
			if (params[1].equals("add")) {
				IpBanService.getInstance().addBan(params[2]);
				TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "IP: " + params[2] + " успешно заблокирован.");
			}
			else if (params[1].equals("delete")) {
				IpBanService.getInstance().removeBan(params[2]);
				TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Снять блокировку может только главный администратор!");
			}
			
		}
//		else if (params[0].equals("full")) {
//			if (params[1].equals("add")) {
//				IpBanService.getInstance().addBan(params[2], LocalDateTime.now().atZone(ZoneId.systemDefault()).plusMinutes(Integer.parseInt(params[3])).toLocalDateTime());
//			}
//			else if (params[1].equals("delete")) {
//				IpBanService.getInstance().removeBan(params[2]);
//			}
//		}
	}
}
