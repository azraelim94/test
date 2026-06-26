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
package org.lightning.digital.game.services;

import java.util.Iterator;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.LegionDAO;
import org.lightning.digital.game.database.dao.OldNamesDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_RENAME;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.player.PlayerService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 */
public class RenameService {

	public static boolean renamePlayer(Player player, String oldName, String newName, int item, boolean notItem) {
		if (!NameRestrictionService.isValidName(newName)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400151));
			return false;
		}
		if (NameRestrictionService.isForbiddenWord(newName)) {
			PacketSendUtility.sendMessage(player, "You are trying to use a forbidden name. Choose another one!");
			return false;
		}
		if (!PlayerService.isFreeName(newName)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400155));
			return false;
		}
		if (player.getName().equals(newName)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400153));
			return false;
		}
		if (!notItem) {
			if ((player.getInventory().getItemByObjId(item).getItemId() != 169670000 && player.getInventory().getItemByObjId(item).getItemId() != 169670001)
				|| (!player.getInventory().decreaseByObjectId(item, 1))) {
				AuditLogger.info(player, "Try rename youself without coupon.");
				return false;
			}
		}
		MySQLDataBaseLoader.get(OldNamesDAO.class).insertNames(player.getObjectId(), player.getName(), newName);
		player.getCommonData().setName(newName);
		
		Iterator<Player> onlinePlayers = World.getInstance().getPlayersIterator();
		while (onlinePlayers.hasNext()) {
			Player p = onlinePlayers.next();
			if (p != null && p.getClientConnection() != null)
				PacketSendUtility.sendPacket(p, new SM_RENAME(player.getObjectId(), oldName, newName));
		}
		//LegionMemberContainer
		if (player.getLegion() != null) {
			LegionService.getInstance().getLegionMemberContainer().updatePlayerName(oldName, player);
		}
		//PlayerContainer
		World.getInstance().getPlayerContainer().updatePlayerName(oldName, player);
		MySQLDataBaseLoader.get(PlayerDAO.class).storePlayer(player);

		return true;
	}

	public static boolean renameLegion(Player player, String name, int item) {
		if (!player.isLegionMember())
			return false;
		if (!LegionService.getInstance().isValidName(name)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400152));
			return false;
		}
		if (NameRestrictionService.isForbiddenWord(name)) {
			PacketSendUtility.sendMessage(player, "You are trying to use a forbidden name. Choose another one!");
			return false;
		}
		if (MySQLDataBaseLoader.get(LegionDAO.class).isNameUsed(name)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400156));
			return false;
		}
		if (player.getLegion().getLegionName().equals(name)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400154));
			return false;
		}
		if ((player.getInventory().getItemByObjId(item).getItemId() != 169680000 && player.getInventory()
			.getItemByObjId(item).getItemId() != 169680001)
			|| (!player.getInventory().decreaseByObjectId(item, 1))) {
			AuditLogger.info(player, "Try rename legion without coupon.");
			return false;
		}
		LegionService.getInstance().setLegionName(player.getLegion(), name, true);

		return true;
	}
}
