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
package org.lightning.digital.game.services.serialkillers;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.StatOwner;
import org.lightning.digital.game.model.stats.calc.functions.IStatFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatAddFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatRateFunction;
import org.lightning.digital.game.model.templates.serial_killer.RankPenaltyAttr;
import org.lightning.digital.game.model.templates.serial_killer.RankRestriction;
import org.lightning.digital.game.skillengine.change.Func;

/**
 *
 * @author Dtem
 */
public class SerialKillerDebuff implements StatOwner {

	private List<IStatFunction> functions = new ArrayList<IStatFunction>();
	private RankRestriction rankRestriction;
	
	public void applyEffect(Player player, String type, Race race, int rank) {
		if (rank == 0)
			return;
		
		rankRestriction = DataManager.SERIAL_KILLER_DATA.getRankRestriction(type, race, rank);
		
		if (rankRestriction == null)
			return;
		
		if (hasDebuff()) {
			endEffect(player);
		}

		for (RankPenaltyAttr rankPenaltyAttr : rankRestriction.getPenaltyAttr()) {
			if (rankPenaltyAttr.getFunc().equals(Func.PERCENT))
				functions.add(new StatRateFunction(rankPenaltyAttr.getStat(), rankPenaltyAttr.getValue(), true));
			else
				functions.add(new StatAddFunction(rankPenaltyAttr.getStat(), rankPenaltyAttr.getValue(), true));
		}
		player.getGameStats().addEffect(this, functions);
	}
				
	
	public boolean hasDebuff() {
		return !functions.isEmpty();
	}
	
	public void endEffect(Player player) {
		functions.clear();
		player.getGameStats().endEffect(this);
	}

}