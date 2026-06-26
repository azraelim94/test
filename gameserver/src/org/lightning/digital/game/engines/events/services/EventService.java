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
package org.lightning.digital.game.engines.events.services;

import java.util.Iterator;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.EventEngine;
import org.lightning.digital.game.engines.events.restrictions.RestrictionEventManager;
import org.lightning.digital.game.engines.events.tasks.EmptyEventCheckerTask;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.engines.spawn.managers.StaticDoorSpawnManager;
import org.lightning.digital.game.engines.spawn.models.VisibleObjectSpawner;
import org.lightning.digital.game.engines.spawn.models.WalkerFormator;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.drop.NpcDrop;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.league.League;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.Spawn;
import org.lightning.digital.game.model.templates.spawns.SpawnSpotTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.SystemMessageId;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMap;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.WorldMapInstanceFactory;
import org.lightning.digital.game.world.models.InstanceType;

/**
 * @author WeRn
 *
 */
public class EventService {
	
	private static final LoggerType logger = LoggerType.EVENT_SYSTEM;

	public EventService() {
		LoggerManager.info("[EventService]: Load service.", logger);
		RestrictionEventManager.getInstance();
	}
	
	public synchronized WorldMapInstance getNextAvailableEventInstance(CustomEvent event, int channel) {
		WorldMap map = World.getInstance().getWorldMap(event.getWorldId());
		int nextInstanceId = channel == 0 ? map.getNextInstanceId() : channel;
		LoggerManager.info("Creating new event instance:" + event.getDescriptions().getDescription(Language.RUSSIAN).getName() + ", id:" + nextInstanceId, logger);
		WorldMapInstance worldMapInstance = WorldMapInstanceFactory.createEventWorldMapInstance(map, nextInstanceId, 0, event.getInstanceType(), event.getEventId());
		map.addInstance(nextInstanceId, worldMapInstance);
		EventEngine.getInstance().onEventCreate(worldMapInstance);
		StaticDoorSpawnManager.spawnTemplate(event.getWorldId(), nextInstanceId);
		if(event.getSpawnMap() != null) {
			for(Spawn spawn : event.getSpawnMap().getSpawns()) {
				for(SpawnSpotTemplate spot : spawn.getSpawnSpotTemplates()) {
					SpawnTemplate spawnTemplate = SpawnEngine.addNewSpawn(map.getMapId(), spawn.getNpcId(), spot.getX(), spot.getY(),	spot.getZ(), spot.getHeading(), spawn.getRespawnTime());
					spawnTemplate.setStaticId(spot.getStaticId());
					spawnTemplate.setWalkerId(spot.getWalkerId());
					spawnTemplate.setCustomEventTemplate(event);
					NpcTemplate npcTemplate = null;
					if (event.getNpcData() != null) {
						npcTemplate = event.getNpcData().getNpcTemplate(spawn.getNpcId());
					}
					if(npcTemplate == null) {
						npcTemplate = DataManager.NPC_DATA.getNpcTemplate(spawn.getNpcId());
					}
					if (event.getNpcData() != null && event.getNpcDropData() != null) {
						if(event.getNpcData().getNpcTemplate(spawn.getNpcId()) != null) {
							NpcDrop npcDrop = event.getNpcDropData().getNpcDrop(spawn.getNpcId());
							if (npcDrop != null)
								npcTemplate.setNpcDrop(npcDrop);
						}
					}
					else {
						NpcDrop npcDrop = DataManager.NPC_DROP_DATA.getNpcDrop(spawn.getNpcId());
						npcTemplate.setNpcDrop(npcDrop);
					}
					VisibleObjectSpawner.spawnEventNpc(spawnTemplate, npcTemplate, nextInstanceId);
				}
			}
		}

		if (!event.isPermanentInstance()) {
			startInstanceChecker(worldMapInstance);
		}

		return worldMapInstance;
	}
	
	public synchronized WorldMapInstance getNextAvailableEventInstance(CustomEvent event) {
		return getNextAvailableEventInstance(event, 0);
	}

	public void destroyInstance(WorldMapInstance instance) {
		instance.getEventHandler().onStartEventDestroy();
		if (instance.getEmptyInstanceTask() != null) {
			instance.getEmptyInstanceTask().cancel(false);
		}
		WorldMap map = World.getInstance().getWorldMap(instance.getMapId());
		if (!map.isInstanceType() && instance.getInstanceType() == InstanceType.NORMAL)
			return;
		int instanceId = instance.getInstanceId();
		map.removeWorldMapInstance(instanceId);
		instance.setDestroyed();
		LoggerManager.info("Destroying instance:" + instance.getMapId() + " " + instanceId, LoggerType.EVENT_SYSTEM);

		Iterator<VisibleObject> it = instance.objectIterator();
		while (it.hasNext()) {
			VisibleObject obj = it.next();
			if (obj instanceof Player) {
				Player player = (Player) obj;
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(SystemMessageId.LEAVE_INSTANCE_NOT_PARTY));
				TeleportService2.teleportFromEvent(player);
			}
			else {
				obj.getController().onDelete();
			}
		}
		instance.getEventHandler().onEventDestroy();
		WalkerFormator.onInstanceDestroy(instance.getMapId(), instanceId);
	}
	
	public void onTeleportEvent(WorldMapInstance instance, Player player) {
		instance.getEventHandler().teleportToEventStart(player);
	}

	public void registerPlayerWithEvent(WorldMapInstance instance, Player player) {
		instance.registerPlayer(player);
		instance.getEventHandler().onRegisterOnEvent(player);
	}

	public void registerGroupWithEvent(WorldMapInstance instance, PlayerGroup group, int playerSize) {
		instance.registerGroup(group, playerSize);
	}

	public void registerAllianceWithEvent(WorldMapInstance instance, PlayerAlliance group, int playerSize) {
		instance.registerAlliance(group, playerSize);
	}

	public void registerLeagueWithEvent(WorldMapInstance instance, League group, int playerSize) {
		instance.registerLeague(group, playerSize);
	}

	public WorldMapInstance getRegisteredEvent(int worldId, int objectId) {
		Iterator<WorldMapInstance> iterator = World.getInstance().getWorldMap(worldId).iterator();
		while (iterator.hasNext()) {
			WorldMapInstance instance = iterator.next();
			if (instance.isRegistered(objectId)) {
				return instance;
			}
		}
		return null;
	}

	public WorldMapInstance getPersonalEvent(int worldId, int ownerId) {
		if (ownerId == 0)
			return null;
		Iterator<WorldMapInstance> iterator = World.getInstance().getWorldMap(worldId).iterator();
		while (iterator.hasNext()) {
			WorldMapInstance instance = iterator.next();
			if (instance.isPersonal() && instance.getOwnerId() == ownerId)
				return instance;
		}
		return null;
	}

	public WorldMapInstance getBeginnerEvent(int worldId, int registeredId) {
		WorldMapInstance instance = getRegisteredEvent(worldId, registeredId);
		if (instance == null)
			return null;
		return instance.isBeginnerInstance() ? instance : null;
	}

	public void onPlayerLogin(Player player) {
		player.getPosition().getWorldMapInstance().getEventHandler().onPlayerLogin(player);
		TeleportService2.teleportFromEvent(player);
	}

	private void startInstanceChecker(WorldMapInstance worldMapInstance) {
		worldMapInstance.setEmptyInstanceTask(ThreadPoolManager.getInstance().scheduleAtFixedRate(new EmptyEventCheckerTask(worldMapInstance), 150000, 60000));
	}
	
    public static EventService getInstance() {
        return SingletonHolder.instance;
    }
    
    private static final class SingletonHolder {
        protected static final EventService instance = new EventService();
    }
}
