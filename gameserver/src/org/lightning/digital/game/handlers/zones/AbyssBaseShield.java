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
package org.lightning.digital.game.handlers.zones;

import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.engines.zone.handler.ZoneHandler;
import org.lightning.digital.game.engines.zone.handler.ZoneNameAnnotation;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author MrPoke
 */
@ZoneNameAnnotation("ASMODIANS_BASE_400010000 ELYOS_BASE_400010000")
public class AbyssBaseShield implements ZoneHandler {

	@Override
	public void onEnterZone(Creature creature, ZoneInstance zone) {
		Creature actingCreature = creature.getActingCreature();
		if (actingCreature instanceof Player && !((Player) actingCreature).isGM()) {
			ZoneName currZone = zone.getZoneTemplate().getName();
			if (currZone == ZoneName.get("ASMODIANS_BASE_400010000") && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE) {
				if (((Player) actingCreature).getRace() == Race.ELYOS)
					creature.getController().die();
			}
			else if (currZone == ZoneName.get("ELYOS_BASE_400010000") && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE) {
				if (((Player) actingCreature).getRace() == Race.ASMODIANS)
					creature.getController().die();
			}
		}
	}

	@Override
	public void onLeaveZone(Creature player, ZoneInstance zone) {
	}

}
