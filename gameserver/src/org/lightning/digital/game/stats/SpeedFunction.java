/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.stats;

import org.lightning.digital.game.model.stats.calc.Stat2;
import org.lightning.digital.game.model.stats.calc.functions.StatFunction;
import org.lightning.digital.game.model.stats.container.StatEnum;

/**
 * @author WeRn
 *
 */
public class SpeedFunction extends StatFunction {

	private static final int speed = 6000;
	private static final int flyspeed = 9000;
	private int modifier = 1;

	public SpeedFunction(StatEnum stat, int modifier) {
		this.stat = stat;
		this.modifier = modifier;
	}

	@Override
	public void apply(Stat2 otherStat) {
		switch (this.stat) {
			case SPEED:
				otherStat.setBase(speed + (speed * modifier) / 100);
				break;
			case FLY_SPEED:
				otherStat.setBase(flyspeed + (flyspeed * modifier) / 100);
				break;
		}
	}

	@Override
	public int getPriority() {
		return 60;
	}
}
