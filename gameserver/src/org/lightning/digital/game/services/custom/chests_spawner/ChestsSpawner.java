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
package org.lightning.digital.game.services.custom.chests_spawner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.GeoDataConfig;
import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.ChatType;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureVisualState;
import org.lightning.digital.game.network.aion.serverpackets.SM_MESSAGE;
import org.lightning.digital.game.services.custom.CustomSpawnsService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.WorldPosition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.services.CronService;
import com.aionemu.commons.utils.Rnd;

/**
 * @author ViAl
 *
 */
public class ChestsSpawner {

	private static final Logger log = LoggerFactory.getLogger("CUSTOM_EVENTS_LOG");
	
	public static final int SPAWNS_COUNT = 5;
	public static final int DESPAWN_SPAWNS_COUNT = 15;
	public static final int CUSTOM_SPAWN_ID = 600100005;
	public static final int CUSTOM_SPAWN_NPC_ID = 701976;
	public static final long RESPAWN_DELAY = 15 * 60 * 1000;
	public static final int FLAGS_COUNT = 3;
	public static final int FLAG_NPC_ID = 831980;
	public static final int FLAG_CUSTOM_SPAWN_ID = 600100006;
	public static final int CHEST_SPAWN_XY_OFFSET = 30;
	public static final int CHEST_SPAWN_Z_OFFSET = 0;
	
	private final WorldMapInstance instance;
	private final List<WorldPosition> allSpawns;
	private final String spawnCron;
	private final String despawnCron;
	
	
	private Future<?> spawnTask = null;
	@SuppressWarnings("unused")
	private int chestsCounter = 0;
	private Map<Integer, List<VisibleObject>> currentSpawns = new HashMap<>();
	
	public ChestsSpawner(WorldMapInstance instance, List<WorldPosition> allSpawns, String spawnCron, String despawnCron) {
		this.instance = instance;
		this.allSpawns = allSpawns;
		this.spawnCron = spawnCron;
		this.despawnCron = despawnCron;
	}
	
	public void start() {
		scheduleChestsSpawnTask();
		scheduleChestsDespawnTask();
	}
	
	public void end() {
		cancellChestSpawn();
	}
	
	private void scheduleChestsSpawnTask() {
		CronService.getInstance().schedule(() -> {
			spawnTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
				despawnOldChests();
				spawnNewChests();
			}, 3 * 60 * 1000, RESPAWN_DELAY);
		}, spawnCron);
	}
	
	private void cancellChestSpawn() {
		if(this.spawnTask != null) {
			this.spawnTask.cancel(false);
			this.spawnTask = null;
		}
	}
	
	private void scheduleChestsDespawnTask() {
		CronService.getInstance().schedule(() -> {
			despawnAllFlags();
			if(spawnTask != null) {
				spawnTask.cancel(false);
				spawnTask = null;
			}
			for(Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendBrightYellowMessage(player, 
						"Локация спавна сундуков с наградами переключена.",
						"Reward chests spawn location switched.");
			}
		}, despawnCron);
	}
	
	public void spawnNewChests() {
		for(int i = 0; i < SPAWNS_COUNT && i < allSpawns.size(); i++) {
			WorldPosition pos = allSpawns.get(Rnd.get(0, allSpawns.size() - 1));
			Npc chest = (Npc) CustomSpawnsService.getInstance().spawnCustomNpc(CUSTOM_SPAWN_ID, CUSTOM_SPAWN_NPC_ID, pos.getMapId(), instance.getInstanceId(), pos.getX(), pos.getY(), pos.getZ() + CHEST_SPAWN_Z_OFFSET, pos.getHeading());
			//onChestSpawn(chest);
			List<VisibleObject> spawns = new ArrayList<>();
			currentSpawns.put(chest.getObjectId(), spawns);
			spawnFlags(chest);
			chestsCounter++;
			log.info(String.format("Spawning Reward CHESTS: //moveto %d %f %f %f", pos.getMapId(), pos.getX(), pos.getY(), pos.getZ()).replaceAll(",", "."));
		}
	}
	
	private void spawnFlags(VisibleObject chest) {
		VisibleObject flag = CustomSpawnsService.getInstance().spawnCustomNpc(FLAG_CUSTOM_SPAWN_ID, FLAG_NPC_ID, chest.getWorldId(), instance.getInstanceId(),  chest.getX(), chest.getY(), chest.getZ(), chest.getHeading());
		currentSpawns.get(chest.getObjectId()).add(flag);
		for(int i = 0; i < FLAGS_COUNT; i++) {
			WorldPosition pos = allSpawns.get(Rnd.get(0, allSpawns.size() - 1));
			flag = CustomSpawnsService.getInstance().spawnCustomNpc(FLAG_CUSTOM_SPAWN_ID, FLAG_NPC_ID, pos.getMapId(), instance.getInstanceId(), pos.getX(), pos.getY(), pos.getZ(), pos.getHeading());
			currentSpawns.get(chest.getObjectId()).add(flag);
			log.info(String.format("Spawning Reward FLAGS: //moveto %d %f %f %f", pos.getMapId(), pos.getX(), pos.getY(), pos.getZ()).replaceAll(",", "."));
		}
	}
	
	private void despawnOldChests() {
		for(Npc chest : instance.getNpcs(CUSTOM_SPAWN_NPC_ID)) {
			onChestDespawn(chest);
			chest.getController().onDelete();
		}
		currentSpawns.clear();
		/*if(chestsCounter >= DESPAWN_SPAWNS_COUNT) {
			for(Npc chest : instance.getNpcs(CUSTOM_SPAWN_NPC_ID)) {
				onChestDespawn(chest);
				chest.getController().onDelete();
			}
			currentSpawns.clear();
		}*/
	}
	
	public void onChestDespawn(Npc chest) {
		List<VisibleObject> flags = currentSpawns.remove(chest.getObjectId());
		if(flags != null) {
			for(VisibleObject flag : flags)
				flag.getController().onDelete();
		}
	}
	
	@SuppressWarnings("unused")
	private void onChestSpawn(Npc chest) {
		chest.getEffectController().setAbnormal(AbnormalState.HIDE.getId());
		chest.setVisualState(CreatureVisualState.HIDE20);
		ThreadPoolManager.getInstance().schedule(() -> {
			if(GeoDataConfig.GEO_ENABLE) {
				boolean plus = Rnd.get(1, 100) >= 50;
				if(plus) {
					float newX = chest.getX() + Rnd.get(5, CHEST_SPAWN_XY_OFFSET);
					float newY = chest.getY() + Rnd.get(5, CHEST_SPAWN_XY_OFFSET);;
					float newZ = GeoEngine.getInstance().getZ(chest.getWorldId(), newX, newY);
					World.getInstance().updatePosition(chest, newX, newY, newZ, chest.getHeading());
				}
				else {
					float newX = chest.getX() - Rnd.get(5, CHEST_SPAWN_XY_OFFSET);;
					float newY = chest.getY() - Rnd.get(5, CHEST_SPAWN_XY_OFFSET);;
					float newZ = GeoEngine.getInstance().getZ(chest.getWorldId(), newX, newY);
					World.getInstance().updatePosition(chest, newX, newY, newZ, chest.getHeading());
				}
			}
			else {
				World.getInstance().updatePosition(chest, chest.getX(), chest.getY(), chest.getZ() - CHEST_SPAWN_Z_OFFSET, chest.getHeading());
			}
			chest.getEffectController().unsetAbnormal(AbnormalState.HIDE.getId());
			chest.unsetVisualState(CreatureVisualState.HIDE20);
			chest.clearKnownlist();
			chest.updateKnownlist();
			for(Player player : chest.getKnownList().getKnownPlayers().values())
				PacketSendUtility.sendPacket(player, new SM_MESSAGE(((Npc) chest).getObjectId(), ((Npc) chest).getName(),
						"Here i am!", ChatType.NORMAL));
		}, RESPAWN_DELAY);
	}
	
	private void despawnAllFlags() {
		for(Npc npc : instance.getNpcs(FLAG_NPC_ID))
			npc.getController().onDelete();
		for(Npc npc : instance.getNpcs(CUSTOM_SPAWN_NPC_ID))
			npc.getController().onDelete();
	}
	
	public boolean isActivated() {
		return this.spawnTask != null;
	}
}
