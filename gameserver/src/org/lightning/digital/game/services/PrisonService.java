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
package org.lightning.digital.game.services;

import java.util.concurrent.Future;

import org.lightning.digital.game.configs.network.ServersConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerPunishmentsDAO;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.chatserver.ChatServer;
import org.lightning.digital.game.services.PunishmentService.PunishmentType;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.models.WorldMapType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PrisonService {
	
	private static final Logger log = LoggerFactory.getLogger(PrisonService.class);
	
	public PrisonService() {
		log.info("[PrisonService]: Load service.");
	}

	/**
	 * This method will handle moving or removing a player from prison
	 */
	public void setIsInPrison(Player player, boolean state, long delayInMinutes) {
		stopPrisonTask(player, false);
		if (state) {
			long prisonTimer = player.getPrisonTimer();
			if (delayInMinutes > 0) {
				prisonTimer = delayInMinutes * 60000L;
				schedulePrisonTask(player, prisonTimer);
				PacketSendUtility.sendMessage(player, "You have been teleported to prison for a time of " + delayInMinutes
					+ " minutes.\n If you disconnect the time stops and the timer of the prison'll see at your next login.");
			}
			
			if (ServersConfig.CHAT_SERVER_ENABLED)
				ChatServer.getInstance().sendPlayerLogout(player);

			player.setStartPrison(System.currentTimeMillis());
			TeleportService2.teleportToPrison(player);
			MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).punishPlayer(player, PunishmentType.PRISON);
		}
		else {
			PacketSendUtility.sendMessage(player, "You come out of prison.");
			
			if (ServersConfig.CHAT_SERVER_ENABLED)
				PacketSendUtility.sendMessage(player, "To use global chats again relog!");
				
			player.setPrisonTimer(0);

			TeleportService2.moveToBindLocation(player, true);

			MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).unpunishPlayer(player.getObjectId(), PunishmentType.PRISON);
		}
	}

	/**
	 * This method will stop the prison task
	 */
	public void stopPrisonTask(Player player, boolean save) {
		Future<?> prisonTask = player.getController().getTask(TaskId.PRISON);
		if (prisonTask != null) {
			if (save) {
				long delay = player.getPrisonTimer();
				if (delay < 0)
					delay = 0;
				player.setPrisonTimer(delay);
			}
			player.getController().cancelTask(TaskId.PRISON);
		}
	}

	/**
	 * This method will update the prison status
	 */
	public void updatePrisonStatus(final Player player) {
		if (player.isInPrison()) {
			long prisonTimer = player.getPrisonTimer();
			if (prisonTimer > 0) {
				schedulePrisonTask(player, prisonTimer);
				int timeInPrison = (int) (prisonTimer / 60000);

				if (timeInPrison <= 0)
					timeInPrison = 1;

				PacketSendUtility.sendMessage(player, "You are still in prison for " + timeInPrison + " minute" + (timeInPrison > 1 ? "s" : "") + ".");
				player.setStartPrison(System.currentTimeMillis());
			}
			
			if (player.getWorldId() != WorldMapType.DF_PRISON.getId() && player.getWorldId() != WorldMapType.DE_PRISON.getId()) {
				PacketSendUtility.sendMessage(player, "You will be teleported to prison in one minute!");
				ThreadPoolManager.getInstance().schedule(() -> {
					TeleportService2.teleportToPrison(player);
				}, 60000);
			}				
		}
	}

	/**
	 * This method will schedule a prison task
	 */
	private void schedulePrisonTask(final Player player, long prisonTimer) {
		player.setPrisonTimer(prisonTimer);
		player.getController().addTask(TaskId.PRISON, ThreadPoolManager.getInstance().schedule(() -> {
			setIsInPrison(player, false, 0);
		}, prisonTimer));
	}
	
	public static final PrisonService getInstance() {
		return SingletonHolder.instance;
	}
	
	private static class SingletonHolder {
		protected static final PrisonService instance = new PrisonService();
	}
}
