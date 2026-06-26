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
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.PlayerInfo;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;

/**
 * @author WeRn
 *
 */
@AdminCommandName("player")
public class PlayerAdminCommandHandler extends GeneralAdminCommandHandler {
	
	private static final String SYNTAX = "SYNTAX: //player <name>";

	@Override
	public void execute(Player player, String... params) {
		if (params.length == 0) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, SYNTAX);
			return;
		}
		PlayerInfo info = MySQLDataBaseLoader.get(PlayerDAO.class).getPlayerInfo(params[0]);
		if (info == null) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Игрок не найден.");
		}
		StringBuilder sb = new StringBuilder();
		sb.append("Player info:\n");
		sb.append("--------------------\n");
		sb.append("PlayerID: " + info.getPlayerId() + "\n");
		sb.append("PlayerName: " + info.getPlayerName() + "\n");
		sb.append("AccountID: " + info.getAccountId() + "\n");
		sb.append("Race: " + info.getRace() + "\n");
		sb.append("PlayerClass: " + info.getPlayerClass() + "\n");
		sb.append("Is online: " + info.getAccountId() + "\n");
		sb.append("Last online: " + info.getLastOnline() + "\n");
		sb.append("--------------------\n");
		TranslationService.getInstance().sendMessage(player, sb.toString());
	}
}
