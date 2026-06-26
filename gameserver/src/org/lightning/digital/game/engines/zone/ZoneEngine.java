/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.engines.zone;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CountDownLatch;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.configs.main.GeoDataConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.ZoneData;
import org.lightning.digital.game.engines.ZonesListener;
import org.lightning.digital.game.engines.zone.handler.GeneralZoneHandler;
import org.lightning.digital.game.engines.zone.handler.MaterialZoneHandler;
import org.lightning.digital.game.engines.zone.handler.ZoneHandler;
import org.lightning.digital.game.engines.zone.handler.ZoneNameAnnotation;
import org.lightning.digital.game.engines.zone.models.FlyZoneInstance;
import org.lightning.digital.game.engines.zone.models.InvasionZoneInstance;
import org.lightning.digital.game.engines.zone.models.PvPZoneInstance;
import org.lightning.digital.game.engines.zone.models.SiegeZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.geometry.Area;
import org.lightning.digital.game.model.geometry.CylinderArea;
import org.lightning.digital.game.model.geometry.PolyArea;
import org.lightning.digital.game.model.geometry.SemisphereArea;
import org.lightning.digital.game.model.geometry.SphereArea;
import org.lightning.digital.game.model.siege.SiegeLocation;
import org.lightning.digital.game.model.siege.SiegeShield;
import org.lightning.digital.game.model.templates.materials.MaterialTemplate;
import org.lightning.digital.game.model.templates.world.WorldMapTemplate;
import org.lightning.digital.game.model.templates.zone.MaterialZoneTemplate;
import org.lightning.digital.game.model.templates.zone.WorldZoneTemplate;
import org.lightning.digital.game.model.templates.zone.ZoneInfo;
import org.lightning.digital.game.model.templates.zone.ZoneTemplate;
import org.lightning.digital.game.model.vortex.VortexLocation;
import org.lightning.digital.game.services.ShieldService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.geo.scene.Spatial;
import com.aionemu.commons.news.GameEngine;

import javolution.util.FastMap;

/**
 * @author ATracer modified by antness
 */
public final class ZoneEngine implements GameEngine {

	private static final Logger log = LoggerFactory.getLogger(ZoneEngine.class);
	private Map<Integer, List<ZoneInfo>> zoneByMapIdMap;
	private final Map<ZoneName, Class<? extends ZoneHandler>> handlers = new HashMap<ZoneName, Class<? extends ZoneHandler>>();
	private final FastMap<ZoneName, ZoneHandler> collidableHandlers = new FastMap<ZoneName, ZoneHandler>();
	public static final ZoneHandler DUMMY_ZONE_HANDLER = new GeneralZoneHandler();
	
	@Override
	public void load(CountDownLatch progressLatch) {
		try {
			this.zoneByMapIdMap = DataManager.ZONE_DATA.getZones();
			ZonesListener handler = new ZonesListener();
			for (Entry<ZoneName, Class<? extends ZoneHandler>> i : handler.getZoneHandlers().entrySet()) {
				handlers.put(i.getKey(), i.getValue());
			}
	    } 
	    catch (Exception e) {
	        throw new GameServerError("Can't initialize event handlers.", e);
	    } 
	    finally {
	        if (progressLatch != null)
	            progressLatch.countDown();
	    }
	}

	@Override
	public void shutdown() {
		log.info("Zone engine shutdown started");
		handlers.clear();
		log.info("Zone engine shutdown complete");
	}

	public ZoneHandler getNewZoneHandler(ZoneName zoneName) {
		ZoneHandler zoneHandler = collidableHandlers.get(zoneName);
		if (zoneHandler != null)
			return zoneHandler;
		Class<? extends ZoneHandler> zoneClass = handlers.get(zoneName);
		if (zoneClass != null) {
			try {
				zoneHandler = zoneClass.newInstance();
			}
			catch (IllegalAccessException ex) {
				log.warn("Can't instantiate zone handler " + zoneName, ex);
			}
			catch (Exception ex) {
				log.warn("Can't instantiate zone handler " + zoneName, ex);
			}
		}
		if (zoneHandler == null) {
			zoneHandler = DUMMY_ZONE_HANDLER;
		}
		return zoneHandler;
	}

	/**
	 * @param handler
	 */
	public final void addZoneHandlerClass(Class<? extends ZoneHandler> handler) {
		ZoneNameAnnotation idAnnotation = handler.getAnnotation(ZoneNameAnnotation.class);
		if (idAnnotation != null) {
			String[] zoneNames = idAnnotation.value().split(" ");
			for (String zoneNameString : zoneNames) {
				try {
					ZoneName zoneName = ZoneName.get(zoneNameString.trim());
					if (zoneName == ZoneName.get("NONE"))
						throw new RuntimeException();
					handlers.put(zoneName, handler);
				}
				catch (Exception e) {
					log.warn("Missing ZoneName: " + idAnnotation.value());
				}
			}
		}
	}

	public final void addZoneHandlerClass(ZoneName zoneName, Class<? extends ZoneHandler> handler) {
		handlers.put(zoneName, handler);
	}

	/**
	 * @param mapId
	 * @return
	 */
	public Map<ZoneName, ZoneInstance> getZoneInstancesByWorldId(int mapId) {
		Map<ZoneName, ZoneInstance> zones = new HashMap<ZoneName, ZoneInstance>();
		int worldSize = DataManager.WORLD_MAPS_DATA.getTemplate(mapId).getWorldSize();
		WorldZoneTemplate zone = new WorldZoneTemplate(worldSize, mapId);
		PolyArea fullArea = new PolyArea(zone.getName(), mapId, zone.getPoints().getPoint(), zone.getPoints().getBottom(), zone.getPoints().getTop());
		ZoneInstance fullMap = new ZoneInstance(mapId, new ZoneInfo(fullArea, zone));
		fullMap.addHandler(getNewZoneHandler(zone.getName()));
		zones.put(zone.getName(), fullMap);

		Collection<ZoneInfo> areas = this.zoneByMapIdMap.get(mapId);
		if (areas == null)
			return zones;
		ShieldService.getInstance().load(mapId);

		for (ZoneInfo area : areas) {
			ZoneInstance instance = null;
			switch (area.getZoneTemplate().getZoneType()) {
				case FLY:
					instance = new FlyZoneInstance(mapId, area);
					break;
				case FORT:
					instance = new SiegeZoneInstance(mapId, area);
					SiegeLocation siege = DataManager.SIEGE_LOCATION_DATA.getSiegeLocations().get(area.getZoneTemplate().getSiegeId().get(0));
					if (siege != null) {
						siege.addZone((SiegeZoneInstance) instance);
						if (GeoDataConfig.GEO_SHIELDS_ENABLE)
							ShieldService.getInstance().attachShield(siege);
					}
					break;
				case ARTIFACT:
					instance = new SiegeZoneInstance(mapId, area);
					for (int artifactId : area.getZoneTemplate().getSiegeId()) {
						SiegeLocation artifact = DataManager.SIEGE_LOCATION_DATA.getArtifacts().get(artifactId);
						if (artifact == null) {
							log.warn("Missing siege location data for zone " + area.getZoneTemplate().getName().name());
						}
						else {
							artifact.addZone((SiegeZoneInstance) instance);
						}
					}
					break;
				case PVP:
					instance = new PvPZoneInstance(mapId, area);
					break;
				default:
					InvasionZoneInstance invasionZone = getIZI(area);
					if (invasionZone != null) {
						instance = invasionZone;
					}
					else {
						instance = new ZoneInstance(mapId, area);
					}
			}
			instance.addHandler(getNewZoneHandler(area.getZoneTemplate().getName()));
			zones.put(area.getZoneTemplate().getName(), instance);
		}
		return zones;
	}

	private InvasionZoneInstance getIZI(ZoneInfo area) {
		if (area.getZoneTemplate().getName().name().equals("WAILING_CLIFFS_220050000")
				|| area.getZoneTemplate().getName().name().equals("BALTASAR_CEMETERY_220050000")
				|| area.getZoneTemplate().getName().name().equals("THE_LEGEND_SHRINE_220050000")
				|| area.getZoneTemplate().getName().name().equals("SUDORVILLE_220050000")
				|| area.getZoneTemplate().getName().name().equals("BALTASAR_HILL_VILLAGE_220050000")
				|| area.getZoneTemplate().getName().name().equals("BRUSTHONIN_MITHRIL_MINE_220050000")) {
			return validateZone(area);
		}
		else if (area.getZoneTemplate().getName().name().equals("JAMANOK_INN_210060000")
				|| area.getZoneTemplate().getName().name().equals("THE_STALKING_GROUNDS_210060000")
				|| area.getZoneTemplate().getName().name().equals("BLACK_ROCK_HOT_SPRING_210060000")
				|| area.getZoneTemplate().getName().name().equals("FREGIONS_FLAME_210060000")) {
			return validateZone(area);
		}
		return null;
	}

	private InvasionZoneInstance validateZone(ZoneInfo area) {
		int mapId = area.getZoneTemplate().getMapid();
		VortexLocation vortex = DataManager.VORTEX_DATA.getVortexLocation(mapId);
		if (vortex != null) {
			InvasionZoneInstance instance = new InvasionZoneInstance(mapId, area);
			vortex.addZone(instance);
			return instance;
		}
		return null;
	}

	/**
	 * Method for single instances of meshes (if specified in mesh_materials.xml)
	 * 
	 * @param geometry
	 * @param worldId
	 * @param materialId
	 */
	public void createMaterialZoneTemplate(Spatial geometry, int worldId, int materialId, boolean failOnMissing) {
		ZoneName zoneName = null;
		if (failOnMissing)
			zoneName = ZoneName.get(geometry.getName() + "_" + worldId);
		else
			zoneName = ZoneName.createOrGet(geometry.getName() + "_" + worldId);

		if (zoneName.name().equals(ZoneName.NONE))
			return;

		ZoneHandler handler = collidableHandlers.get(zoneName);
		if (handler == null) {
			if (materialId == 11) {
				if (GeoDataConfig.GEO_SHIELDS_ENABLE) {
					handler = new SiegeShield(geometry);
					ShieldService.getInstance().registerShield(worldId, (SiegeShield) handler);
				}
				else
					return;
			}
			else {
				MaterialTemplate template = DataManager.MATERIAL_DATA.getTemplate(materialId);
				if (template == null)
					return;
				handler = new MaterialZoneHandler(geometry, template);
			}
			collidableHandlers.put(zoneName, handler);
		}
		else {
			log.warn("Duplicate material mesh: " + zoneName.toString());
		}

		Collection<ZoneInfo> areas = this.zoneByMapIdMap.get(worldId);
		if (areas == null) {
			this.zoneByMapIdMap.put(worldId, new ArrayList<ZoneInfo>());
			areas = this.zoneByMapIdMap.get(worldId);
		}
		ZoneInfo zoneInfo = null;
		for (ZoneInfo area : areas) {
			if (area.getZoneTemplate().getName().equals(zoneName)) {
				zoneInfo = area;
				break;
			}
		}
		if (zoneInfo == null) {
			MaterialZoneTemplate zoneTemplate = new MaterialZoneTemplate(geometry, worldId);
			// maybe add to zone data if needed search ?
			Area zoneInfoArea = null;
			if (zoneTemplate.getSphere() != null) {
				zoneInfoArea = new SphereArea(zoneName, worldId, zoneTemplate.getSphere().getX(), zoneTemplate.getSphere().getY(), zoneTemplate
					.getSphere().getZ(), zoneTemplate.getSphere().getR());
			}
			else if (zoneTemplate.getCylinder() != null) {
				zoneInfoArea = new CylinderArea(zoneName, worldId, zoneTemplate.getCylinder().getX(), zoneTemplate.getCylinder().getY(),
					zoneTemplate.getCylinder().getR(), zoneTemplate.getCylinder().getBottom(), zoneTemplate.getCylinder().getTop());
			}
			else if (zoneTemplate.getSemisphere() != null) {
				zoneInfoArea = new SemisphereArea(zoneName, worldId, zoneTemplate.getSemisphere().getX(), zoneTemplate.getSemisphere().getY(),
					zoneTemplate.getSemisphere().getZ(), zoneTemplate.getSemisphere().getR());
			}
			if (zoneInfoArea != null) {
				zoneInfo = new ZoneInfo(zoneInfoArea, zoneTemplate);
				areas.add(zoneInfo);
			}
		}
	}

	/**
	 * Method for dynamic zone template creation for geometries; could be saved later in XML
	 * 
	 * @param geometry
	 * @param regionId
	 *          - generated by RegionUtil from Bounding Volume center coordinates
	 * @param worldId
	 * @param materialId
	 */
	public void createMaterialZoneTemplate(Spatial geometry, int regionId, int worldId, int materialId) {
		geometry.setName(geometry.getName() + "_" + regionId);
		createMaterialZoneTemplate(geometry, worldId, materialId, false);
	}

	public void saveMaterialZones() {
		List<ZoneTemplate> templates = new ArrayList<ZoneTemplate>();
		for (WorldMapTemplate map : DataManager.WORLD_MAPS_DATA) {
			Collection<ZoneInfo> areas = this.zoneByMapIdMap.get(map.getMapId());
			if (areas == null)
				continue;
			for (ZoneInfo zone : areas) {
				if (collidableHandlers.containsKey(zone.getArea().getZoneName())) {
					templates.add(zone.getZoneTemplate());
				}
			}
		}
		Collections.sort(templates, new Comparator<ZoneTemplate>() {

			@Override
			public int compare(ZoneTemplate o1, ZoneTemplate o2) {
				return o1.getMapid() - o2.getMapid();
			}
		});

		ZoneData zoneData = new ZoneData();
		zoneData.zoneList = templates;
		zoneData.saveData();
	}

	@Override
	public int getSize() {
		// TODO Auto-generated method stub
		return 0;
	}

	public static ZoneEngine getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final ZoneEngine instance = new ZoneEngine();
	}
}
