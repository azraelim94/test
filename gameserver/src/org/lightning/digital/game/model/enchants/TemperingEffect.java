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
package org.lightning.digital.game.model.enchants;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.StatOwner;
import org.lightning.digital.game.model.stats.calc.functions.IStatFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatAddFunction;
import org.lightning.digital.game.model.stats.container.PlumStatEnum;
import org.lightning.digital.game.model.stats.container.StatEnum;

/**
 *
 * @author xTz
 */
public class TemperingEffect implements StatOwner {

	private List<IStatFunction> functions = new ArrayList<>();
	
	/**
	 * @TODO Rework Bad code. For plums
	 * @param player
	 * @param item
	 */
	public TemperingEffect(Player player, Item item) {
		StatEnum st;
		int value;
		// TODO: should be hardcoded in the parser
		if (item.getItemTemplate().getTemperingName().equals("TSHIRT_PHYSICAL")) {
			st = StatEnum.PHYSICAL_ATTACK;
			value =  PlumStatEnum.PLUM_PHISICAL_ATTACK.getBoostValue() * item.getTempering();
		}
		else {
			st = StatEnum.BOOST_MAGICAL_SKILL;
			value = PlumStatEnum.PLUM_BOOST_MAGICAL_SKILL.getBoostValue() * item.getTempering();
		}
		functions.add(new StatAddFunction(st, value, true));
		functions.add(new StatAddFunction(StatEnum.MAXHP, PlumStatEnum.PLUM_HP.getBoostValue() * item.getTempering(), true));
		player.getGameStats().addEffect(TemperingEffect.this, functions);
	}

	public TemperingEffect(Player player, List<TemperingStat> temperingStats) {
		for (TemperingStat temperingStat : temperingStats) {
			functions.add(new StatAddFunction(temperingStat.getStat(), temperingStat.getValue(), false));
		}
		player.getGameStats().addEffect(TemperingEffect.this, functions);
	}

	public void endEffect(Player player) {
		functions.clear();
		player.getGameStats().endEffect(this);
	}

}
