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
package org.lightning.digital.game.services.siegeservice;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.siege.SiegeModType;
import org.lightning.digital.game.model.siege.SiegeRace;
import org.lightning.digital.game.model.templates.siegelocation.SiegeMercenaryZone;
import org.lightning.digital.game.model.templates.spawns.Spawn;
import org.lightning.digital.game.model.templates.spawns.SpawnSpotTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.model.templates.spawns.mercenaries.MercenaryRace;
import org.lightning.digital.game.model.templates.spawns.mercenaries.MercenarySpawn;
import org.lightning.digital.game.model.templates.spawns.mercenaries.MercenaryZone;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.SiegeService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author Whoop / Luzien
 *
 */
public class MercenaryLocation {

	private final static Logger log = LoggerFactory.getLogger("[MERC]");
	private List<VisibleObject> spawnedMercs = new ArrayList<>();
	private MercenaryZone spawns;	//TODO: Change this to SpawnGroup2
	private SiegeMercenaryZone smz;
	private Race race;
	private long lastSpawn;
	private int siegeId;

	public MercenaryLocation(SiegeMercenaryZone template, SiegeRace race, int siegeId) {
		this.smz = template;
		this.siegeId = siegeId;
		this.race = Race.getRaceByString(race.name());
		if (this.race != null) {
		 spawns = getSpawnZone();
		}
	}

	public void spawn() {			
		despawnCurrentMercs();
		
		if (spawns == null)
		   return;
		
		List<VisibleObject> mercs = new ArrayList<>();
		for (Spawn spawn : spawns.getSpawns()) {
			for (SpawnSpotTemplate sst : spawn.getSpawnSpotTemplates()) {
				SpawnTemplate spawnTemplate = SpawnEngine.addNewSiegeSpawn(spawns.getWorldId(), spawn.getNpcId(), siegeId, SiegeRace.getByRace(race), 
					SiegeModType.SIEGE, sst.getX(), sst.getY(), sst.getZ(), sst.getHeading());
				spawnTemplate.setStaticId(sst.getStaticId());
				VisibleObject newMerc = SpawnEngine.spawnObject(spawnTemplate, 1);
				mercs.add(newMerc);
			}
		}
		spawnedMercs.addAll(mercs);
		lastSpawn = System.currentTimeMillis();
		
		SiegeService.getInstance().getFortress(siegeId).doOnAllPlayers(new Visitor<Player>() {

			@Override
			public void visit(Player visitor) {
				PacketSendUtility.sendPacket(visitor, new SM_SYSTEM_MESSAGE(smz.getAnnounceId()));
			}
		});	
	}
	
	public void despawnCurrentMercs() {
		if (spawnedMercs.isEmpty())
			return;
		for (VisibleObject merc : spawnedMercs) {
			if (merc.isSpawned() && !((Npc) merc).getLifeStats().isAlreadyDead())
				merc.getController().onDelete();
		}
		spawnedMercs.clear();
	}
	
	/**
	 * @return true if cooldown is expired and enough mercs are dead
	 */
	public boolean isRequestValid() {	
		if (spawns == null)
			return false;
		if (!((System.currentTimeMillis() - lastSpawn) > smz.getCooldown()))
			return false;
		if (!hasEnoughMercsAlive())
			return false;
		return true;
	}
	
	/**
	 * Check if enough mercs are still alive
	 * @return false if 50% are alive
	 */
	private boolean hasEnoughMercsAlive() {
		int totalMercs = spawnedMercs.size();
		int livingMercs = 0;
		for (VisibleObject vo : spawnedMercs) {
			if (vo instanceof Npc) {
				if (vo.isSpawned() && !((Npc) vo).getLifeStats().isAlreadyDead())
					livingMercs++;
			}			
		}
		return livingMercs < (totalMercs / 2);
	}
	
	private MercenaryZone getSpawnZone() {	
		MercenaryZone tempZone = null;
		MercenarySpawn spawn = DataManager.SPAWNS_DATA2.getMercenarySpawnBySiegeId(siegeId);
		if (spawn == null) {
			log.error("There is no mercenaries spawns for siege " + siegeId + " and zone" + smz.getId());
			return tempZone;
		}
		MercenaryRace targetRace = null;
		for (MercenaryRace mrace : spawn.getMercenaryRaces()) {
			if (mrace.getRace() == race) {
				targetRace = mrace;
				break;
			}
		}
		if (targetRace == null) {
			log.error("There is no mercenary race for siege " + siegeId + ", zone" + smz.getId() + ", race:" + race.toString());
			return tempZone;
		}
		for (MercenaryZone mzone : targetRace.getMercenaryZones()) {
			if(mzone.getZoneId() == smz.getId()) {
				tempZone = mzone;
				break;
			}
		}
		if (tempZone == null) {
			log.error("There is no mercenary zone for siege " + siegeId + ", zone" + smz.getId() + ", race:" + race.toString());
			return tempZone;
		}
		return tempZone;
	}
	
	public int getCosts() {
		return smz.getCosts();
	}
	
	public int getMsgId() {
		return smz.getMsgId();
	}
}
