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

import org.lightning.digital.game.model.stats.calc.Stat2;
import org.lightning.digital.game.model.stats.container.StatEnum;

/**
 * @author kecimis
 */
public class StatAbsFunction extends StatFunction {

	private boolean debuff = false;
	
	public StatAbsFunction() {
	}

	public StatAbsFunction(StatEnum name, int value, boolean debuff) {
		super(name, value, false);
		this.debuff = debuff;
	}

	@Override
	public void apply(Stat2 stat) {
		if (!isBonus()) {
			stat.setBase(getValue());
			stat.setBonus(0);
			stat.setBaseRate(1f);
		}
		//what to do with bonus?
	}

	@Override
	public final int getPriority() {
		if (debuff)
			return isBonus() ? 110 : 90;
		
		return isBonus() ? 100 : 80;
	}

	@Override
	public String toString() {
		return "StatAbsFunction [" + super.toString() + "]";
	}

}
