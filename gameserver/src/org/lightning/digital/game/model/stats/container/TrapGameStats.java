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

import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.stats.calc.Stat2;

/**
 * @author ATracer
 */
public class TrapGameStats extends NpcGameStats {

	public TrapGameStats(Npc owner) {
		super(owner);
	}

	@Override
	public Stat2 getStat(StatEnum statEnum, int base) {
		Stat2 stat = super.getStat(statEnum, base);
		if (owner.getMaster() == null)
			return stat;
		switch (statEnum) {
			case BOOST_MAGICAL_SKILL:
			case MAGICAL_ACCURACY:
				// bonus is calculated from stat bonus of master (only green value)
				stat.setBonusRate(0.7f); //TODO: retail formula?
				return owner.getMaster().getGameStats().getItemStatBoost(statEnum, stat);
		default:
			break;

		}
		return stat;
	}
	
	@Override
	public Stat2 getAttackRange() {
		return getStat(StatEnum.ATTACK_RANGE, 5 + 2);
		
	}
	
	@Override
	public int getEffectiveRange() {
		int range = 10;
		String ownerName = owner.getName();
		switch (ownerName) {
		case "destruction trap":
		case "explosion trap":
		case "skybound trap":
		case "spike bite trap":
		case "storm mine":
		case "scrapped mechanisms":
		case "trap of vengeful spirit":
		case "nightmare cage":
			range = 10;
			break;
		case "trap of clairvoyance":
			range = 30;
			break;
		case "shock trap":
		case "collision trap":
			range = 5;
			break;
		case "trap of dust":
			range = 8;
			break;
		}
		return range;
	}
	
	@Override
	public Stat2 getMAccuracy() {
		int value = 1000;
			switch(owner.getName()) {
				case "destruction trap":
					value = 1876;
					break;
				case "spike bite trap":
				case "explosion trap":
				case "spike trap":
				case "trap of sleep":
				case "trap of dust":
				case "shock trap":
				case "poisoning trap":
				case "trap of slowing":
				case "blazing trap":
					value = 2361;
					break;
				case "storm mine":
				case "skybound trap":
					value = 2406;
					break;
				case "trap of clairvoyance":
					value = 1050;
					break;
				case "snare trap":
				case "scrapped mechanisms":
				case "trap of vengeful spirit":
				case "collision trap":
					value = 2528;
					break;
					
			}
			value *= 1.2f; // TODO
			return getStat(StatEnum.MAGICAL_ACCURACY, value);
	}
}
