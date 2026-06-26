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
package org.lightning.digital.game.services.custom;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.engines.spawn.models.VisibleObjectSpawner;
import org.lightning.digital.game.model.drop.NpcDrop;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.templates.custom_npcs.CustomSpawn;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.Spawn;
import org.lightning.digital.game.model.templates.spawns.SpawnMap;
import org.lightning.digital.game.model.templates.spawns.SpawnSpotTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.services.CronService;
import com.aionemu.commons.services.cron.CronServiceException;

/**
 * @author ViAl
 */
public class CustomSpawnsService {

	private static final Logger log = LoggerFactory.getLogger(CustomSpawnsService.class);
	private static final Map<Integer, List<VisibleObject>> npcsToDespawn = new HashMap<Integer,List<VisibleObject>>();
	
	public static final CustomSpawnsService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final CustomSpawnsService instance = new CustomSpawnsService();
	}

	private CustomSpawnsService() {
		for (CustomSpawn customSpawn : DataManager.CUSTOM_SPAWNS_DATA.getCustomSpawns()) {
			if (customSpawn.isEnabled()) {
				if (customSpawn.getScheduleSpawn().isEmpty())
					spawn(customSpawn);
				else
					scheduleSpawn(customSpawn);
			}
		}
	}
	
	private void scheduleSpawn(final CustomSpawn spawn) {
		try {
			CronService.getInstance().schedule(() -> {
				spawn(spawn);
			}, spawn.getScheduleSpawn());
		}
		catch(CronServiceException e) {
			log.error("Wrong cron spawn expression for spawn #"+spawn.getId());
		}
		catch(Exception e) {
			log.error("Error while scheduling spawn of #"+spawn.getId(), e);
		}
		
		try {
			if(!spawn.getScheduleDespawn().isEmpty()) {
				CronService.getInstance().schedule(() -> {
					despawn(spawn);
				}, spawn.getScheduleDespawn());
			}
		}
		catch(CronServiceException e) {
			log.error("Wrong cron despawn expression for spawn #"+spawn.getId());
		}
		catch(Exception e) {
			log.error("Error while scheduling despawn of #"+spawn.getId(), e);
		}
	}
	
	public void spawn(int spawnId) {
		CustomSpawn spawn = DataManager.CUSTOM_SPAWNS_DATA.getCustomSpawn(spawnId);
		if(spawn != null)
			spawn(spawn);
	}
	
	private void spawn(CustomSpawn customSpawn) {
		if (customSpawn.getSpawnMaps() != null) {
			log.info("Custom spawn #"+customSpawn.getId()+", name:"+customSpawn.getName()+", was spawned.");
			
			for(SpawnMap spawnMap : customSpawn.getSpawnMaps()) {
				for (Spawn spawn : spawnMap.getSpawns()) {
					for (SpawnSpotTemplate spot : spawn.getSpawnSpotTemplates()) {
						SpawnTemplate spawnTemplate = SpawnEngine.addNewSpawn(spawnMap.getMapId(), spawn.getNpcId(), spot.getX(),
							spot.getY(), spot.getZ(), spot.getHeading(), spawn.getRespawnTime());
						spawnTemplate.setStaticId(spot.getStaticId());
						spawnTemplate.setWalkerId(spot.getWalkerId());
						int objectId = spawn.getNpcId();
						if (objectId > 400000 && objectId < 499999) {
							VisibleObject npc = VisibleObjectSpawner.spawnGatherable(spawnTemplate, 1);
							addNpcToDespawn(customSpawn.getId(), npc);
						}
						else {
							NpcTemplate npcTemplate = null;
							if (customSpawn.getNpcData() != null) {
								npcTemplate = customSpawn.getNpcData().getNpcTemplate(spawn.getNpcId());
								if(npcTemplate != null && !npcTemplate.getName().isEmpty()) {
									spawnTemplate.setMasterName(npcTemplate.getName());
								}
							}
							if (npcTemplate == null) {
								npcTemplate = DataManager.NPC_DATA.getNpcTemplate(spawn.getNpcId());
							}
							if (customSpawn.getNpcData() != null && customSpawn.getNpcDropData() != null) {
								if (customSpawn.getNpcData().getNpcTemplate(spawn.getNpcId()) != null) {
									NpcDrop npcDrop = customSpawn.getNpcDropData().getNpcDrop(spawn.getNpcId());
									if (npcDrop != null)
										npcTemplate.setNpcDrop(npcDrop);
								}
							}
							else {
								NpcDrop npcDrop = DataManager.NPC_DROP_DATA.getNpcDrop(spawn.getNpcId());
								npcTemplate.setNpcDrop(npcDrop);
							}
							VisibleObject npc = VisibleObjectSpawner.spawnEventNpc(spawnTemplate, npcTemplate, 1);
							addNpcToDespawn(customSpawn.getId(), npc);
						}
					}
				}
			}
		}
	}
	
	private void despawn(CustomSpawn spawn) {
		List<VisibleObject> npcs = npcsToDespawn.get(spawn.getId());
		if(npcs == null)
			return;
		for(VisibleObject npc : npcs) {
			npc.getController().onDelete();
		}
		npcs.clear();
	}
	
	public void despawn(int spawnId) {
		List<VisibleObject> npcs = npcsToDespawn.get(spawnId);
		if(npcs == null)
			return;
		for(VisibleObject npc : npcs) {
			npc.getController().onDelete();
		}
		npcs.clear();
	}
	
	public void addNpcToDespawn(int spawnId, VisibleObject npc) {
		if(!npcsToDespawn.containsKey(spawnId))
			npcsToDespawn.put(spawnId, new ArrayList<VisibleObject>());
		npcsToDespawn.get(spawnId).add(npc);
	}
	
	public VisibleObject spawnCustomNpc(int spawnId, int npcId, int worldId, int instanceId, float x, float y, float z, byte h) {
		SpawnTemplate spawnTemplate = SpawnEngine.addNewSingleTimeSpawn(worldId, npcId, x, y, z, h);
		CustomSpawn customSpawn = DataManager.CUSTOM_SPAWNS_DATA.getCustomSpawn(spawnId);
		NpcTemplate npcTemplate = null;
		if (customSpawn.getNpcData() != null) {
			npcTemplate = customSpawn.getNpcData().getNpcTemplate(npcId);
			if(npcTemplate != null && !npcTemplate.getName().isEmpty()) {
				spawnTemplate.setMasterName(npcTemplate.getName());
			}
		}
		if (npcTemplate == null) {
			npcTemplate = DataManager.NPC_DATA.getNpcTemplate(npcId);
		}
		if (customSpawn.getNpcData() != null && customSpawn.getNpcDropData() != null) {
			if (customSpawn.getNpcData().getNpcTemplate(npcId) != null) {
				NpcDrop npcDrop = customSpawn.getNpcDropData().getNpcDrop(npcId);
				if (npcDrop != null)
					npcTemplate.setNpcDrop(npcDrop);
			}
		}
		else {
			NpcDrop npcDrop = DataManager.NPC_DROP_DATA.getNpcDrop(npcId);
			npcTemplate.setNpcDrop(npcDrop);
		}
		return VisibleObjectSpawner.spawnEventNpc(spawnTemplate, npcTemplate, instanceId);
	}
}
