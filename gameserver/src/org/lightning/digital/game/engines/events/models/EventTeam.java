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
package org.lightning.digital.game.engines.events.models;

/**
 * @author WeRn
 *
 */
public enum EventTeam {

	NONE(0, "NONE TEAM", -1),
	RED(1, "RED", 0),
	BLUE(2, "BLUE", 1),
	YELLOW(3, "YELLOW", 2),
	GREEN(4, "GREEN", 3);
	
	private int id;
	private String name;
	private int pointIndex;
	
	private EventTeam(int id, String name, int pointIndex) {
		this.id = id;
		this.name = name;
		this.pointIndex = pointIndex;
	}
	
	public int getId() {
		return this.id;
	}
	
	public String getName() {
		return this.name;
	}
	
	public int getPointIndex() {
		return pointIndex;
	}
}
