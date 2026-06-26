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
package org.lightning.digital.game.world.models;

import org.lightning.digital.game.model.gameobjects.player.Player;


/**
 * @author WeRn
 *
 */
public enum InstanceType {
	
	NORMAL,
	FFA,
	PVP,
	TVT,
	LEGION_WAR,
	PEACE;
	
	public static boolean isIn(Player player, InstanceType type) {
		return player.getPosition().getWorldMapInstance().getInstanceType() == type;
	}
	
	public static boolean isInEventInstance(Player player) {
		return player.getPosition().getWorldMapInstance().getInstanceType() != InstanceType.NORMAL;
	}
	
	public static boolean isInBattleInstance(Player player) {
		return isInTVT(player) || isInFFA(player) || isInLegionWar(player) || isInPVP(player);
	}

	public static boolean isInTVT(Player player) {
		return player.getPosition().getWorldMapInstance().isTVTInstance();
	}

	public static boolean isInFFA(Player player) {
		return player.getPosition().getWorldMapInstance().isFFAInstance();
	}

	public static boolean isInPVP(Player player) {
		return player.getPosition().getWorldMapInstance().isPVPInstance();
	}
	
	public static boolean isInLegionWar(Player player) {
		return player.getPosition().getWorldMapInstance().isLegionWarInstance();
	}
	
	public static boolean isInPeace(Player player) {
		return player.getPosition().getWorldMapInstance().isPeaceInstance();
	}

}
