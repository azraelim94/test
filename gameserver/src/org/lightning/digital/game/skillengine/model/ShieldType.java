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
package org.lightning.digital.game.skillengine.model;


/**
 * @author kecimis
 *
 */
public enum ShieldType {
	/**
	 * shieldType
	 * 0: convertHeal
	 * 1: reflector
	 * 2: normal shield
	 * 8: protect
	 * 16: mp shield
	 */
	CONVERT(0),
	REFLECTOR(1 << 0),//1
	NORMAL(1 << 1),//2
	UNK(1 << 2),//4
	PROTECT(1 << 3),//8
	MPSHIELD(1 << 4);//16

	private int id;

	private ShieldType(int id) {
		this.id = id;
	}

	public int getId() {
		return id;
	}
}
