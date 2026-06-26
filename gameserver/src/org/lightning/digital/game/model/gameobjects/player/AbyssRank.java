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
package org.lightning.digital.game.model.gameobjects.player;

import java.util.Calendar;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;

/**
 * @author ATracer, Divinity
 */
public class AbyssRank {

	private int dailyAP;
	private int dailyGP;
	private int weeklyAP;
	private int weeklyGP;
	private int currentAp;
	private int currentGP;
	private AbyssRankEnum rank;
	private int topRanking;
	private PersistentState persistentState;
	private int dailyKill;
	private int weeklyKill;
	private int allKill;
	private int maxRank;
	private int lastKill;
	private int lastAP;
	private int lastGP;
	private long lastUpdate;

	public AbyssRank(int dailyAP, int dailyGP, int weeklyAP, int weeklyGP, int ap, int gp, int rank, int topRanking, int dailyKill,
		int weeklyKill, int allKill, int maxRank, int lastKill, int lastAP, int lastGP, long lastUpdate) {
		this.dailyAP = dailyAP;
		this.dailyGP = dailyGP;
		this.weeklyAP = weeklyAP;
		this.weeklyGP = weeklyGP;
		this.currentAp = ap;
		this.currentGP = gp;
		this.rank = AbyssRankEnum.getRankById(rank);
		this.topRanking = topRanking;
		this.dailyKill = dailyKill;
		this.weeklyKill = weeklyKill;
		this.allKill = allKill;
		this.maxRank = maxRank;
		this.lastKill = lastKill;
		this.lastAP = lastAP;
		this.lastGP = lastGP;
		this.lastUpdate = lastUpdate;
		doUpdate();
	}

	public static enum AbyssRankUpdateType {
		PLAYER_ELYOS(1),
		PLAYER_ASMODIANS(2),
		LEGION_ELYOS(4),
		LEGION_ASMODIANS(8);

		private int id;

		private AbyssRankUpdateType(int id) {
			this.id = id;
		}

		public int value() {
			return this.id;
		}
	}

	public void addAGp(int additionalAp, int additionalGp) {
		this.dailyAP += additionalAp;
		this.dailyGP += additionalGp;
		
		if (this.dailyAP < 0)
			this.dailyAP = 0;
		
		if (this.dailyGP < 0)
			this.dailyGP = 0;
		
		this.weeklyAP += additionalAp;
		this.weeklyGP += additionalGp;
		
		if (this.weeklyAP < 0)
			this.weeklyAP = 0;
		
		if (this.weeklyGP < 0)
			this.weeklyGP = 0;
		
		int cappedApCount = 0;
		if (CustomConfig.ENABLE_AP_CAP)
			cappedApCount = this.currentAp + additionalAp > CustomConfig.AP_CAP_VALUE ? (int) (CustomConfig.AP_CAP_VALUE - this.currentAp) : additionalAp;
		else 
			cappedApCount = additionalAp;
		
		int cappedGpCount = 0;
		if (CustomConfig.ENABLE_GP_CAP)
			cappedGpCount = this.currentAp + additionalGp > CustomConfig.GP_CAP_VALUE ? (int) (CustomConfig.GP_CAP_VALUE - this.currentGP) : additionalGp;
		else 
			cappedGpCount = additionalGp;
		
		this.currentAp += cappedApCount;
		this.currentGP += cappedGpCount;
		
		if (this.currentAp < 0)
			this.currentAp = 0;
		if (this.currentGP < 0)
			this.currentGP = 0;
		
		AbyssRankEnum newRank = AbyssRankEnum.getRankForAGp(this.currentAp, this.currentGP);
		if ((getRank().getId() < 9) && (newRank.getId() >= 9))
			setRank(AbyssRankEnum.GRADE1_SOLDIER);
		else if ((newRank.getId() <= getRank().getId()) || (newRank.getId() <= 9))
			setRank(newRank);
		
		setPersistentState(PersistentState.UPDATE_REQUIRED);
	}

	public int getDailyAP() {
		return this.dailyAP;
	}

	public int getDailyGP() {
		return this.dailyGP;
	}

	public int getWeeklyAP() {
		return this.weeklyAP;
	}

	public int getWeeklyGP() {
		return this.weeklyGP;
	}

	public int getAp() {
		return this.currentAp;
	}
	
	public int getGp() {
		return this.currentGP;
	}
	
	public void setGP(int currentGP) {
		this.currentGP = currentGP;
	}

	public AbyssRankEnum getRank() {
		return this.rank;
	}

	public int getTopRanking() {
		return this.topRanking;
	}

	public void setTopRanking(int topRanking) {
		this.topRanking = topRanking;
	}

	public int getDailyKill() {
		return this.dailyKill;
	}

	public int getWeeklyKill() {
		return this.weeklyKill;
	}

	public int getAllKill() {
		return this.allKill;
	}

	public void setAllKill() {
		this.dailyKill += 1;
		this.weeklyKill += 1;
		this.allKill += 1;
	}

	public int getMaxRank() {
		return this.maxRank;
	}

	public int getLastKill() {
		return this.lastKill;
	}

	public int getLastAP() {
		return this.lastAP;
	}

	public int getLastGP() {
		return this.lastGP;
	}

	public void setRank(AbyssRankEnum rank) {
		if (rank.getId() > this.maxRank) {
			this.maxRank = rank.getId();
		}
		this.rank = rank;

		this.topRanking = rank.getQuota();
		setPersistentState(PersistentState.UPDATE_REQUIRED);
	}

	public PersistentState getPersistentState() {
		return this.persistentState;
	}

	public void setPersistentState(PersistentState persistentState) {
		if ((persistentState != PersistentState.UPDATE_REQUIRED) || (this.persistentState != PersistentState.NEW)) {
			this.persistentState = persistentState;
		}
	}

	public long getLastUpdate() {
		return this.lastUpdate;
	}

	public void doUpdate() {
		boolean needUpdate = false;
		Calendar lastCal = Calendar.getInstance();
		lastCal.setTimeInMillis(this.lastUpdate);

		Calendar curCal = Calendar.getInstance();
		curCal.setTimeInMillis(System.currentTimeMillis());
		if ((lastCal.get(5) != curCal.get(5)) || (lastCal.get(2) != curCal.get(2)) || (lastCal.get(1) != curCal.get(1))) {
			this.dailyAP = 0;
			this.dailyGP = 0;
			this.dailyKill = 0;
			needUpdate = true;
		}
		if ((lastCal.get(3) != curCal.get(3)) || (lastCal.get(1) != curCal.get(1))) {
			this.lastKill = this.weeklyKill;
			this.lastAP = this.weeklyAP;
			this.lastGP = this.weeklyGP;
			this.weeklyKill = 0;
			this.weeklyAP = 0;
			this.weeklyGP = 0;
			needUpdate = true;
		}
		if (this.rank.getId() > this.maxRank) {
			this.maxRank = this.rank.getId();
			needUpdate = true;
		}
		this.lastUpdate = System.currentTimeMillis();
		if (needUpdate)
			setPersistentState(PersistentState.UPDATE_REQUIRED);
	}
}
