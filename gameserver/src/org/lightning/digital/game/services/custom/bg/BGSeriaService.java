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
package org.lightning.digital.game.services.custom.bg;

import java.util.concurrent.TimeUnit;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerVarsDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.ColoredMessagesService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Alexey
 *
 */
public class BGSeriaService {

	private static final Logger log = LoggerFactory.getLogger("BG_STREAK_LOG");
	
	private static final long STREAK_EXPIRE_TIME = TimeUnit.HOURS.toMillis(1);
	private static final String STREAK_TIME_VAR = "bg_streak_time";
	private static final String STREAK_COUNT_VAR = "bg_streak_count";
	
	public static void onWin(Player player) {
		try {
			if(isSeriaExpired(player)) {
				increaseStreak(player);
				sendGreenMessage(player, "Начата серия побед на БГ! Побед одержано: 1","New BG win streak seria started! Wins: 1");
			}
			else {
				increaseStreak(player);
				sendGreenMessage(player, "Поздравляем! Вы совершили серию из "+player.getVarInt(STREAK_COUNT_VAR)+" побед на бг!", 
						"Congratulations! You've made "+player.getVarInt(STREAK_COUNT_VAR)+" wins streak on BG!");
			}
			checkForReward(player);
		}
		catch(Exception e) {
			log.error("Error:", e);
		}
	}
	
	public static void onLose(Integer playerId) {
		try {
			Player player = World.getInstance().findPlayer(playerId);
			if(player != null && player.getVarInt(STREAK_COUNT_VAR) > 0) {
				player.setVar(STREAK_COUNT_VAR, 0, true);
				player.setVar(STREAK_TIME_VAR, System.currentTimeMillis(), true);
				PacketSendUtility.sendMessage(player, "Серия побед на бг обнулена");
			}
			else {
				MySQLDataBaseLoader.get(PlayerVarsDAO.class).set(playerId, STREAK_COUNT_VAR, 0);
				MySQLDataBaseLoader.get(PlayerVarsDAO.class).set(playerId, STREAK_TIME_VAR, System.currentTimeMillis());
			}
		}
		catch(Exception e) {
			log.error("Error:", e);
		}
	}
	
	private static void checkForReward(Player player) {
		int streakCount = player.getVarInt(STREAK_COUNT_VAR);
		switch(streakCount) {
			case 3:
				ItemService.addItem(player, 166030005, 1);
				log.info(player.getName()+" made "+streakCount+" bg win streaks");
				break;
			case 6:
				ItemService.addItem(player, 166030005, 2);
				log.info(player.getName()+" made "+streakCount+" bg win streaks");
				break;
			case 10:
				ItemService.addItem(player, 166030005, 3);
				player.setVar(STREAK_COUNT_VAR, 0, true);
				log.info(player.getName()+" made "+streakCount+" bg win streaks");
				break;
		}
	}
	
	private static void increaseStreak(Player player) {
		int oldValue = player.getVarInt(STREAK_COUNT_VAR);
		int newValue = oldValue + 1;
		player.setVar(STREAK_COUNT_VAR, newValue, true);
		player.setVar(STREAK_TIME_VAR, System.currentTimeMillis(), true);
	}
	
	private static boolean isSeriaExpired(Player player) {
		long prevStreak = player.getVarLong(STREAK_TIME_VAR);
		if(prevStreak == 0)
			return false;
		return prevStreak + STREAK_EXPIRE_TIME < System.currentTimeMillis();
	}
	
	private static void sendGreenMessage(Player player, String msgRu, String msgEn) {
		msgRu = ColoredMessagesService.getColoredText(msgRu, 0, 0.8f, 0);
		msgEn = ColoredMessagesService.getColoredText(msgEn, 0, 0.8f, 0);
		TranslationService.getInstance().sendMessage(player, msgRu, msgEn);
	}
	
}
