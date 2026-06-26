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
package org.lightning.digital.game.services.ban;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Future;

import org.lightning.digital.game.configs.network.ServersConfig;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.chatserver.ChatServer;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author ViAl
 *
 */
public class ChatBanService {

	private static final Logger log = LoggerFactory.getLogger(ChatBanService.class);
	/**
	 * accountId - expiration time
	 */
	private static final Map<Integer,Long> bannedAccounts = new HashMap<Integer, Long>();
	
	public static void onLogin(final Player player) {
		try {
			Long expireTime = bannedAccounts.get(player.getPlayerAccount().getId());
			if(expireTime == null)
				return;
			Long now = System.currentTimeMillis();
			if(now > expireTime) {
				deleteBan(player.getPlayerAccount().getId());
				return;
			}
			Long restTime = expireTime - now;
			banOnlinePlayer(player, restTime);
		}
		catch(Exception e) {
			log.error("Error while login, player "+player.getName(), e);
		}
	}
	
	public static void banOnlinePlayer(final Player player, Long time) {
		player.setGagged(true);
		Future<?> task = player.getController().getTask(TaskId.GAG);
		if (task != null)
			player.getController().cancelTask(TaskId.GAG);
		player.getController().addTask(TaskId.GAG, ThreadPoolManager.getInstance().schedule(() -> {
			player.setGagged(false);
			PacketSendUtility.sendMessage(player, "You have been ungagged");
		}, time));
		
		if (ServersConfig.CHAT_SERVER_ENABLED)
			ChatServer.getInstance().sendPlayerGagPacket(player.getObjectId(), time);
		
		PacketSendUtility.sendMessage(player, "You are gagged for " + (time/1000/60) + " minutes.");
	}
	
	public static void banOfflinePlayer(int playerId, int accountId, Long expireTime) {
		ChatServer.getInstance().sendPlayerGagPacket(playerId, expireTime);
		saveBan(accountId, expireTime);
	}
	
	public static void unbanPlayer(Player player) {
		player.setGagged(false);
		Future<?> task = player.getController().getTask(TaskId.GAG);
		if (task != null)
			player.getController().cancelTask(TaskId.GAG);
		PacketSendUtility.sendMessage(player, "You have been ungagged");
	}
	
	public static void unbanOfflinePlayer(int playerId, int accountId) {
		ChatServer.getInstance().sendPlayerGagPacket(playerId, System.currentTimeMillis());
		deleteBan(accountId);
	}
	
	public static synchronized void deleteBan(Integer accountId) {
		bannedAccounts.remove(accountId);
	}
	
	public static synchronized void saveBan(Integer accountId, Long expireTime) {
		bannedAccounts.put(accountId, expireTime);
	}
}
