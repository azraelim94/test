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
package org.lightning.digital.game.services;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.SiegeMercenariesDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;
import org.lightning.digital.game.model.templates.spawns.mercenaries.MercenaryRace;
import org.lightning.digital.game.model.templates.spawns.mercenaries.MercenarySpawn;
import org.lightning.digital.game.model.templates.spawns.mercenaries.MercenaryZone;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author ViAl
 *
 */
public class MercenariesService {
	
	private static final Logger log = LoggerFactory.getLogger(MercenariesService.class);
	
	public static void onDialogSelect(Player player, SiegeNpc owner, int dialogId) {
		switch (DialogAction.getActionByDialogId(dialogId)) {
			case SELECT_ACTION_1352:
				checkMercenaryZone(player, owner, 16, owner.getSiegeId(), 1);
				break;
			case SELECT_ACTION_1693:
				checkMercenaryZone(player, owner, 8, owner.getSiegeId(), 2);
				break;
			case SELECT_ACTION_2034:
				checkMercenaryZone(player, owner, 16, owner.getSiegeId(), 3);
				break;
		}
	}
	
	public static void checkMercenaryZone(Player player, SiegeNpc owner, long itemCount, int siegeId, int zoneId) {
		if(!hasRequredItems(player, owner, itemCount))
			return;
		player.getInventory().decreaseByItemId(186000236, itemCount);
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(owner.getObjectId(), 2375));
		NpcShoutsService.getInstance().sendMsg(owner, 1401922, owner.getObjectId(), 0, 0);//TODO msg Id
		MercenaryZone zone = getZone(siegeId, zoneId, owner.getRace());
		if(zone != null) { //could be null if not implemented in spawns
//			FortressLocation loc = SiegeService.getInstance().getFortress(zone.getSiegeId());
//			loc.despawnMercenaries(zone.getZoneId());
			MySQLDataBaseLoader.get(SiegeMercenariesDAO.class).deleteMercenaries(siegeId, zoneId);
//			List<VisibleObject> mercs = spawn(zone);
//			loc.addMercenaries(zone.getZoneId(), mercs);
			MySQLDataBaseLoader.get(SiegeMercenariesDAO.class).insertMercenaries(siegeId, zoneId, owner.getRace());
		}
	}
	
	private static boolean hasRequredItems(Player player, SiegeNpc owner, long itemCount) {
		long count = player.getInventory().getItemCountByItemId(186000236);
		if(count < itemCount) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(owner.getObjectId(), 27));
			return false;
		}
		return true;
	}
	
	private static MercenaryZone getZone(int siegeId, int zoneId, Race race) {
		MercenaryZone zone = null;
		MercenarySpawn spawn = DataManager.SPAWNS_DATA2.getMercenarySpawnBySiegeId(siegeId);
		if(spawn == null) {
			log.info("There is no mercenaries spawns for siege "+siegeId+" and zone"+zoneId);
			return zone;
		}
		MercenaryRace targetRace = null;
		for(MercenaryRace mrace : spawn.getMercenaryRaces()) {
			if(mrace.getRace() == race) {
				targetRace = mrace;
				break;
			}
		}
		if(targetRace == null) {
			log.info("There is no mercenary race for siege "+siegeId+", zone"+zoneId+", race:"+race.toString());
			return zone;
		}
		for(MercenaryZone mzone : targetRace.getMercenaryZones()) {
			if(mzone.getZoneId() == zoneId) {
				zone = mzone;
				break;
			}
		}
		if(zone == null) {
			log.info("There is no mercenary zone for siege "+siegeId+", zone"+zoneId+", race:"+race.toString());
			return zone;
		}
		return zone;
	}
	
	@SuppressWarnings("unused")
	private static List<VisibleObject> spawn(MercenaryZone zone) {
		List<VisibleObject> mercs = new ArrayList<VisibleObject>();
//		for(Spawn spawn : zone.getSpawns()) {
//			for(SpawnSpotTemplate sst : spawn.getSpawnSpotTemplates()) {
//				SpawnTemplate spawnTemplate = SpawnEngine.addNewSpawn(zone.getWorldId(), spawn.getNpcId(), sst.getX(), sst.getY(), sst.getZ(), sst.getHeading(), spawn.getRespawnTime());
//				VisibleObject newMerc = SpawnEngine.spawnObject(spawnTemplate, 1);
//				mercs.add(newMerc);
//				log.info("Spawning mercenary, npc id "+spawn.getNpcId()+", at "+zone.getWorldId()+" "+sst.getX()+" "+sst.getY()+" "+sst.getZ());
//			}
//		}
		return mercs;
	}
	
	/**
	 * Should be called only from DAO
	 * @param locationId
	 * @param zoneId
	 * @param race
	 */
	public static void loadMercenaries(int locationId, int zoneId, Race race) {
//		MercenaryZone zone = getZone(locationId, zoneId, race);
//		if(zone != null) { //could be null if not implemented in spawns
//			FortressLocation loc = SiegeService.getInstance().getFortress(zone.getSiegeId());
//			List<VisibleObject> mercs = spawn(zone);
////			loc.addMercenaries(zone.getZoneId(), mercs);
//		}
	}

}
