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
import org.lightning.digital.game.network.login.LoginServer;
import org.lightning.digital.game.network.login.serverpackets.SM_CHANGE_ALLOWED_HDD_SERIAL;
import org.lightning.digital.game.network.login.serverpackets.SM_CHANGE_ALLOWED_IP;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("lock")
public class LockPlayerCommandHandler extends GeneralPlayerCommandHandler {
	
	private static final String SYNTAX = ".lock enable ip\n.lock enable pc\n.lock disable ip\n.lock disable pc";

	@Override
	public void execute(Player player, String... params) {
		try {
			String cmd = params[0];
			String mode = params[1];
			if(cmd.equalsIgnoreCase("enable")) {
				if(mode.equalsIgnoreCase("ip")) {
					LoginServer.getInstance().sendPacket(new SM_CHANGE_ALLOWED_IP(player.getPlayerAccount().getId(), player.getClientConnection().getIP()));
					PacketSendUtility.sendMessage(player, "You account was locked on "+player.getClientConnection().getIP()+" ip. You will not be able to login on this account with different IP address more.");
				}
				else if(mode.equalsIgnoreCase("pc")) {
					LoginServer.getInstance().sendPacket(new SM_CHANGE_ALLOWED_HDD_SERIAL(player.getPlayerAccount().getId(), player.getClientConnection().getHddSerial()));
					PacketSendUtility.sendMessage(player, "You account was locked on PC which you are logged from now. You will not be able to login on this account from other PC more.");
				}
				else {
					PacketSendUtility.sendMessage(player, SYNTAX);
				}
			}
			else if(cmd.equalsIgnoreCase("disable")) {
				if(mode.equalsIgnoreCase("ip")) {
					LoginServer.getInstance().sendPacket(new SM_CHANGE_ALLOWED_IP(player.getPlayerAccount().getId(), ""));
					PacketSendUtility.sendMessage(player, "IP lock disabled.");
				}
				else if(mode.equalsIgnoreCase("pc")) {
					LoginServer.getInstance().sendPacket(new SM_CHANGE_ALLOWED_HDD_SERIAL(player.getPlayerAccount().getId(), ""));
					PacketSendUtility.sendMessage(player, "PC lock disabled.");
				}
				else {
					PacketSendUtility.sendMessage(player, SYNTAX);
				}
			}
			else {
				PacketSendUtility.sendMessage(player, SYNTAX);
			}
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, SYNTAX);
		}
	}

}
