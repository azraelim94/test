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
package org.lightning.digital.game.model.stats.calc.functions;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.Stat2;
import org.lightning.digital.game.model.stats.container.StatEnum;

/**
 * @author ATracer
 */
public class StatRateFunction extends StatFunction {

	public StatRateFunction() {
	}

	public StatRateFunction(StatEnum name, int value, boolean bonus) {
		super(name, value, bonus);
	}
	
	@Override
	public void apply(Stat2 stat) {
		int baseValue = stat.getBase();
		if (isBonus()) {
			if (stat.getOwner() instanceof Player) {
				Player player = (Player) stat.getOwner();
				if (player != null) {
					switch(stat.getStat()) {
						case PHYSICAL_ATTACK:
							baseValue /= player.getGameStats().getPower().getCurrent() * 0.01f;
							break;
					}
				}
			}
			stat.addToBonus((int) (baseValue * getValue() / 100f));
		}
		else {
			stat.setBase((int) (baseValue * stat.calculatePercent(getValue())));
		}
	}

	@Override
	public final int getPriority() {
		return isBonus() ? 50 : 20;
	}
	
	@Override
	public String toString() {
		return "StatRateFunction [" + super.toString() + "]";
	}

}
