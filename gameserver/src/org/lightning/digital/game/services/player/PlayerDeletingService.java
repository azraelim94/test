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
package org.lightning.digital.game.services.player;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.Map;
import java.util.TimeZone;

import org.lightning.digital.game.GameServer;
import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.GSConfig;
import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.PlayerDeletingDAO;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.model.account.PlayerAccountData;
import org.lightning.digital.game.model.account.PlayerDeleting;
import org.lightning.digital.game.services.player.tasks.PlayerTasksService;
import org.lightning.digital.game.services.player.tasks.TaskType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PlayerDeletingService {

	private static final Logger log = LoggerFactory.getLogger(PlayerDeletingService.class);
	private static final PlayerDeletingService instance = new PlayerDeletingService();
	private Map<Integer, PlayerDeleting> deletingPlayers;
	
	
	public PlayerDeletingService() {
		if (!PlayerConfig.DELETING_PLAYRS_ENABLE) {
			return;
		}
		
		log.info("[PlayerDeletingService]: load service.");
		this.deletingPlayers = MySQLDataBaseLoader.get(PlayerDeletingDAO.class).loadRequests();
		for (PlayerDeleting pd : deletingPlayers.values()) {
			if (System.currentTimeMillis() > pd.getEndTime().getTime()) {
				delete(pd.getPlayerId());
				log.info("[PlayerDeletingService]: Delete player: " + pd.getPlayerId() +".");
			}
		}
	}
	
	public void deletePlayer(int playerId) {
		if (!PlayerConfig.DELETING_PLAYRS_ENABLE) {
			return;
		}
		
		if (this.deletingPlayers.containsKey(playerId)) {
			return;
		}
		Timestamp start = new Timestamp(System.currentTimeMillis());
		Timestamp end = new Timestamp((LocalDateTime.now().atZone(TimeZone.getTimeZone(GSConfig.TIME_ZONE_ID).toZoneId()).toEpochSecond() * 1000) + 
				(CustomConfig.CHARACTER_DELETION_TIME_MINUTES * 60 * 1000));
		PlayerDeleting pd = new PlayerDeleting(playerId, 0, start, end);
		this.deletingPlayers.put(playerId, pd);
		MySQLDataBaseLoader.get(PlayerDeletingDAO.class).createRequest(pd);
		PlayerTasksService.getInstance().createTask(playerId, TaskType.DELETE, CustomConfig.CHARACTER_DELETION_TIME_MINUTES * 60);
	}
	
	public boolean cancelDeletePlayer(int playerId) {
		if (!PlayerConfig.DELETING_PLAYRS_ENABLE) {
			return false;
		}
		
		if (!deletingPlayers.containsKey(playerId)) {
			return true;
		}

		PlayerDeleting pd = deletingPlayers.get(playerId);
		if (getDeleteTime(playerId) > System.currentTimeMillis()) {
			this.deletingPlayers.remove(playerId);
			MySQLDataBaseLoader.get(PlayerDeletingDAO.class).deleteRequest(pd);
			return true;
		}
		return false;
	}
	
	public long getDeleteTime(int playerId) {
		if (this.deletingPlayers.containsKey(playerId))
			return deletingPlayers.get(playerId).getEndTime().getTime();
		else
			return 0;
	}
	
	public int getDeleteTimeIsSeconds(int playerId) {
		if (this.deletingPlayers.containsKey(playerId)) {
			Timestamp endTime = deletingPlayers.get(playerId).getEndTime();
			return (int) (endTime.getTime() / 1000);
		}
		else {
			return 0;
		}
	}
	
	public void delete(int playerId) {
		if (!PlayerConfig.DELETING_PLAYRS_ENABLE) {
			return;
		}
		
		MySQLDataBaseLoader.get(InventoryDAO.class).deletePlayerItems(playerId);
		MySQLDataBaseLoader.get(PlayerDAO.class).deletePlayer(playerId);
		MySQLDataBaseLoader.get(PlayerDeletingDAO.class).updateRequest(playerId);
	}
	
	public void removeDeletedPlayers(Account account) {
		if (!PlayerConfig.DELETING_PLAYRS_ENABLE) {
			return;
		}
		
		Iterator<PlayerAccountData> it = account.iterator();
		while (it.hasNext()) {
			PlayerAccountData pad = it.next();
			Race race = pad.getPlayerCommonData().getRace();
			long deletionTime = PlayerDeletingService.getInstance().getDeleteTime(pad.getPlayerCommonData().getPlayerObjId());
			if (deletionTime != 0 && deletionTime <= System.currentTimeMillis()) {
				it.remove();
				account.decrementCountOf(race);
				
				delete(pad.getPlayerCommonData().getPlayerObjId());
				if (GSConfig.ENABLE_RATIO_LIMITATION && pad.getPlayerCommonData().getLevel() >= GSConfig.RATIO_MIN_REQUIRED_LEVEL) {
					if (account.getNumberOf(race) == 0) {
						GameServer.updateRatio(pad.getPlayerCommonData().getRace(), -1);
					}
				}
			}
		}
		if (account.isEmpty()) {
			MySQLDataBaseLoader.get(InventoryDAO.class).deleteAccountWH(account.getId());
			account.getAccountWarehouse().clear();
		}
	}
	
	public void onLogOut(Account account) {
//		Iterator<PlayerAccountData> it = account.iterator();
//		while (it.hasNext()) {
//			PlayerAccountData pad = it.next();
//			if (MySQLDataBaseLoader.get(PlayerDeletingDAO.class).isDelete(pad.getPlayerCommonData().getPlayerObjId())) {
//				account.deletePlayerInList(pad.getPlayerCommonData().getPlayerObjId());
//			}
//		}
	}
	
	public static PlayerDeletingService getInstance() {
		return instance;
	}	
}
