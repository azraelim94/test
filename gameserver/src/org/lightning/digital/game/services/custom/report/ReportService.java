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
package org.lightning.digital.game.services.custom.report;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.ReportsDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.services.custom.ColoredMessagesService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author Alexey
 *
 */
public class ReportService {

	private static final Logger log = LoggerFactory.getLogger("REPORTS");
	private static final long REPORT_COOLDOWN = 5 * 60 * 1000;
	private static final int DESCRIPTION_MAX_LENGTH = 399;
	private static final Map<Integer, Long> cooldowns = new HashMap<Integer, Long>();
	
	public static void sendReport(Player player, String targetName, Integer reason, String description) {
		int targetId = 0;
		Player target = World.getInstance().findPlayer(targetName);
		if(target != null) {
			targetId = target.getObjectId();
		}
		if(targetId == 0) {
			PlayerCommonData pcd = MySQLDataBaseLoader.get(PlayerDAO.class).loadPlayerCommonDataByName(targetName);
			if(pcd == null) {
				TranslationService.getInstance().sendYellowMessage(player, "Игрок с именем "+targetName+" не существует", 
					"Player "+targetName+" not found");
				return;
			}
			targetId = pcd.getPlayerObjId();
		}
		
		if(description.length() >= DESCRIPTION_MAX_LENGTH)
			description = description.substring(0, 399);
		
		ReportReason reportReason = ReportReason.getById(reason);
		ReportAction reportAction = ReportAction.REPORT;
		Timestamp time = new Timestamp(System.currentTimeMillis());
		MySQLDataBaseLoader.get(ReportsDAO.class).store(player.getObjectId(), targetId, reportAction, reportReason, description, time);
	
		String msgRu = ColoredMessagesService.getColoredText("Репорт на игрока "+targetName+" успешно отправлен", 0, 1, 0);
		String msgEn = ColoredMessagesService.getColoredText(targetName+" reported successfull", 0, 1, 0);
		TranslationService.getInstance().sendMessage(player, msgRu, msgEn);
		if(target != null) {
			msgRu = ColoredMessagesService.getColoredText("Вы получили репорт от игрока "+player.getName()+", причина:"+reportReason.toString(), 1, 0, 0);
			msgEn = ColoredMessagesService.getColoredText("You've got a report from "+player.getName()+", reason:"+reportReason.toString(), 1, 0, 0);
			TranslationService.getInstance().sendMessage(target, msgRu, msgEn);
		}
		
		setCooldown(player);
		log.info(player.getName()+" reported "+targetName+" for "+reportReason.toString()+", description: "+description);
	}
	
	public static boolean hasCooldown(Player player) {
		int accountId = player.getPlayerAccount().getId();
		if(!cooldowns.containsKey(accountId))
			return false;
		Long reuseTime = cooldowns.get(accountId);
		if(System.currentTimeMillis() > reuseTime)
			return false;
		return true;
	}
	
	private static void setCooldown(Player player) {
		long reuseTime = System.currentTimeMillis() + REPORT_COOLDOWN;
		cooldowns.put(player.getPlayerAccount().getId(), reuseTime);
	}
}
