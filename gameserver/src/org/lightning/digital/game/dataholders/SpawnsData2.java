/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.dataholders;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.xml.XMLConstants;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.apache.commons.lang3.StringUtils;
import org.lightning.digital.game.engines.spawn.models.SpawnHandlerType;
import org.lightning.digital.game.model.gameobjects.Gatherable;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.templates.spawns.Spawn;
import org.lightning.digital.game.model.templates.spawns.SpawnGroup2;
import org.lightning.digital.game.model.templates.spawns.SpawnMap;
import org.lightning.digital.game.model.templates.spawns.SpawnSearchResult;
import org.lightning.digital.game.model.templates.spawns.SpawnSpotTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.model.templates.spawns.assaults.AssaultSpawn;
import org.lightning.digital.game.model.templates.spawns.assaults.AssaultWave;
import org.lightning.digital.game.model.templates.spawns.basespawns.BaseSpawn;
import org.lightning.digital.game.model.templates.spawns.mercenaries.MercenaryRace;
import org.lightning.digital.game.model.templates.spawns.mercenaries.MercenarySpawn;
import org.lightning.digital.game.model.templates.spawns.mercenaries.MercenaryZone;
import org.lightning.digital.game.model.templates.spawns.riftspawns.RiftSpawn;
import org.lightning.digital.game.model.templates.spawns.siegespawns.SiegeSpawn;
import org.lightning.digital.game.model.templates.spawns.vortexspawns.VortexSpawn;
import org.lightning.digital.game.model.templates.world.WorldMapTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author xTz
 * @modified Rolandas
 */
@XmlRootElement(name = "spawns")
@XmlType(namespace = "", name = "SpawnsData2")
@XmlAccessorType(XmlAccessType.NONE)
public class SpawnsData2 {

	private static final Logger log = LoggerFactory.getLogger(SpawnsData2.class);
	
	@XmlElement(name = "spawn_map", type = SpawnMap.class)
	protected List<SpawnMap> templates;
	
	@XmlTransient
	private Map<Integer, Map<Integer, SimpleEntry<SpawnGroup2, Spawn>>> allSpawnMaps = new HashMap<>();
	
	@XmlTransient
	private Map<Integer, List<SpawnGroup2>> baseSpawnMaps = new HashMap<>();
	
	@XmlTransient
	private Map<Integer, List<SpawnGroup2>> riftSpawnMaps = new HashMap<>();
	
	@XmlTransient
	private Map<Integer, List<SpawnGroup2>> siegeSpawnMaps = new HashMap<>();
	
	@XmlTransient
	private Map<Integer, List<SpawnGroup2>> vortexSpawnMaps = new HashMap<>();
	
	@XmlTransient
	private Map<Integer, MercenarySpawn> mercenarySpawns = new HashMap<>();
	
	@XmlTransient
	private Map<Integer, AssaultSpawn> assaultSpawns = new HashMap<>();
	
	@XmlTransient
	private Map<Integer, Spawn> customs = new HashMap<>();

	/**
	 * @param u
	 * @param parent
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void afterUnmarshal(Unmarshaller u, Object parent) {
		if (templates != null) {
			for (SpawnMap spawnMap : templates) {
				int mapId = spawnMap.getMapId();

				if (!allSpawnMaps.containsKey(mapId)) {
					allSpawnMaps.put(mapId, new HashMap<>());
				}

				for (Spawn spawn : spawnMap.getSpawns()) {
					if (spawn.isCustom()) {
						if (allSpawnMaps.get(mapId).containsKey(spawn.getNpcId()))
							allSpawnMaps.get(mapId).remove(spawn.getNpcId());
						customs.put(spawn.getNpcId(), spawn);
					}
					else if (customs.containsKey(spawn.getNpcId()))
						continue;
					allSpawnMaps.get(mapId).put(spawn.getNpcId(), new SimpleEntry(new SpawnGroup2(mapId, spawn), spawn));
				}

				for (BaseSpawn BaseSpawn : spawnMap.getBaseSpawns()) {
					int baseId = BaseSpawn.getId();
					if (!baseSpawnMaps.containsKey(baseId)) {
						baseSpawnMaps.put(baseId, new ArrayList<SpawnGroup2>());
					}
					for (BaseSpawn.SimpleRaceTemplate simpleRace : BaseSpawn.getBaseRaceTemplates()) {
						for (Spawn spawn : simpleRace.getSpawns()) {
							if (spawn.isCustom()) {
								if (allSpawnMaps.get(mapId).containsKey(spawn.getNpcId()))
									allSpawnMaps.get(mapId).remove(spawn.getNpcId());
								customs.put(spawn.getNpcId(), spawn);
							}
							else if (customs.containsKey(spawn.getNpcId()))
								continue;
							SpawnGroup2 spawnGroup = new SpawnGroup2(mapId, spawn, baseId, simpleRace.getBaseRace());
							baseSpawnMaps.get(baseId).add(spawnGroup);
						}
					}
				}

				for (RiftSpawn rift : spawnMap.getRiftSpawns()) {
					int id = rift.getId();
					if (!riftSpawnMaps.containsKey(id)) {
						riftSpawnMaps.put(id, new ArrayList<SpawnGroup2>());
					}
					for (Spawn spawn : rift.getSpawns()) {
						if (spawn.isCustom()) {
							if (allSpawnMaps.get(mapId).containsKey(spawn.getNpcId())) {
								allSpawnMaps.get(mapId).remove(spawn.getNpcId());
							}
							customs.put(spawn.getNpcId(), spawn);
						}
						else if (customs.containsKey(spawn.getNpcId()))
							continue;
						SpawnGroup2 spawnGroup = new SpawnGroup2(mapId, spawn, id);
						riftSpawnMaps.get(id).add(spawnGroup);
					}
				}

				for (SiegeSpawn SiegeSpawn : spawnMap.getSiegeSpawns()) {
					int siegeId = SiegeSpawn.getSiegeId();
					if (!siegeSpawnMaps.containsKey(siegeId)) {
						siegeSpawnMaps.put(siegeId, new ArrayList<SpawnGroup2>());
					}
					for (SiegeSpawn.SiegeRaceTemplate race : SiegeSpawn.getSiegeRaceTemplates()) {
						for (SiegeSpawn.SiegeRaceTemplate.SiegeModTemplate mod : race.getSiegeModTemplates()) {
							if (mod == null || mod.getSpawns() == null) {
								continue;
							}
							for (Spawn spawn : mod.getSpawns()) {
								if (spawn.isCustom()) {
									if (allSpawnMaps.get(mapId).containsKey(spawn.getNpcId()))
										allSpawnMaps.get(mapId).remove(spawn.getNpcId());
									customs.put(spawn.getNpcId(), spawn);
								}
								else if (customs.containsKey(spawn.getNpcId()))
									continue;
								SpawnGroup2 spawnGroup = new SpawnGroup2(mapId, spawn, siegeId, race.getSiegeRace(), mod.getSiegeModType());
								siegeSpawnMaps.get(siegeId).add(spawnGroup);
							}
						}
					}
				}

				for (VortexSpawn VortexSpawn : spawnMap.getVortexSpawns()) {
					int id = VortexSpawn.getId();
					if (!vortexSpawnMaps.containsKey(id)) {
						vortexSpawnMaps.put(id, new ArrayList<SpawnGroup2>());
					}
					for (VortexSpawn.VortexStateTemplate type : VortexSpawn.getSiegeModTemplates()) {
						if (type == null || type.getSpawns() == null) {
							continue;
						}
						for (Spawn spawn : type.getSpawns()) {
							if (spawn.isCustom()) {
								if (allSpawnMaps.get(mapId).containsKey(spawn.getNpcId())) {
									allSpawnMaps.get(mapId).remove(spawn.getNpcId());
								}
								customs.put(spawn.getNpcId(), spawn);
							}
							else if (customs.containsKey(spawn.getNpcId()))
								continue;
							SpawnGroup2 spawnGroup = new SpawnGroup2(mapId, spawn, id, type.getStateType());
							vortexSpawnMaps.get(id).add(spawnGroup);
						}
					}
				}

				for (MercenarySpawn mercenarySpawn : spawnMap.getMercenarySpawns()) {
					int id = mercenarySpawn.getSiegeId();
					mercenarySpawns.put(id, mercenarySpawn);
					for(MercenaryRace mrace : mercenarySpawn.getMercenaryRaces()) {
						for(MercenaryZone mzone : mrace.getMercenaryZones()) {
							mzone.setWorldId(spawnMap.getMapId());
							mzone.setSiegeId(mercenarySpawn.getSiegeId());
						}
						
					}
				}
				
				for (AssaultSpawn assaultSpawn : spawnMap.getAssaultSpawns()) {
					int id = assaultSpawn.getSiegeId();
					assaultSpawns.put(id, assaultSpawn);
					for (AssaultWave awave : assaultSpawn.getAssaultWaves()) {
						awave.setWorldId(spawnMap.getMapId());
						awave.setSiegeId(assaultSpawn.getSiegeId());
					}
				}
				customs.clear();
			}
		}
	}

	public void clearTemplates() {
		if (templates != null) {
			templates.clear();
			templates = null;
		}
	}

	public List<SpawnGroup2> getSpawnsByWorldId(int worldId) {
		if (!allSpawnMaps.containsKey(worldId))
			return Collections.emptyList();
		return allSpawnMaps.get(worldId).values().stream().map(v -> v.getKey()).collect(Collectors.toList()); //flatten(extractIterator(allSpawnMaps.get(worldId).values(), on(SimpleEntry.class).getKey()));
	}

	public Spawn getSpawnsForNpc(int worldId, int npcId) {
		if (!allSpawnMaps.containsKey(worldId) || !allSpawnMaps.get(worldId).containsKey(npcId))
			return null;
		return allSpawnMaps.get(worldId).get(npcId).getValue();
	}

	public List<SpawnGroup2> getBaseSpawnsByLocId(int id) {
		return baseSpawnMaps.get(id);
	}

	public List<SpawnGroup2> getRiftSpawnsByLocId(int id) {
		return riftSpawnMaps.get(id);
	}

	public List<SpawnGroup2> getSiegeSpawnsByLocId(int siegeId) {
		return siegeSpawnMaps.get(siegeId);
	}

	public List<SpawnGroup2> getVortexSpawnsByLocId(int id) {
		return vortexSpawnMaps.get(id);
	}
	
	public MercenarySpawn getMercenarySpawnBySiegeId(int id) {
		return mercenarySpawns.get(id);
	}
	
	public AssaultSpawn getAssaultSpawnBySiegeId(int id) {
		return assaultSpawns.get(id);
	}

	public synchronized boolean saveSpawn(Player admin, VisibleObject visibleObject, boolean delete) throws IOException {
		SpawnTemplate spawn = visibleObject.getSpawn();
		Spawn oldGroup = DataManager.SPAWNS_DATA2.getSpawnsForNpc(visibleObject.getWorldId(), spawn.getNpcId());

		File xml = new File("./data/static_data/spawns/" + getRelativePath(visibleObject));
		SpawnsData2 data = null;
		SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
		Schema schema = null;
		JAXBContext jc = null;
		boolean addGroup = false;

		try {
			schema = sf.newSchema(new File("./data/static_data/spawns/spawns.xsd"));
			jc = JAXBContext.newInstance(SpawnsData2.class);
		}
		catch (Exception e) {
			// ignore, if schemas are wrong then we even could not call the command;
		}

		if (xml.exists()) {
			try (FileInputStream fin = new FileInputStream(xml)) {
				Unmarshaller unmarshaller = jc.createUnmarshaller();
				unmarshaller.setSchema(schema);
				data = (SpawnsData2) unmarshaller.unmarshal(fin);
			}
			catch (Exception e) {
				log.error(e.getMessage());
				PacketSendUtility.sendMessage(admin, "Could not load old XML file!");
				return false;
			}
		}

		if (oldGroup == null || oldGroup.isCustom()) {
			if (data == null)
				data = new SpawnsData2();

			oldGroup = data.getSpawnsForNpc(visibleObject.getWorldId(), spawn.getNpcId());
			if (oldGroup == null) {
				oldGroup = new Spawn(spawn.getNpcId(), spawn.getRespawnTime(), spawn.getHandlerType());
				addGroup = true;
			}
		}
		else {
			if (data == null)
				data = DataManager.SPAWNS_DATA2;
			// only remove from memory, will be added back later
			allSpawnMaps.get(visibleObject.getWorldId()).remove(spawn.getNpcId());
			addGroup = true;
		}

		SpawnSpotTemplate spot = new SpawnSpotTemplate(visibleObject.getX(), visibleObject.getY(), visibleObject.getZ(),
			visibleObject.getHeading(), visibleObject.getSpawn().getRandomWalk(), visibleObject.getSpawn().getWalkerId(), visibleObject
				.getSpawn().getWalkerIndex());
		boolean changeX = visibleObject.getX() != spawn.getX();
		boolean changeY = visibleObject.getY() != spawn.getY();
		boolean changeZ = visibleObject.getZ() != spawn.getZ();
		boolean changeH = visibleObject.getHeading() != spawn.getHeading();
		if (changeH && visibleObject instanceof Npc) {
			Npc npc = (Npc) visibleObject;
			if (!npc.isAtSpawnLocation() || !npc.isInState(CreatureState.NPC_IDLE) || changeX || changeY || changeZ) {
				// if H changed, XSD validation fails, because it may be negative; thus, reset it back
				visibleObject.setXYZH(null, null, null, spawn.getHeading());
				changeH = false;
			}
		}

		SpawnSpotTemplate oldSpot = null;
		for (SpawnSpotTemplate s : oldGroup.getSpawnSpotTemplates()) {
			if (s.getX() == spot.getX() && s.getY() == spot.getY() && s.getZ() == spot.getZ() && s.getHeading() == spot.getHeading()) {
				if (delete || !StringUtils.equals(s.getWalkerId(), spot.getWalkerId())) {
					oldSpot = s;
					break;
				}
				else
					return false; // nothing to change
			}
			else if (changeX && s.getY() == spot.getY() && s.getZ() == spot.getZ() && s.getHeading() == spot.getHeading() || changeY
				&& s.getX() == spot.getX() && s.getZ() == spot.getZ() && s.getHeading() == spot.getHeading() || changeZ && s.getX() == spot.getX()
				&& s.getY() == spot.getY() && s.getHeading() == spot.getHeading() || changeH && s.getX() == spot.getX() && s.getY() == spot.getY()
				&& s.getZ() == spot.getZ()) {
				oldSpot = s;
				break;
			}
		}

		if (oldSpot != null)
			oldGroup.getSpawnSpotTemplates().remove(oldSpot);
		if (!delete)
			oldGroup.addSpawnSpot(spot);
		oldGroup.setCustom(true);

		SpawnMap map = null;
		if (data.templates == null) {
			data.templates = new ArrayList<SpawnMap>();
			map = new SpawnMap(spawn.getWorldId());
			data.templates.add(map);
		}
		else {
			map = data.templates.get(0);
		}

		if (addGroup)
			map.addSpawns(oldGroup);

		xml.getParentFile().mkdir();
		try (FileOutputStream fos = new FileOutputStream(xml)) {
			Marshaller marshaller = jc.createMarshaller();
			marshaller.setSchema(schema);
			marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
			marshaller.marshal(data, fos);
			DataManager.SPAWNS_DATA2.templates = data.templates;
			DataManager.SPAWNS_DATA2.afterUnmarshal(null, null);
			DataManager.SPAWNS_DATA2.clearTemplates();
			data.clearTemplates();
		}
		catch (Exception e) {
			log.error(e.getMessage());
			PacketSendUtility.sendMessage(admin, "Could not save XML file!");
			return false;
		}
		return true;
	}

	private static String getRelativePath(VisibleObject visibleObject) {
		String path;
		WorldMap map = World.getInstance().getWorldMap(visibleObject.getWorldId());
		if (visibleObject.getSpawn().getHandlerType() == SpawnHandlerType.RIFT)
			path = "Rifts";
		else if (visibleObject instanceof Gatherable)
			path = "Gather";
		else if (map.isInstanceType())
			path = "Instances";
		else
			path = "Npcs";
		return path + "/New/" + visibleObject.getWorldId() + "_" + map.getName().replace(' ', '_') + ".xml";
	}

	public int size() {
		return allSpawnMaps.size();
	}

	/**
	 * @param worldId
	 *          Optional. If provided, searches in this world first
	 * @param npcId
	 * @return template for the spot
	 */
	public SpawnSearchResult getFirstSpawnByNpcId(int worldId, int npcId) {
		Spawn spawns = getSpawnsForNpc(worldId, npcId);

		if (spawns == null) {
			for (WorldMapTemplate template : DataManager.WORLD_MAPS_DATA) {
				if (template.getMapId() == worldId)
					continue;
				spawns = getSpawnsForNpc(template.getMapId(), npcId);
				if (spawns != null) {
					worldId = template.getMapId();
					break;
				}
			}
			if (spawns == null)
				return null;
		}
		return new SpawnSearchResult(worldId, spawns.getSpawnSpotTemplates().get(0));
	}

	/**
	 * Used by Event Service to add additional spawns
	 * 
	 * @param spawnMap
	 *          templates to add
	 */
	public void addNewSpawnMap(SpawnMap spawnMap) {
		if (templates == null)
			templates = new ArrayList<SpawnMap>();
		templates.add(spawnMap);
	}

	@SuppressWarnings("unlikely-arg-type")
	public void removeEventSpawnObjects(List<VisibleObject> objects) {
		for (VisibleObject visObj : objects) {
			if (!allSpawnMaps.containsKey(visObj.getWorldId()))
				continue;
			SimpleEntry<SpawnGroup2, Spawn> entry = allSpawnMaps.get(visObj.getWorldId()).get(visObj.getObjectTemplate().getTemplateId());
			if (!entry.getValue().isEventSpawn())
				continue;
			if (entry.getValue().getEventTemplate().equals(visObj.getSpawn().getEventTemplate()))
				allSpawnMaps.get(visObj.getWorldId()).remove(entry);
		}
	}

	public List<SpawnMap> getTemplates() {
		return templates;
	}

}