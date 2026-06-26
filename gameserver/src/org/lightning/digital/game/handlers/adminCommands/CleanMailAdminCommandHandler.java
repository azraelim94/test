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
import org.lightning.digital.game.database.dao.MailDAO;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("cleanmail")
public class CleanMailAdminCommandHandler extends GeneralAdminCommandHandler {

	private static final String SYNTAX = "Syntax: //cleanmail player_name";
	
	@Override
	public void execute(Player player, String... params) {
		try {
			String pName = params[0];
			if(MySQLDataBaseLoader.get(MailDAO.class).cleanMail(pName))
				PacketSendUtility.sendMessage(player, "Mailbox for "+pName+" cleaned.");
			else
				PacketSendUtility.sendMessage(player, SYNTAX);
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, SYNTAX);
		}
	}

}
