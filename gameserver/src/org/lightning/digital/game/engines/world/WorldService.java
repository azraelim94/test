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
import org.lightning.digital.game.world.models.InstanceType;

/**
 * @author WeRn
 *
 */
public class WorldService {

	public static void onEnterInstance(Player player) {
		if (player.getPosition().isInstanceMap() || InstanceType.isInEventInstance(player) || InstanceType.isInBattleInstance(player)) {
			return;
		}
		player.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onEnterWorld(player);
	}
	
	public static void onPlayerLogin(Player player) {
		if (player.getPosition().isInstanceMap() || InstanceType.isInEventInstance(player) || InstanceType.isInBattleInstance(player)) {
			return;
		}
		player.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onPlayerLogin(player);
	}
	
	public static void onPlayerLogOut(Player player) {
		if (player.getPosition().isInstanceMap() || InstanceType.isInEventInstance(player) || InstanceType.isInBattleInstance(player)) {
			return;
		}
		player.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onPlayerLogOut(player);
	}
	
	public static void onLeaveWorld(Player player) {
		if (player.getPosition().isInstanceMap() || InstanceType.isInEventInstance(player) || InstanceType.isInBattleInstance(player)) {
			return;
		}
		player.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onLeaveWorld(player);
	}
	
	public static void onDie(Player player, Creature lastAttacker) {
		if (player.getPosition().isInstanceMap() || InstanceType.isInEventInstance(player) || InstanceType.isInBattleInstance(player)) {
			return;
		}
		player.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onDie(player, lastAttacker);
	}
	
	public static void onDie(Npc npc, Creature lastAttacker) {
		if (npc.getPosition().isInstanceMap()) {
			return;
		}
		npc.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onDie(npc, lastAttacker);
	}
	
	public static void onAddAp(Player player, int value) {
		if (player.getPosition().isInstanceMap() || InstanceType.isInEventInstance(player) || InstanceType.isInBattleInstance(player)) {
			return;
		}
		player.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onAddAp(player, value);
	}
	
	public static void onHeal(Player effector, Player effected, int value) {
		if (effector.getPosition().isInstanceMap() || InstanceType.isInEventInstance(effector) || InstanceType.isInBattleInstance(effector)) {
			return;
		}
		if (effected.getPosition().isInstanceMap() || InstanceType.isInEventInstance(effected) || InstanceType.isInBattleInstance(effected)) {
			return;
		}
		effector.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onHeal(effector, effected, value);
	}
	
	public static void handleUseItemFinish(Player player, Npc npc) {
		if (player.getPosition().isInstanceMap() || InstanceType.isInEventInstance(player) || InstanceType.isInBattleInstance(player)) {
			return;
		}
		npc.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().handleUseItemFinish(player, npc);
	}
	
	public static void onEnterZone(Player player, ZoneInstance zone) {
		if (player.getPosition().isInstanceMap() || InstanceType.isInEventInstance(player) || InstanceType.isInBattleInstance(player)) {
			return;
		}
		player.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onEnterZone(player, zone);
	}
	
	public static void onLeaveZone(Player player, ZoneInstance zone) {
		if (player.getPosition().isInstanceMap() || InstanceType.isInEventInstance(player) || InstanceType.isInBattleInstance(player)) {
			return;
		}
		player.getPosition().getWorldMapInstance().getWorldMap().getWorldHandler().onLeaveZone(player, zone);
	}
}
