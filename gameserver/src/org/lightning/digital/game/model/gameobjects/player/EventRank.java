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
package org.lightning.digital.game.model.gameobjects.player;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.model.gameobjects.PersistentState;


/**
 * @author ViAl
 *
 */
public class EventRank {
	
	private Map<Integer, Rank> ranks;
	
	public EventRank() {
		this.ranks = new HashMap<Integer, Rank>();
	}
	
	public void setRank(int eventId, int wins, int loss) {
		if(this.ranks.containsKey(eventId)) {
			Rank rank = this.ranks.get(eventId);
			rank.setWins(wins);
			rank.setLoss(loss);
			rank.setPersistentState(PersistentState.UPDATE_REQUIRED);
		}
		else {
			Rank rank = new Rank(eventId, wins, loss);
			rank.setPersistentState(PersistentState.NEW);
			this.ranks.put(eventId, rank);
		}
	}
	
	public Rank getRank(int eventId) {
		if(this.ranks.containsKey(eventId)) {
			return this.ranks.get(eventId);
		}
		else {
			Rank rank = new Rank(eventId, 0, 0);
			rank.setPersistentState(PersistentState.NEW);
			this.ranks.put(eventId, rank);
			return rank;
		}
	}
	
	public Map<Integer, Rank> getAllRanks() {
		return this.ranks;
	}
	
	/**
	 * Use only from DAO
	 * @param eventId
	 * @param wins
	 * @param loss
	 * @return
	 */
	public void loadRank(int eventId, int wins, int loss) {
		Rank rank = new Rank(eventId, wins, loss);
		rank.setPersistentState(PersistentState.UPDATED);
		this.ranks.put(eventId, rank);
	}
	
	public class Rank {

		private final int eventId;
		private int wins;
		private int loss;
		private PersistentState persistentState;
		
		public Rank(int eventId, int wins, int loss) {
			this.eventId = eventId;
			this.wins = wins;
			this.loss = loss;
		}

		public int getEventId() {
			return eventId;
		}

		public int getWins() {
			return wins;
		}

		public void setWins(int wins) {
			this.wins = wins;
			setPersistentState(PersistentState.UPDATE_REQUIRED);
		}

		public int getLoss() {
			return loss;
		}

		public void setLoss(int loss) {
			this.loss = loss;
			setPersistentState(PersistentState.UPDATE_REQUIRED);
		}

		public PersistentState getPersistentState() {
			return persistentState;
		}

		public void setPersistentState(PersistentState persistentState) {
			switch (persistentState) {
				case DELETED:
					if (this.persistentState == PersistentState.NEW)
						this.persistentState = PersistentState.NOACTION;
					else
						this.persistentState = PersistentState.DELETED;
					break;
				case UPDATE_REQUIRED:
					if (this.persistentState == PersistentState.NEW)
						break;
				default:
					this.persistentState = persistentState;
			}
		}
	}
}
