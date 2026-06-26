/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 * aion-emu is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either
 * version 3 of the License, or (at your option) any later version.
 *
 * aion-emu is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.WorldConfig;
import org.lightning.digital.game.engines.events.handler.EventHandler;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.engines.instance.handler.InstanceHandler;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.zone.ZoneEngine;
import org.lightning.digital.game.engines.zone.models.RegionZone;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.AionObject;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticDoor;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.league.League;
import org.lightning.digital.game.model.templates.quest.QuestNpc;
import org.lightning.digital.game.model.templates.world.WorldMapTemplate;
import org.lightning.digital.game.model.templates.zone.ZoneClassName;
import org.lightning.digital.game.model.templates.zone.ZoneType;
import org.lightning.digital.game.world.exceptions.DuplicateAionObjectException;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.lightning.digital.game.world.models.InstanceType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * World map instance object.
 * 
 * @author WeRn
 */
public abstract class WorldMapInstance {

	private static final Logger log = LoggerFactory.getLogger(WorldMapInstance.class);
	/**
	 * Size of region
	 */
	public static final int regionSize = WorldConfig.WORLD_REGION_SIZE;

	private final WorldMap worldMap;
	private int instanceId;
	private InstanceType instanceType = InstanceType.NORMAL;
	/**
	 * Map of active regions.
	 */
	protected final Map<Integer, MapRegion> regions = new HashMap<>();
	/**
	 * All objects spawned in this world map instance
	 */
	private final Map<Integer, VisibleObject> worldMapObjects = new ConcurrentHashMap<>();
	/**
	 * All players spawned in this world map instance
	 */
	private final ConcurrentHashMap<Integer, Player> worldMapPlayers = new ConcurrentHashMap<>();
	private final Set<Integer> registeredObjects = Collections.newSetFromMap(new ConcurrentHashMap<>());

	private Future<?> emptyInstanceTask = null;

	private final Set<Integer> questIds = new HashSet<>();
	
	private Map<ZoneName, ZoneInstance> zones = new HashMap<>();

	private Player registeredPlayer;
	private PlayerGroup registeredGroup;
	private PlayerAlliance registredAlliance;
	private League registredLeague;

	private float[] startPos;
	private int playerSize;
	
	private boolean isDestroyed = false;
	
	private InstanceHandler instanceHandler;
	private EventHandler eventHandler;
	private int eventID = 0;
	private final List<Npc> flagObjects = new ArrayList<>();

	public WorldMapInstance(WorldMap worldMap, int instanceId) {
		this.worldMap = worldMap;
		this.instanceId = instanceId;
		this.zones = ZoneEngine.getInstance().getZoneInstancesByWorldId(worldMap.getMapId());
		initMapRegions();
	}

	public int getMapId() {
		return getWorldMap().getMapId();
	}

	public WorldMap getWorldMap() {
		return worldMap;
	}

	public WorldMapTemplate getTemplate() {
		return worldMap.getTemplate();
	}

	public MapRegion getRegion(VisibleObject object) {
		return getRegion(object.getX(), object.getY(), object.getZ());
	}

	/**
	 * Returns MapRegion that contains given x,y coordinates. If the region doesn't
	 * exist, it's created.
	 * 
	 * @param x
	 * @param y
	 * @return a MapRegion
	 */
	public abstract MapRegion getRegion(float x, float y, float z);

	/**
	 * Create new MapRegion and add link to neighbours.
	 * 
	 * @param regionId
	 * @return newly created map region
	 */
	protected abstract MapRegion createMapRegion(int regionId);

	protected abstract void initMapRegions();

	public abstract boolean isPersonal();

	public abstract int getOwnerId();

	public World getWorld() {
		return getWorldMap().getWorld();
	}

	public void addObject(VisibleObject object) {
		if (worldMapObjects.put(object.getObjectId(), object) != null) {
			throw new DuplicateAionObjectException("Object with templateId "
					+ String.valueOf(object.getObjectTemplate().getTemplateId()) + " already spawned in the instance "
					+ String.valueOf(this.getMapId()) + " " + String.valueOf(this.getInstanceId()));
		}
		if (object instanceof Npc) {
			if (((Npc) object).getObjectTemplate().getAi().equalsIgnoreCase("flag")) {
				flagObjects.add((Npc) object);
			}
			int npcId = ((Npc) object).getNpcId();
			QuestNpc data = QuestEngine.getInstance().getQuestNpc(npcId);
			if (data != null) {
				HashSet<Integer> questsToCheck = data.getNotCheckedQuestIds();
				if (!questsToCheck.isEmpty()) {
					for (int id : questsToCheck) {
						QuestEngine.getInstance().onNotifyNpcSpawned(id, npcId);
					}
					data.setWasSpawned(true);
				}
				for (int id : data.getOnQuestStart()) {
					if (!questIds.contains(id))
						questIds.add(id);
				}
			}
		}
		if (object instanceof Player) {
			if (getWorldMap().isPossibleFly())
				((Player) object).setInsideZoneType(ZoneType.FLY);
			worldMapPlayers.put(object.getObjectId(), (Player) object);
		}
	}

	/**
	 * @param object
	 */
	public void removeObject(AionObject object) {
		worldMapObjects.remove(object.getObjectId());
		if (object instanceof Player) {
			if (getWorldMap().isPossibleFly())
				((Player) object).unsetInsideZoneType(ZoneType.FLY);
			worldMapPlayers.remove(object.getObjectId());
		}
		if (object instanceof Npc) {
			if (((Npc) object).getObjectTemplate().getAi().equalsIgnoreCase("flag")) {
				flagObjects.remove((Npc) object);
			}
		}
	}

	/**
	 * @param npcId
	 * @return npc
	 */
	public Npc getNpc(int npcId) {
		for (Iterator<VisibleObject> iter = objectIterator(); iter.hasNext();) {
			VisibleObject obj = iter.next();
			if (obj instanceof Npc) {
				Npc npc = (Npc) obj;
				if (npc.getNpcId() == npcId) {
					return npc;
				}
			}
		}
		return null;
	}

	public List<Player> getPlayersInside() {
		List<Player> playersInside = new ArrayList<Player>();
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			playersInside.add(players.next());
		}
		return playersInside;
	}

	public List<PlayerGroup> getGroupsInside() {
		List<PlayerGroup> groupsInside = new ArrayList<PlayerGroup>();
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player p = players.next();
			if (p.isInGroup2() && !groupsInside.contains(p.getPlayerGroup2()))
				groupsInside.add(p.getPlayerGroup2());
		}
		return groupsInside;
	}

	public List<PlayerAlliance> getAllianceInside() {
		List<PlayerAlliance> groupsInside = new ArrayList<PlayerAlliance>();
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player p = players.next();
			if (p.isInAlliance2() && !groupsInside.contains(p.getPlayerAlliance2()))
				groupsInside.add(p.getPlayerAlliance2());
		}
		return groupsInside;
	}

	public PlayerGroup getPlayerGroup(int groupId) {
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player p = players.next();
			if (p.isInGroup2() && p.getPlayerGroup2().getObjectId() == groupId)
				return p.getPlayerGroup2();
		}
		return null;
	}

	public PlayerAlliance getPlayerAlliance(int allianceId) {
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player p = players.next();
			if (p.isInAlliance2() && p.getPlayerAllianceGroup2().getObjectId() == allianceId)
				return p.getPlayerAllianceGroup2().getAlliance();
		}
		return null;
	}

	public List<Npc> getNpcs(int npcId) {
		List<Npc> npcs = new ArrayList<Npc>();
		for (Iterator<VisibleObject> iter = objectIterator(); iter.hasNext();) {
			VisibleObject obj = iter.next();
			if (obj instanceof Npc) {
				Npc npc = (Npc) obj;
				if (npc.getNpcId() == npcId) {
					npcs.add(npc);
				}
			}
		}
		return npcs;
	}

	public List<Npc> getNpcs() {
		List<Npc> npcs = new ArrayList<Npc>();
		for (Iterator<VisibleObject> iter = objectIterator(); iter.hasNext();) {
			VisibleObject obj = iter.next();
			if (obj instanceof Npc) {
				npcs.add((Npc) obj);
			}
		}
		return npcs;
	}

	public Map<Integer, StaticDoor> getDoors() {
		Map<Integer, StaticDoor> doors = new HashMap<Integer, StaticDoor>();
		for (Iterator<VisibleObject> iter = objectIterator(); iter.hasNext();) {
			VisibleObject obj = iter.next();
			if (obj instanceof StaticDoor) {
				StaticDoor door = (StaticDoor) obj;
				doors.put(door.getSpawn().getStaticId(), door);
			}
		}
		return doors;
	}

	/**
	 * @return the instanceIndex
	 */
	public int getInstanceId() {
		return instanceId;
	}

	public final boolean isBeginnerInstance() {
		if (getWorldMap() == null)
			return false;

		if (getWorldMap().getTemplate().isInstance()) {
			// TODO: check Karamatis and Ataxiar for exception in FastTrack ?
			// return parent.getTemplate().getBeginnerTwinCount() > 0;
			return false;
		}

		int twinCount = getWorldMap().getTemplate().getTwinCount();
		if (twinCount == 0)
			twinCount = 1;
		return getInstanceId() > twinCount;
	}

	/**
	 * Check player is in instance
	 */
	public boolean isInInstance(int objId) {
		return worldMapPlayers.containsKey(objId);
	}

	public Iterator<VisibleObject> objectIterator() {
		return worldMapObjects.values().iterator();
	}

	public Iterator<Player> playerIterator() {
		return worldMapPlayers.values().iterator();
	}

	public void registerPlayer(Player player) {
		registeredPlayer = player;
		register(player.getObjectId());
		this.playerSize = 1;
	}

	public void registerGroup(PlayerGroup group, int playerSize) {
		registeredGroup = group;
		register(group.getTeamId());
		this.playerSize = playerSize;
	}

	public void registerAlliance(PlayerAlliance alliance, int playerSize) {
		registredAlliance = alliance;
		register(alliance.getObjectId());
		this.playerSize = playerSize;
	}

	public void registerLeague(League league, int playerSize) {
		registredLeague = league;
		register(league.getObjectId());
		this.playerSize = playerSize;
	}

	public Player getRegisteredPlayer() {
		return registeredPlayer;
	}

	public PlayerGroup getRegisteredGroup() {
		return registeredGroup;
	}

	public PlayerAlliance getRegistredAlliance() {
		return registredAlliance;
	}

	public League getRegistredLeague() {
		return registredLeague;
	}

	public void register(int objectId) {
		registeredObjects.add(objectId);
	}

	public Set<Integer> getRegister() {
		return registeredObjects;
	}

	/**
	 * @param objectId
	 * @return
	 */
	public boolean isRegistered(int objectId) {
		return registeredObjects.contains(objectId);
	}

	/**
	 * @return the emptyInstanceTask
	 */
	public Future<?> getEmptyInstanceTask() {
		return emptyInstanceTask;
	}

	/**
	 * @param emptyInstanceTask the emptyInstanceTask to set
	 */
	public void setEmptyInstanceTask(Future<?> emptyInstanceTask) {
		this.emptyInstanceTask = emptyInstanceTask;
	}

	public int playersCount() {
		return worldMapPlayers.size();
	}

	public Set<Integer> getQuestIds() {
		return questIds;
	}

	public final InstanceHandler getInstanceHandler() {
		return instanceHandler;
	}

	public final void setInstanceHandler(InstanceHandler instanceHandler) {
		this.instanceHandler = instanceHandler;
	}

	public void setStartPos(float instanceStartPosX, float instanceStartPosY, float instanceStartPosZ) {
		this.startPos = new float[] { instanceStartPosX, instanceStartPosY, instanceStartPosZ };
	}

	public float[] getStartPos() {
		return startPos;
	}

	public Player getPlayer(Integer object) {
		for (Player player : worldMapPlayers.values()) {
			if (object.equals(player.getObjectId())) {
				return player;
			}
		}
		return null;
	}

	/**
	 * @param visitor
	 */
	public void doOnAllPlayers(Visitor<Player> visitor) {
		try {
			for (Player player : worldMapPlayers.values())
				if (player != null) {
					visitor.visit(player);
				}
		} catch (Exception ex) {
			log.error("Exception when running visitor on all players" + ex);
		}
	}

	protected ZoneInstance[] filterZones(int mapId, int regionId, float startX, float startY, float minZ, float maxZ) {
		List<ZoneInstance> regionZones = new ArrayList<ZoneInstance>();
		RegionZone regionZone = new RegionZone(startX, startY, minZ, maxZ);

		for (ZoneInstance zoneInstance : zones.values()) {
			if (zoneInstance.getAreaTemplate().intersectsRectangle(regionZone))
				regionZones.add(zoneInstance);
			else if (zoneInstance.getZoneTemplate().getZoneType() == ZoneClassName.DUMMY) {
				log.error("Region " + regionId + " should intersect with whole map zone!!! (map=" + mapId + ")");
			}
		}
		return regionZones.toArray(new ZoneInstance[regionZones.size()]);
	}

	/**
	 * @param player
	 * @param zoneName
	 * @return
	 */
	public boolean isInsideZone(VisibleObject object, ZoneName zoneName) {
		ZoneInstance zoneTemplate = zones.get(zoneName);
		if (zoneTemplate == null)
			return false;
		return isInsideZone(object.getPosition(), zoneName);
	}

	/**
	 * @param pos
	 * @param zone
	 * @return
	 */
	public boolean isInsideZone(WorldPosition pos, ZoneName zoneName) {
		MapRegion mapRegion = this.getRegion(pos.getX(), pos.getY(), pos.getZ());
		return mapRegion.isInsideZone(zoneName, pos.getX(), pos.getY(), pos.getZ());
	}

	public int getPlayerMaxSize() {
		return playerSize;
	}

	public InstanceType getInstanceType() {
		return instanceType;
	}

	public void setInstanceType(InstanceType type) {
		this.instanceType = type;
	}

	public boolean isTVTInstance() {
		return instanceType == InstanceType.TVT;
	}

	public boolean isFFAInstance() {
		return instanceType == InstanceType.FFA;
	}

	public boolean isPVPInstance() {
		return instanceType == InstanceType.PVP;
	}

	public boolean isLegionWarInstance() {
		return instanceType == InstanceType.LEGION_WAR;
	}

	public boolean isPeaceInstance() {
		return instanceType == InstanceType.PEACE;
	}

	public void setDestroyed() {
		this.isDestroyed = true;
	}

	public boolean isDestroyed() {
		return this.isDestroyed;
	}

	public List<Player> getAsmoPlayersInside() {
		List<Player> playersInside = new ArrayList<Player>();
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player nextPlayer = players.next();
			if (nextPlayer.getRace() == Race.ASMODIANS)
				playersInside.add(nextPlayer);
		}
		return playersInside;
	}

	public List<Player> getElyPlayersInside() {
		List<Player> playersInside = new ArrayList<Player>();
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player nextPlayer = players.next();
			if (nextPlayer.getRace() == Race.ELYOS)
				playersInside.add(nextPlayer);
		}
		return playersInside;
	}
	
	public List<Player> getGreenTeamPlayersInside() {
		List<Player> playersInside = new ArrayList<Player>();
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player nextPlayer = players.next();
			if (nextPlayer.getEventSettings().getEventTeam() == EventTeam.GREEN)
				playersInside.add(nextPlayer);
		}
		return playersInside;
	}
	
	public List<Player> getBlueTeamPlayersInside() {
		List<Player> playersInside = new ArrayList<Player>();
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player nextPlayer = players.next();
			if (nextPlayer.getEventSettings().getEventTeam() == EventTeam.BLUE)
				playersInside.add(nextPlayer);
		}
		return playersInside;
	}
	
	public List<Player> getReedTeamPlayersInside() {
		List<Player> playersInside = new ArrayList<Player>();
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player nextPlayer = players.next();
			if (nextPlayer.getEventSettings().getEventTeam() == EventTeam.RED)
				playersInside.add(nextPlayer);
		}
		return playersInside;
	}
	
	public List<Player> getYellowTeamPlayersInside() {
		List<Player> playersInside = new ArrayList<Player>();
		Iterator<Player> players = playerIterator();
		while (players.hasNext()) {
			Player nextPlayer = players.next();
			if (nextPlayer.getEventSettings().getEventTeam() == EventTeam.YELLOW)
				playersInside.add(nextPlayer);
		}
		return playersInside;
	}

	public EventHandler getEventHandler() {
		return eventHandler;
	}

	public void setEventHandler(EventHandler eventHandler) {
		this.eventHandler = eventHandler;
	}

	public int getEventID() {
		return eventID;
	}

	public void setEventID(int eventID) {
		this.eventID = eventID;
	}
	
	public List<Npc> getFlagObjects() {
		return flagObjects;
	}

}

