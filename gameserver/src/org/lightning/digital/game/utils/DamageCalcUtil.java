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
package org.lightning.digital.game.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.lightning.digital.game.controllers.attack.AggroInfo;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.group.PlayerGroup;

/**
 * @author ViAl
 *
 */
public class DamageCalcUtil {

	public static List<Player> getTopDamagePlayers(Npc npc) {
		List<Player> resultList = new ArrayList<Player>();
		Collection<AggroInfo> aggro = npc.getAggroList().getFinalDamageList(true);
		List<AggroInfoComparable> comp = new ArrayList<AggroInfoComparable>();
		for (AggroInfo ai : aggro) {
			if (ai.getAttacker() instanceof Player)
				comp.add(new AggroInfoComparable(ai));
		}
		Collections.sort(comp);
		for (AggroInfoComparable aic : comp)
			resultList.add((Player) aic.getInfo().getAttacker());

		return resultList;
	}
	
	public static List<PlayerGroup> getTopDamageGroups(Npc npc) {
		List<PlayerGroup> resultList = new ArrayList<PlayerGroup>();
		Collection<AggroInfo> aggro = npc.getAggroList().getFinalDamageList(true);
		List<AggroInfoComparable> comp = new ArrayList<AggroInfoComparable>();
		for (AggroInfo ai : aggro) {
			if (ai.getAttacker() instanceof PlayerGroup)
				comp.add(new AggroInfoComparable(ai));
		}
		Collections.sort(comp);
		for (AggroInfoComparable aic : comp)
			resultList.add((PlayerGroup) aic.getInfo().getAttacker());

		return resultList;
	}
	
	public static List<PlayerAlliance> getTopDamageAlliances(Npc npc) {
		List<PlayerAlliance> resultList = new ArrayList<PlayerAlliance>();
		Collection<AggroInfo> aggro = npc.getAggroList().getFinalDamageList(true);
		List<AggroInfoComparable> comp = new ArrayList<AggroInfoComparable>();
		for (AggroInfo ai : aggro) {
			if (ai.getAttacker() instanceof PlayerAlliance)
				comp.add(new AggroInfoComparable(ai));
		}
		Collections.sort(comp);
		for (AggroInfoComparable aic : comp)
			resultList.add((PlayerAlliance) aic.getInfo().getAttacker());

		return resultList;
	}

	private static class AggroInfoComparable implements Comparable<Object> {

		private AggroInfo info;

		public AggroInfoComparable(AggroInfo info) {
			this.info = info;
		}

		public AggroInfo getInfo() {
			return this.info;
		}

		@Override
		public int compareTo(Object o) {
			AggroInfoComparable obj = (AggroInfoComparable) o;
			if (obj.getInfo().getDamage() > this.info.getDamage())
				return 1;
			else if (obj.getInfo().getDamage() < this.info.getDamage())
				return -1;
			else
				return 0;
		}
	}
}
