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
package org.lightning.digital.game.model;

/**
 * @author zdead
 */
public class AbyssRankingResult {

	private String playerName;
	private int playerAbyssRank;
	private int oldRankPos;
	private int rankPos;
	private int ap;
	private int gp;
	private int title;
	private PlayerClass playerClass;
	private int playerLevel;
	private int playerId;
	private String legionName;
	private long cp;
	private int legionId;
	private int legionLevel;
	private int legionMembers;

	public AbyssRankingResult(String playerName, int playerAbyssRank, int playerId, int ap, int gp, int title, PlayerClass playerClass,
		int playerLevel, String legionName, int oldRankPos, int rankPos) {
		this.playerName = playerName;
		this.playerAbyssRank = playerAbyssRank;
		this.playerId = playerId;
		this.ap = ap;
		this.gp = gp;
		this.title = title;
		this.playerClass = playerClass;
		this.playerLevel = playerLevel;
		this.legionName = legionName;
		this.oldRankPos = oldRankPos;
		this.rankPos = rankPos;
	}

	public AbyssRankingResult(long cp, String legionName, int legionId, int legionLevel, int legionMembers, int oldRankPos, int rankPos) {
		this.oldRankPos = oldRankPos;
		this.rankPos = rankPos;
		this.cp = cp;
		this.legionName = legionName;
		this.legionId = legionId;
		this.legionLevel = legionLevel;
		this.legionMembers = legionMembers;
	}

	public String getPlayerName() {
		return this.playerName;
	}

	public int getPlayerId() {
		return this.playerId;
	}

	public int getPlayerAbyssRank() {
		return this.playerAbyssRank;
	}

	public int getOldRankPos() {
		return this.oldRankPos;
	}

	public int getRankPos() {
		return this.rankPos;
	}

	public int getPlayerAP() {
		return this.ap;
	}

	public int getPlayerGP() {
		return this.gp;
	}

	public int getPlayerTitle() {
		return this.title;
	}

	public int getPlayerLevel() {
		return this.playerLevel;
	}

	public PlayerClass getPlayerClass() {
		return this.playerClass;
	}

	public String getLegionName() {
		return this.legionName;
	}

	public long getLegionCP() {
		return this.cp;
	}

	public int getLegionId() {
		return this.legionId;
	}

	public int getLegionLevel() {
		return this.legionLevel;
	}

	public int getLegionMembers() {
		return this.legionMembers;
	}
}
