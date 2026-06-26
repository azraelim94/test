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
package org.lightning.digital.game.engines.world;

import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.world.WorldMap;

/**
 * @author WeRn
 *
 */
public class GeneralWorldHandler implements WorldHandler {

	protected WorldMap map;
	protected int mapId;

	public void onWorldCreate(WorldMap map) {
		this.map = map;
		this.mapId = map.getMapId();
	}
	
	public void onEnterWorld(Player player) {
	}
	
	@Override
	public void onPlayerLogin(Player player) {
	}

	@Override
	public void onPlayerLogOut(Player player) {
	}
	
	@Override
	public void onLeaveWorld(Player player) {
	}
	
	@Override
	public void onDie(Player player, Creature lastAttacker) {
	}
	
	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
	}

	@Override
	public void onAddAp(Player player, int value) {
	}

	@Override
	public void onHeal(Player effector, Player effected, int value) {
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
	}

	@Override
	public void onEnterZone(Player player, ZoneInstance zone) {
	}

	@Override
	public void onLeaveZone(Player player, ZoneInstance zone) {
	}
	

}
