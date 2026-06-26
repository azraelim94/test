/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.money.requests;

import java.util.Iterator;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.OldNamesDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_RENAME;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;


/**
 * @author ViAl
 *
 */
public class RenamePlayerRequest extends DecreaseMoneyRequest {
	private Player player;
	private String newName;
	/**
	 * @param player
	 * @param reqId
	 * @param amount
	 * @param newName
	 */
	public RenamePlayerRequest(Player player, int amount, String newName) {
		super(player.getObjectId(), amount);
		this.player = player;
		this.newName = newName;
	}

	@Override
	public void onSuccess() {
		super.onSuccess();
		String oldName = player.getName();
		MySQLDataBaseLoader.get(OldNamesDAO.class).insertNames(player.getObjectId(), player.getName(), newName);
		player.getCommonData().setName(newName);

		Iterator<Player> onlinePlayers = World.getInstance().getPlayersIterator();
		while (onlinePlayers.hasNext()) {
			Player p = onlinePlayers.next();
			if (p != null && p.getClientConnection() != null)
				PacketSendUtility.sendPacket(p, new SM_RENAME(player.getObjectId(), oldName, newName));
		}
		MySQLDataBaseLoader.get(PlayerDAO.class).storePlayer(player);
	}
	
	@Override
	public void onFail() {
		PacketSendUtility.sendMessage(player, "You need to have "+getAmount()+" tolls to rename yourself.");
	}
}
