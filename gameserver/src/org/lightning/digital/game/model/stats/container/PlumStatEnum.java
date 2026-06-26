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
package org.lightning.digital.game.model.stats.container;


/**
 * @author Cheatkiller
 *
 */
public enum PlumStatEnum {
	
	PLUM_HP(42, 150),
	PLUM_BOOST_MAGICAL_SKILL(35, 20),
	PLUM_PHISICAL_ATTACK(30, 4),
	PLUM_SPEED(40, 0);
	
	
	private int id;
	private int boostValue;
	
	private PlumStatEnum(int id, int boostValue) {
		this.id = id;
		this.boostValue = boostValue;
	}

	public int getId() {
		return id;
	}

	public int getBoostValue() {
		return boostValue;
	}
}
