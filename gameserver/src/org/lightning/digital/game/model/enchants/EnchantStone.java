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
package org.lightning.digital.game.model.enchants;

import com.aionemu.commons.utils.Rnd;


/**
 * @author Whoop
 *
 */
public enum EnchantStone {
	
	ALPHA(1, 29),
	BETA(30, 59),
	GAMMA(60, 84),
	DELTA(85, 104),
	EPSILON(105, 120),
	OMEGA(121, 150);
	
	private int minLevel;
	private int maxLevel;
	
	private EnchantStone(int minLevel, int maxLevel) {
		this.minLevel = minLevel;
		this.maxLevel = maxLevel;
	}
	
	public int getMinLevel() {
		return this.minLevel;
	}
	
	public int getMaxLevel() {
		return this.maxLevel;
	}
	
	public int getRndLevel() {
		return Rnd.get(this.minLevel, this.maxLevel);
	}
}
