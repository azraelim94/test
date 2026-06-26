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
package org.lightning.digital.game.model.siege;

import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.Race;

/**
 * @author Sarynth
 */
public enum SiegeRace {
	ELYOS(Race.ELYOS),
	ASMODIANS(Race.ASMODIANS),
	BALAUR(2, 1800485);

	private int raceId;
	private DescriptionId descriptionId;

	private SiegeRace(Race race) {
		this.raceId = race.getRaceId();
		this.descriptionId = race.getRaceDescriptionId();
	}

	private SiegeRace(int id, int descriptionId) {
		this.raceId = id;
		this.descriptionId = new DescriptionId(descriptionId);
	}

	public int getRaceId() {
		return this.raceId;
	}

	public static SiegeRace getByRace(Race race){
		switch (race){
			case ASMODIANS:
				return SiegeRace.ASMODIANS;
			case ELYOS:
				return SiegeRace.ELYOS;
			default:
				return SiegeRace.BALAUR;
		}
	}

	
	/**
	 * @return the descriptionId
	 */
	public DescriptionId getDescriptionId() {
		return descriptionId;
	}
}
