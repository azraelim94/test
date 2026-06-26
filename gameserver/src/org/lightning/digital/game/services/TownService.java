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

import java.util.List;
import java.util.Map;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.TownDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.model.templates.housing.HouseAddress;
import org.lightning.digital.game.model.templates.housing.HousingLand;
import org.lightning.digital.game.model.town.Town;
import org.lightning.digital.game.network.aion.serverpackets.SM_TOWNS_LIST;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.MapRegion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ViAl
 */
public class TownService {

	private static final Logger log = LoggerFactory.getLogger(TownService.class);
	private Map<Integer, Town> elyosTowns;
	private Map<Integer, Town> asmosTowns;

	private static class SingletonHolder {

		protected static final TownService instance = new TownService();
	}

	public static final TownService getInstance() {
		return SingletonHolder.instance;
	}

	private TownService() {
		elyosTowns = MySQLDataBaseLoader.get(TownDAO.class).load(Race.ELYOS);
		asmosTowns = MySQLDataBaseLoader.get(TownDAO.class).load(Race.ASMODIANS);
		if (elyosTowns.size() == 0 && asmosTowns.size() == 0) {
			for (HousingLand land : DataManager.HOUSE_DATA.getLands()) {
				for (HouseAddress address : land.getAddresses()) {
					if (address.getTownId() == 0)
						continue;
					else {
						Race townRace = DataManager.NPC_DATA.getNpcTemplate(land.getManagerNpcId()).getTribe() == TribeClass.GENERAL ? Race.ELYOS
							: Race.ASMODIANS;
						if ((townRace == Race.ELYOS && !elyosTowns.containsKey(address.getTownId()))
							|| (townRace == Race.ASMODIANS && !asmosTowns.containsKey(address.getTownId()))) {
							Town town = new Town(address.getTownId(), townRace);
							if (townRace == Race.ELYOS)
								elyosTowns.put(town.getId(), town);
							else
								asmosTowns.put(town.getId(), town);
							MySQLDataBaseLoader.get(TownDAO.class).store(town);
						}

					}
				}
			}
		}
		log.info("Loaded " + asmosTowns.size() + " elyos towns.");
		log.info("Loaded " + asmosTowns.size() + " asmodians towns.");
	}

	public Town getTownById(int townId) {
		if (elyosTowns.containsKey(townId))
			return elyosTowns.get(townId);
		else
			return asmosTowns.get(townId);
	}

	public int getTownResidence(Player player) {
		House house = player.getActiveHouse();
		if (house == null)
			return 0;
		else
			return house.getAddress().getTownId();
	}

	public int getTownIdByPosition(Creature creature) {
		if(creature instanceof Npc) {
			if(((Npc)creature).getTownId() != 0)
				return ((Npc)creature).getTownId();
		}
		int townId = 0;
		MapRegion region = creature.getPosition().getMapRegion();
		if (region == null) {
			log.warn("TownService: npc " + creature.getName() + " haven't any map region!");
			return 0;
		}
		else {
			List<ZoneInstance> zones = region.getZones(creature);
			for (ZoneInstance zone : zones) {
				townId = zone.getTownId();
				if (townId > 0)
					break;
			}
		}
		return townId;
	}

	public void onEnterWorld(Player player) {
		switch (player.getRace()) {
			case ELYOS:
				if(player.getWorldId() == 700010000)
					PacketSendUtility.sendPacket(player, new SM_TOWNS_LIST(elyosTowns));
				break;
			case ASMODIANS:
				if(player.getWorldId() == 710010000)
					PacketSendUtility.sendPacket(player, new SM_TOWNS_LIST(asmosTowns));
				break;
		}
	}

}
