/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services;

import java.util.concurrent.Future;

import org.joda.time.DateTime;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerPunishmentsDAO;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_CAPTCHA;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUIT_RESPONSE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author lord_rex, Cura, nrg
 */
public class PunishmentService {
	
	/**
	 * This method will handle unbanning a character
	 * 
	 * @param player
	 * @param state
	 * @param delayInMinutes
	 */
	public static void unbanChar(int playerId) {
		MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).unpunishPlayer(playerId, PunishmentType.CHARBAN);
	}
	
	/**
	 * This method will handle banning a character
	 * 
	 * @param player
	 * @param state
	 * @param delayInMinutes
	 */
	public static void banChar(int playerId, int dayCount, String reason) {
		MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).punishPlayer(playerId, PunishmentType.CHARBAN, calculateDuration(dayCount));
		
		//if player is online - kick him
		Player player = World.getInstance().findPlayer(playerId);
		if(player != null)
		  player.getClientConnection().close(new SM_QUIT_RESPONSE(), false);
	}
	
	/**
	 * Calculates the timestamp when a given number of days is over
	 * 
	 * @param dayCount
	 * @return timeStamp
	 */
	public static long calculateDuration(int dayCount) {
		if(dayCount == 0)
			return Integer.MAX_VALUE; //int because client handles this with seconds timestamp in int
		
		DateTime dateTime = new DateTime().plusDays(dayCount);
		return (dateTime.getMillis() - System.currentTimeMillis()) / 1000;
	}



	/**
	 * This method will handle can or cant gathering
	 * 
	 * @param player
	 * @param captchaCount
	 * @param state
	 * @param delay
	 * @author Cura
	 */
	public static void setIsNotGatherable(Player player, int captchaCount, boolean state, long delay) {
		stopGatherableTask(player, false);

		if (state) {
			if (captchaCount < 3) {
				PacketSendUtility.sendPacket(player, new SM_CAPTCHA(captchaCount + 1, player.getCaptchaImage()));
			}
			else {
				player.setCaptchaWord(null);
				player.setCaptchaImage(null);
			}

			player.setGatherableTimer(delay);
			player.setStopGatherable(System.currentTimeMillis());
			scheduleGatherableTask(player, delay);
			MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).punishPlayer(player, PunishmentType.GATHER);
		}
		else {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400269));
			player.setCaptchaWord(null);
			player.setCaptchaImage(null);
			player.setGatherableTimer(0);
			player.setStopGatherable(0);
			MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).unpunishPlayer(player.getObjectId(), PunishmentType.GATHER);
		}
	}

	/**
	 * This method will stop the gathering task
	 * 
	 * @param player
	 * @param save
	 * @author Cura
	 */
	public static void stopGatherableTask(Player player, boolean save) {
		Future<?> gatherableTask = player.getController().getTask(TaskId.GATHERABLE);

		if (gatherableTask != null) {
			if (save) {
				long delay = player.getGatherableTimer();
				if (delay < 0)
					delay = 0;
				player.setGatherableTimer(delay);
			}
			player.getController().cancelTask(TaskId.GATHERABLE);
		}
	}

	/**
	 * This method will update the gathering status
	 * 
	 * @param player
	 * @author Cura
	 */
	public static void updateGatherableStatus(Player player) {
		if (player.isNotGatherable()) {
			long gatherableTimer = player.getGatherableTimer();

			if (gatherableTimer > 0) {
				scheduleGatherableTask(player, gatherableTimer);
				player.setStopGatherable(System.currentTimeMillis());
			}
		}
	}

	/**
	 * This method will schedule a gathering task
	 * 
	 * @param player
	 * @param gatherableTimer
	 * @author Cura
	 */
	private static void scheduleGatherableTask(final Player player, long gatherableTimer) {
		player.setGatherableTimer(gatherableTimer);
		player.getController().addTask(TaskId.GATHERABLE, ThreadPoolManager.getInstance().schedule(() -> {
			setIsNotGatherable(player, 0, false, 0);
		}, gatherableTimer));
	}

	/**
	 * PunishmentType
	 * 
	 * @author Cura
	 */
	public enum PunishmentType {
		PRISON,
		GATHER,
		CHARBAN
	}
}
