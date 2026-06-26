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
package org.lightning.digital.game.model.siege;

import java.util.List;
import java.util.Map;

import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Kisk;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.siegelocation.SiegeLegionReward;
import org.lightning.digital.game.model.templates.siegelocation.SiegeLocationTemplate;
import org.lightning.digital.game.model.templates.siegelocation.SiegeMercenaryZone;
import org.lightning.digital.game.model.templates.siegelocation.SiegeReward;
import org.lightning.digital.game.model.templates.zone.ZoneType;
import org.lightning.digital.game.services.teleport.TeleportService2;

/**
 * @author Source
 */
public class FortressLocation extends SiegeLocation {

	protected List<SiegeReward> siegeRewards;
	protected List<SiegeLegionReward> siegeLegionRewards;
	protected List<SiegeMercenaryZone> siegeMercenaryZones;
	protected boolean isUnderAssault;
	/**
	 * Zone ID - List of mercenaries
	 */
	protected Map<Integer,List<VisibleObject>> mercenaries;

	public FortressLocation() {
	}

	public FortressLocation(SiegeLocationTemplate template) {
		super(template);
		this.siegeRewards = template.getSiegeRewards() != null ? template.getSiegeRewards() : null;
		this.siegeLegionRewards = template.getSiegeLegionRewards() != null ? template.getSiegeLegionRewards() : null;
		this.siegeMercenaryZones = template.getSiegeMercenaryZones() != null ? template.getSiegeMercenaryZones() : null;
	}

	public List<SiegeReward> getReward() {
		return this.siegeRewards;
	}

	public List<SiegeLegionReward> getLegionReward() {
		return this.siegeLegionRewards;
	}
	
	public List<SiegeMercenaryZone>	getSiegeMercenaryZones() {
		return this.siegeMercenaryZones;
	}

	/**
	 * @return isEnemy
	 */
	public boolean isEnemy(Creature creature) {
		return creature.getRace().getRaceId() != getRace().getRaceId();
	}

	/**
	 * @return DescriptionId object with fortress name
	 */
	public DescriptionId getNameAsDescriptionId() {
		return new DescriptionId(template.getNameId());
	}

	@Override
	public void onEnterZone(Creature creature, ZoneInstance zone) {
		super.onEnterZone(creature, zone);
		creature.setInsideZoneType(ZoneType.SIEGE);
	}

	@Override
	public void onLeaveZone(Creature creature, ZoneInstance zone) {
		super.onLeaveZone(creature, zone);
		creature.unsetInsideZoneType(ZoneType.SIEGE);
	}

	@Override
	public void clearLocation() {
		// TODO: not allow to place Kisk if siege will be soon
		for (Creature creature : getCreatures().values()) {
			if (isEnemy(creature)) {
				if (creature instanceof Kisk) {
					Kisk kisk = (Kisk) creature;
					kisk.getController().die();
				}
			}
		}

		for (Player player : getPlayers().values())
			if (isEnemy(player)) {
				switch(getLocationId()) {
					case 1221: //кротан
				  	case 1231: //ткисас
				  	case 1241: //мирен
				  		teleportToMkad(player);
				  		break;
			  		case 7011: //кальдор
			  			teleportToKaldor(player);
			  			break;
					default:
						TeleportService2.moveToBindLocation(player, true);
				}
			}
	}
	
	public static void teleportToMkad(Player player) {
		if(player.getRace() == Race.ELYOS)
			TeleportService2.teleportTo(player, 400010000, 2875f, 1025f, 1527f, (byte) 43);
		else
			TeleportService2.teleportTo(player, 400010000, 1069f, 2848f, 1636f, (byte) 103);
	}
	
	public static void teleportToKaldor(Player player) {
		if(player.getRace() == Race.ELYOS)
			TeleportService2.teleportTo(player, 600090000, 419f, 1382f, 163f, (byte) 76);
		else
			TeleportService2.teleportTo(player, 600090000, 1249f, 1323f, 196f, (byte) 0);
	}
}