/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 * aion-emu is free software: you can redistribute it and/or modify it under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 *
 * aion-emu is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR
 * A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.PlayerInitialData.LocationData;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.BindPointPosition;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.templates.spawns.basespawns.BaseSpawnTemplate;
import org.lightning.digital.game.model.templates.world.WorldMapTemplate;
import org.lightning.digital.game.world.container.PlayerContainer;
import org.lightning.digital.game.world.exceptions.AlreadySpawnedException;
import org.lightning.digital.game.world.exceptions.DuplicateAionObjectException;
import org.lightning.digital.game.world.exceptions.NotSetPositionException;
import org.lightning.digital.game.world.exceptions.WorldMapNotExistException;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.GenericValidator;

/**
 * World object for storing and spawning, despawning etc players and other in-game objects. It also manage WorldMaps and
 * instances.
 * 
 * @author -Nemesiss-, Source, Wakizashi
 */
public class World {

	/**
	 * Logger for this class.
	 */
	private static final Logger log = LoggerFactory.getLogger(World.class);

	/**
	 * Container with all players that entered world.
	 */
	private final PlayerContainer allPlayers;

	/**
	 * Container with all AionObjects in the world [ie Players, Npcs etc]
	 */
	private final ConcurrentHashMap<Integer, VisibleObject> allObjects;

	/**
	 * Container with all SiegeNpcs in the world [SiegeNpcs,SiegeProtectors etc]
	 */
	private final ConcurrentHashMap<Integer, Collection<SiegeNpc>> localSiegeNpcs = new ConcurrentHashMap<>();

	/**
	 * Container with all Npcs related to base spawns
	 */
	private final ConcurrentHashMap<Integer, List<Npc>> baseNpc;

	/**
	 * Container with all Npcs in the world
	 */
	private final ConcurrentHashMap<Integer, Npc> allNpcs;

	/**
	 * World maps supported by server.
	 */
	private final ConcurrentHashMap<Integer, WorldMap> worldMaps;

	/**
	 * Constructor.
	 */
	private World() {
		allPlayers = new PlayerContainer();
		allObjects = new ConcurrentHashMap<>();
		baseNpc = new ConcurrentHashMap<>();
		allNpcs = new ConcurrentHashMap<>();
		worldMaps = new ConcurrentHashMap<>();

		for (WorldMapTemplate template : DataManager.WORLD_MAPS_DATA) {
			worldMaps.put(template.getMapId(), new WorldMap(template, this));
		}
		log.info("World: " + worldMaps.size() + " worlds map created.");
	}

	public static World getInstance() {
		return SingletonHolder.instance;
	}

	/**
	 * Store object in the world.
	 * 
	 * @param object
	 */
	public void storeObject(VisibleObject object) {
		if (object.getPosition() == null) {
			log.warn("Not putting object with null position!!! " + object.getObjectTemplate().getTemplateId());
			return;
		}
		if (allObjects.put(object.getObjectId(), object) != null)
			throw new DuplicateAionObjectException();

		if (object instanceof Player) {
			allPlayers.add((Player) object);
		}

		if (object instanceof SiegeNpc) {
			SiegeNpc siegeNpc = (SiegeNpc) object;
			Collection<SiegeNpc> npcs = localSiegeNpcs.get(siegeNpc.getSiegeId());
			if (npcs == null) {
				synchronized (localSiegeNpcs) {
					if (localSiegeNpcs.containsKey(siegeNpc.getSiegeId())) {
						npcs = localSiegeNpcs.get(siegeNpc.getSiegeId());
					}
					else {
						// We now have multi-threaded siege timers
						// This should be thread-safe
						npcs = new ArrayList<>();
						localSiegeNpcs.put(siegeNpc.getSiegeId(), npcs);
					}
				}
			}

			npcs.add(siegeNpc);
		}

		if (object.getSpawn() instanceof BaseSpawnTemplate) {
			BaseSpawnTemplate bst = (BaseSpawnTemplate) object.getSpawn();
			int baseId = bst.getId();
			if (!baseNpc.containsKey(baseId)) {
				baseNpc.put(baseId, new ArrayList<>());
			}
			baseNpc.get(baseId).add((Npc) object);
		}

		if (object instanceof Npc) {
			allNpcs.put(object.getObjectId(), (Npc) object);
		}
	}

	/**
	 * Remove Object from the world.<br>
	 * If the given object is Npc then it also releases it's objId from IDFactory.
	 * 
	 * @param object
	 */
	public void removeObject(VisibleObject object) {
		allObjects.remove(object.getObjectId());

		if (object instanceof SiegeNpc) {
			SiegeNpc siegeNpc = (SiegeNpc) object;
			Collection<SiegeNpc> locSpawn = localSiegeNpcs.get(siegeNpc.getSiegeId());
			if (!GenericValidator.isBlankOrNull(locSpawn)) {
				locSpawn.remove(siegeNpc);
			}
		}

		if (object.getSpawn() instanceof BaseSpawnTemplate) {
			BaseSpawnTemplate bst = (BaseSpawnTemplate) object.getSpawn();
			int baseId = bst.getId();
			baseNpc.get(baseId).remove((Npc) object);
		}

		if (object instanceof Npc) {
			allNpcs.remove(object.getObjectId());
		}

		if (object instanceof Player) {
			allPlayers.remove((Player) object);
		}
	}

	/**
	 * Returns Players iterator.
	 * 
	 * @return Players iterator.
	 */
	public Iterator<Player> getPlayersIterator() {
		return allPlayers.iterator();
	}
	
	public PlayerContainer getPlayerContainer() {
		return allPlayers;
	}

	public Collection<SiegeNpc> getLocalSiegeNpcs(int locationId) {
		Collection<SiegeNpc> result = localSiegeNpcs.get(locationId);
		return result != null ? result : Collections.<SiegeNpc> emptySet();
	}

	public List<Npc> getBaseSpawns(int baseId) {
		return baseNpc.get(baseId);
	}

	public Collection<Npc> getNpcs() {
		return allNpcs.values();
	}

	/**
	 * Finds player by player name.
	 * 
	 * @param name
	 *          - name of player
	 * @return Player
	 */
	public Player findPlayer(String name) {
		return allPlayers.get(name);
	}

	/**
	 * Finds player by player objectId.
	 * 
	 * @param objectId
	 *          - objectId of player
	 * @return Player
	 */
	public Player findPlayer(int objectId) {
		return allPlayers.get(objectId);
	}
	
	public Player findPlayerAccount(int accountId) {
		return allPlayers.getByAccountId(accountId);
	}

	/**
	 * Finds VisibleObject by objectId.
	 * 
	 * @param objectId
	 *          - objectId of AionOabject
	 * @return AionObject
	 */
	public VisibleObject findVisibleObject(int objectId) {
		return allObjects.get(objectId);
	}

	/**
	 * Check whether object is in world
	 * 
	 * @param object
	 * @return
	 */
	public boolean isInWorld(VisibleObject object) {
		return allObjects.containsKey(object.getObjectId());
	}

	/**
	 * Return World Map by id
	 * 
	 * @param id
	 *          - id of world map.
	 * @return World map.
	 */
	public WorldMap getWorldMap(int id) {
		WorldMap map = worldMaps.get(id);
		/**
		 * Check if world map exist
		 */
		if (map == null)
			throw new WorldMapNotExistException("Map: " + id + " not exist!");
		return map;
	}

	/**
	 * Update position of VisibleObject [used when object is moving on one map instance]. Check if active map region
	 * changed and do all needed updates.
	 * 
	 * @param object
	 * @param newX
	 * @param newY
	 * @param newZ
	 * @param newHeading
	 */
	public void updatePosition(VisibleObject object, float newX, float newY, float newZ, byte newHeading) {
		if (object instanceof Player) {
			Player player = (Player) object;
			if (player.isProtectionActive() && (player.getX() != newX || player.getY() != newY || player.getZ() > newZ + 0.5f)) {
				((Player) object).getController().stopProtectionActiveTask();
			}
		}
		this.updatePosition(object, newX, newY, newZ, newHeading, true);
	}

	/**
	 * @param object
	 * @param newX
	 * @param newY
	 * @param newZ
	 * @param newHeading
	 */
	public void updatePosition(VisibleObject object, float newX, float newY, float newZ, byte newHeading, boolean updateKnownList) {
		// prevent updating object position in despawned state
		if (!object.isSpawned())
			return;

		MapRegion oldRegion = object.getActiveRegion();
		if (oldRegion == null) {
			log.warn(String.format("CHECKPOINT: oldRegion is null, map - %d, object coordinates - %f %f %f", object.getWorldId(), object.getX(),
				object.getY(), object.getZ()));
			return;
		}

		MapRegion newRegion = oldRegion.getParent().getRegion(newX, newY, newZ);
		if (newRegion == null) {
			log.warn(
				String.format("CHECKPOINT: newRegion is null, map - %d, object coordinates - %f %f %f", object.getWorldId(), newX, newY, newZ),
				new Throwable());
			if (object instanceof Creature)
				((Creature) object).getMoveController().abortMove();
			if (object instanceof Player) {
				Player player = (Player) object;
				float x, y, z;
				int worldId;
				byte h = 0;

				if (player.getBindPoint() != null) {
					BindPointPosition bplist = player.getBindPoint();
					worldId = bplist.getMapId();
					x = bplist.getX();
					y = bplist.getY();
					z = bplist.getZ();
					h = bplist.getHeading();
				}
				else {
					LocationData locationData = DataManager.PLAYER_INITIAL_DATA.getSpawnLocation(player.getCommonData().getRace());
					worldId = locationData.getMapId();
					x = locationData.getX();
					y = locationData.getY();
					z = locationData.getZ();
				}
				setPosition(object, worldId, x, y, z, h);
			}
			return;
		}

		object.getPosition().setXYZH(newX, newY, newZ, newHeading);

		if (newRegion != oldRegion) {
			if (object instanceof Creature) {
				oldRegion.revalidateZones((Creature) object);
				newRegion.revalidateZones((Creature) object);
			}
			oldRegion.remove(object);
			newRegion.add(object);
			object.getPosition().setMapRegion(newRegion);
		}

		if (updateKnownList)
			object.updateKnownlist();
	}

	/**
	 * Set position of VisibleObject without spawning [object will be invisible]. If object is spawned it will be
	 * despawned first.
	 * 
	 * @param object
	 * @param mapId
	 * @param x
	 * @param y
	 * @param z
	 * @param heading
	 * @throws NotSetPositionException
	 *           when object has not set position before.
	 */
	public void setPosition(VisibleObject object, int mapId, float x, float y, float z, byte heading) {
		int instanceId = 1;
		if (object.getWorldId() == mapId)
			instanceId = object.getInstanceId();
		this.setPosition(object, mapId, instanceId, x, y, z, heading);
	}

	/**
	 * @param object
	 * @param mapId
	 * @param instance
	 * @param x
	 * @param y
	 * @param z
	 * @param heading
	 */
	public void setPosition(VisibleObject object, int mapId, int instance, float x, float y, float z, byte heading) {
		if (object.isSpawned())
			despawn(object);
		WorldMapInstance instanceMap = getWorldMap(mapId).getWorldMapInstanceById(instance);
		if (instanceMap == null) {
			return;
		}
		WorldPosition newPosition = World.getInstance().createPosition(mapId, x, y, z, heading, instance);
		object.setPosition(newPosition);

		MapRegion region = instanceMap.getRegion(object);
		object.getPosition().setMapRegion(region);
	}

	/**
	 * Creates and return {@link WorldPosition} object, representing position with given parameters.
	 * 
	 * @param mapId
	 * @param x
	 * @param y
	 * @param z
	 * @param heading
	 * @param instanceId
	 * @return WorldPosition
	 */
	public WorldPosition createPosition(int mapId, float x, float y, float z, byte heading, int instanceId) {
		WorldPosition position = new WorldPosition(mapId);
		position.setXYZH(x, y, z, heading);
		position.setMapRegion(getWorldMap(mapId).getWorldMapInstanceById(instanceId).getRegion(x, y, z));
		return position;
	}

	public void preSpawn(VisibleObject object) {
		((Player) object).setState(CreatureState.ACTIVE);
		object.getPosition().setIsSpawned(true);
		object.getActiveRegion().getParent().addObject(object);
		object.getActiveRegion().add(object);
		object.getController().onAfterSpawn();
	}

	/**
	 * Spawn VisibleObject at current position [use setPosition ]. Object will be visible by others and will see other
	 * objects.
	 * 
	 * @param object
	 * @throws AlreadySpawnedException
	 *           when object is already spawned.
	 */
	public void spawn(VisibleObject object) {
		if (object.getPosition().isSpawned())
			throw new AlreadySpawnedException();

		object.getController().onBeforeSpawn();
		object.getPosition().setIsSpawned(true);

		object.getActiveRegion().getParent().addObject(object);
		object.getActiveRegion().add(object);
		object.getController().onAfterSpawn();

		object.updateKnownlist();
	}

	/**
	 * Despawn VisibleObject, object will become invisible and object position will become invalid. All others objects
	 * will be noticed that this object is no longer visible.
	 * 
	 * @throws NullPointerException
	 *           if object is already despawned
	 */
	public void despawn(VisibleObject object) {
		despawn(object, true);
	}

	public void despawn(VisibleObject object, boolean clearKnownlist) {
		MapRegion oldMapRegion = object.getActiveRegion();
		if (object.getActiveRegion() != null) { // can be null if an instance gets deleted?
			if (object.getActiveRegion().getParent() != null)
				object.getActiveRegion().getParent().removeObject(object);
			object.getActiveRegion().remove(object);
		}
		object.getPosition().setIsSpawned(false);
		if (oldMapRegion != null && object instanceof Creature) {
			oldMapRegion.revalidateZones((Creature) object);
		}
		if (clearKnownlist)
			object.clearKnownlist();
	}

	/**
	 * @return
	 */
	public Collection<Player> getAllPlayers() {
		return allPlayers.getAllPlayers();
	}
	
	

	/**
	 * @param visitor
	 */
	public void doOnAllPlayers(Visitor<Player> visitor) {
		allPlayers.doOnAllPlayers(visitor);
	}

	/**
	 * @param visitor
	 */
	public void doOnAllObjects(Visitor<VisibleObject> visitor) {
		try {
			for (ConcurrentHashMap.Entry<Integer, VisibleObject> e : allObjects.entrySet()) {
				VisibleObject object = e.getValue();
				if (object != null) {
					visitor.visit(object);
				}
			}
		}
		catch (Exception ex) {
			log.error("Exception when running visitor on all objects", ex);
		}
	}
	
	public List<Player> getAsmodiansPlayerInside() {
		List<Player> playersInside = new ArrayList<Player>();
		Iterator<Player> players = getAllPlayers().iterator();
		while (players.hasNext()) {
			Player nextPlayer = players.next();
			if (nextPlayer.getRace() == Race.ASMODIANS)
				playersInside.add(nextPlayer);
		}
		return playersInside;
	}

	public List<Player> getElyosPlayerInside() {
		List<Player> playersInside = new ArrayList<Player>();
		Iterator<Player> players = getAllPlayers().iterator();
		while (players.hasNext()) {
			Player nextPlayer = players.next();
			if (nextPlayer.getRace() == Race.ELYOS)
				playersInside.add(nextPlayer);
		}
		return playersInside;
	}

	private static class SingletonHolder {

		protected static final World instance = new World();
	}

}
