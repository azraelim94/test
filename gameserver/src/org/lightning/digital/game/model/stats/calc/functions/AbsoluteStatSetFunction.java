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
 * @author ViAl
 */
public class AbsoluteStatSetFunction extends StatFunction {

	public AbsoluteStatSetFunction() {
	}

	public AbsoluteStatSetFunction(StatEnum name, int value) {
		super(name, value, false);
	}

	@Override
	public void apply(Stat2 stat) {
		stat.setBase(getValue());
		stat.setBonus(getValue());
	}

	@Override
	public final int getPriority() {
		return 100;
	}

	@Override
	public String toString() {
		return "AbsoluteStatSetFunction [" + super.toString() + "]";
	}

}
