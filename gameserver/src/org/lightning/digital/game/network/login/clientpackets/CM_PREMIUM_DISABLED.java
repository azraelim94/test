/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.lightning.digital.game.network.login.clientpackets;

import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.login.LsClientPacket;
import org.lightning.digital.game.services.PrivilegesService;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * In this packet LoginServer is answering on GameServer request about valid premium.
 * 
 * @author WeRn
 */
public class CM_PREMIUM_DISABLED extends LsClientPacket {
	
	private static final Logger log = LoggerFactory.getLogger(CM_PREMIUM_DISABLED.class);

	private int accountId;
	private int currentPlayerId;

	public CM_PREMIUM_DISABLED(int opCode) {
		super(opCode);
	}

	@Override
	public void readImpl() {
		accountId = readD();
		currentPlayerId = readD();
	}

	@Override
	public void runImpl() {
		Player player = World.getInstance().findPlayer(currentPlayerId);
		if (accountId == player.getPlayerAccount().getId()) {
			player.getPlayerAccount().setPremiumEndTime(0);
			player.getPlayerAccount().setPremium(false);
			PrivilegesService.getInstance().removePremiumBuff(player);
			log.info("[CM_PREMIUM_DISABLED]: Remove premium account. AccountID: " + player.getPlayerAccount().getId() +   " ServerID: " + NetworkConfig.GAMESERVER_ID + 
					" CurrentTime: " + System.currentTimeMillis() / 1000 + ".");
		}
		else {
			log.error("[CM_PREMIUM_DISABLED]: Error. The account ID is not defined..");
		}
	}
}
