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
package org.lightning.digital.game.services.abyss;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.configs.main.RankingConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.AbyssRankDAO;
import org.lightning.digital.game.database.dao.ServerVariablesDAO;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.AGPoint;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.AbyssRank;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;
import org.lightning.digital.game.world.World;

import com.aionemu.commons.services.CronService;

/**
 * @author WeRn
 */
public class AbyssRankUpdateService {

	private static List<Map.Entry<Integer, AGPoint>> playerAGPEntries;
	private static Map<Integer, AGPoint> playerAGpMaps = new HashMap<>();
	
	private AbyssRankUpdateService() {
		LoggerManager.info("[AbyssRankUpdateService]: Load service.", LoggerType.CONSOLE);
		scheduleUpdate();
	}

	public static AbyssRankUpdateService getInstance() {
		return SingletonHolder.instance;
	}

	public synchronized void scheduleUpdate() {
		ThreadPoolManager.getInstance().schedule(() -> {
			LoggerManager.info("AbyssRankUpdateService: ranks update scheduled.", LoggerType.CONSOLE);
			ServerVariablesDAO dao = MySQLDataBaseLoader.get(ServerVariablesDAO.class);
			int nextTime = dao.load("abyssRankUpdate");
			if (nextTime < System.currentTimeMillis() / 1000L)
				performUpdate();
			
			CronService.getInstance().schedule(() -> {
				performUpdate();
			}, RankingConfig.TOP_RANKING_UPDATE_RULE, true);
		}, 1000);
		
	}

	public void performUpdate() {
		long startTime = System.currentTimeMillis();
		updateLimitedRanks();
		AbyssRankingCache.getInstance().reloadRankings();
		Long.valueOf((System.currentTimeMillis() - startTime) / 1000L);
	}

	private class PlayerGpComparator<K, V extends Comparable<V>> implements Comparator<Map.Entry<K, AGPoint>> {

		public int compare(Map.Entry<K, AGPoint> o1, Map.Entry<K, AGPoint> o2) {
			return -((AGPoint) o1.getValue()).getGP().compareTo(((AGPoint) o2.getValue()).getGP());
		}
	}

	private void updateLimitedRanks() {
		MySQLDataBaseLoader.get(AbyssRankDAO.class).loadPlayersGp(Race.ASMODIANS, AbyssRankEnum.STAR1_OFFICER.getRequiredGP(), RankingConfig.TOP_RANKING_MAX_OFFLINE_DAYS, playerAGpMaps);
		MySQLDataBaseLoader.get(AbyssRankDAO.class).loadPlayersAp(Race.ASMODIANS, AbyssRankEnum.GRADE8_SOLDIER.getRequiredAP(), RankingConfig.TOP_RANKING_MAX_OFFLINE_DAYS, playerAGpMaps);
		updateAllRanksForRace();
		
		MySQLDataBaseLoader.get(AbyssRankDAO.class).loadPlayersGp(Race.ELYOS, AbyssRankEnum.STAR1_OFFICER.getRequiredGP(), RankingConfig.TOP_RANKING_MAX_OFFLINE_DAYS, playerAGpMaps);
		MySQLDataBaseLoader.get(AbyssRankDAO.class).loadPlayersAp(Race.ELYOS, AbyssRankEnum.GRADE8_SOLDIER.getRequiredAP(), RankingConfig.TOP_RANKING_MAX_OFFLINE_DAYS, playerAGpMaps);
		updateAllRanksForRace();
	}

	private void updateAllRanksForRace() {
		playerAGPEntries = new ArrayList<Map.Entry<Integer, AGPoint>>(playerAGpMaps.entrySet());
		Collections.sort(playerAGPEntries, new PlayerGpComparator<Integer, Integer>());
		selectRank(AbyssRankEnum.SUPREME_COMMANDER);
		selectRank(AbyssRankEnum.COMMANDER);
		selectRank(AbyssRankEnum.GREAT_GENERAL);
		selectRank(AbyssRankEnum.GENERAL);
		selectRank(AbyssRankEnum.STAR5_OFFICER);
		selectRank(AbyssRankEnum.STAR4_OFFICER);
		selectRank(AbyssRankEnum.STAR3_OFFICER);
		selectRank(AbyssRankEnum.STAR2_OFFICER);
		selectRank(AbyssRankEnum.STAR1_OFFICER);
		updateToNoQuotaRank();
		playerAGPEntries.clear();
		playerAGpMaps.clear();
	}

	private void selectRank(AbyssRankEnum rank) {
		int quota = rank.getId() < 18 ? rank.getQuota() - AbyssRankEnum.getRankById(rank.getId() + 1).getQuota() : rank.getQuota();
		for (int i = 0; i < quota; i++) {
			if (playerAGPEntries.isEmpty())
				return;

			Map.Entry<Integer, AGPoint> playerAGp = playerAGPEntries.get(0);
			if (playerAGp == null)
				return;

			int playerId = playerAGp.getKey();
			int agp = playerAGp.getValue().getGP();
			if (agp < rank.getRequiredGP())
				return;

			playerAGPEntries.remove(0);
			updateRankTo(rank, playerId);
		}
	}

	private void updateToNoQuotaRank() {
		for (Map.Entry<Integer, AGPoint> playerAGPEntry : playerAGPEntries) {
			AGPoint point = playerAGPEntry.getValue();
			updateRankTo(AbyssRankEnum.getRankForAGp(point.getAP(), point.getGP()), playerAGPEntry.getKey());
		}
	}

	private void updateRankTo(AbyssRankEnum newRank, int playerId) {
		Player onlinePlayer = World.getInstance().findPlayer(playerId);
		if (onlinePlayer != null) {
			AbyssRank abyssRank = onlinePlayer.getAbyssRank();
			AbyssRankEnum currentRank = abyssRank.getRank();
			if (currentRank != newRank) {
				abyssRank.setRank(newRank);
				AbyssPointsService.getInstance().checkRankChanged(onlinePlayer, currentRank, newRank);
			}
		}
		MySQLDataBaseLoader.get(AbyssRankDAO.class).updateAbyssRank(playerId, newRank);
	}

//	private void updateDailyGpLoss() {
//		MySQLDataBaseLoader.get(AbyssRankDAO.class).dailyUpdateGp(AbyssRankEnum.STAR1_OFFICER);
//		MySQLDataBaseLoader.get(AbyssRankDAO.class).dailyUpdateGp(AbyssRankEnum.STAR2_OFFICER);
//		MySQLDataBaseLoader.get(AbyssRankDAO.class).dailyUpdateGp(AbyssRankEnum.STAR3_OFFICER);
//		MySQLDataBaseLoader.get(AbyssRankDAO.class).dailyUpdateGp(AbyssRankEnum.STAR4_OFFICER);
//		MySQLDataBaseLoader.get(AbyssRankDAO.class).dailyUpdateGp(AbyssRankEnum.STAR5_OFFICER);
//		MySQLDataBaseLoader.get(AbyssRankDAO.class).dailyUpdateGp(AbyssRankEnum.GENERAL);
//		MySQLDataBaseLoader.get(AbyssRankDAO.class).dailyUpdateGp(AbyssRankEnum.GREAT_GENERAL);
//		MySQLDataBaseLoader.get(AbyssRankDAO.class).dailyUpdateGp(AbyssRankEnum.COMMANDER);
//		MySQLDataBaseLoader.get(AbyssRankDAO.class).dailyUpdateGp(AbyssRankEnum.SUPREME_COMMANDER);
//		for (Player p : World.getInstance().getAllPlayers()) {
//			if (p.getAbyssRank().getRank().getId() >= AbyssRankEnum.STAR1_OFFICER.getId()) {
//				GloryPointsServiceOld.addGp(p, -p.getAbyssRank().getRank().getGpLossPerDay());
//			}
//		}
//	}

	private static class SingletonHolder {

		protected static final AbyssRankUpdateService instance = new AbyssRankUpdateService();
	}

}
