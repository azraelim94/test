/*
 * This file is part of aion-lightning <aion-lightning.org>.
 * 
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.instance.playerreward;

import java.util.List;

import org.lightning.digital.game.model.autogroup.AGPlayer;
import org.lightning.digital.game.model.autogroup.AutoGroupType;
import org.lightning.digital.game.utils.idfactory.IDFactory;

/**
 *
 * @author xTz
 */
public class HarmonyGroupReward extends PvPArenaPlayerReward {

	private List<AGPlayer> players;
	private int id;
        private AutoGroupType agt;
	public HarmonyGroupReward(Integer object, int timeBonus, byte buffId, List<AGPlayer> players,AutoGroupType agt) {
		super(object, timeBonus, buffId);
		this.players = players;
		id = IDFactory.getInstance().nextId();
                this.agt = agt;
	}

    public AutoGroupType getAgt() {
        return agt;
    }
        
	public List<AGPlayer> getAGPlayers() {
		return players;
	}

	public boolean containPlayer(Integer object) {
		for (AGPlayer agp : players) {
			if (agp.getObjectId().equals(object)) {
				return true;
			}
		}
		return false;
	}

	public AGPlayer getAGPlayer(Integer object) {
		for (AGPlayer agp : players) {
			if (agp.getObjectId().equals(object)) {
				return agp;
			}
		}
		return null;
	}

	public int getId() {
		return id;
	}

}
