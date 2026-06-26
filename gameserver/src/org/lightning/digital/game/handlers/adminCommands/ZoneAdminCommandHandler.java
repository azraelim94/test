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
package org.lightning.digital.game.handlers.adminCommands;

import java.util.List;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.zone.ZoneType;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("zone")
public class ZoneAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		Creature target;
		if (player.getTarget() == null || !(player.getTarget() instanceof Creature))
			target = player;
		else
			target = (Creature) player.getTarget();
		if (params.length == 0) {
			List<ZoneInstance> zones = target.getPosition().getMapRegion().getZones(target);
			if (zones.isEmpty()) {
				PacketSendUtility.sendMessage(player, target.getName() + " are out of any zone");
			}
			else {
				PacketSendUtility.sendMessage(player, target.getName() + " are in zone: ");
				PacketSendUtility.sendMessage(player, "Registered zones:");
				if (player.isInsideZoneType(ZoneType.DAMAGE))
					PacketSendUtility.sendMessage(player, "DAMAGE");
				if (player.isInsideZoneType(ZoneType.FLY))
					PacketSendUtility.sendMessage(player, "FLY");
				if (player.isInsideZoneType(ZoneType.PVP))
					PacketSendUtility.sendMessage(player, "PVP");
				if (player.isInsideZoneType(ZoneType.SIEGE))
					PacketSendUtility.sendMessage(player, "CASTLE");
				if (player.isInsideZoneType(ZoneType.WATER))
					PacketSendUtility.sendMessage(player, "WATER");
				for (ZoneInstance zone : zones) {
					PacketSendUtility.sendMessage(player, zone.getAreaTemplate().getZoneName().name());
					PacketSendUtility.sendMessage(player, "Fly: " + zone.canFly() + "; Glide: " + zone.canGlide());
					PacketSendUtility.sendMessage(player, "Ride: " + zone.canRide() + "; Fly-ride: " + zone.canFlyRide());
					PacketSendUtility.sendMessage(player, "Kisk: " + zone.canPutKisk() + "; Recall: " + zone.canRecall());
					PacketSendUtility.sendMessage(player, "Same race duels: " + zone.isSameRaceDuelsAllowed() + "; Other race duels: " + zone.isOtherRaceDuelsAllowed());
					PacketSendUtility.sendMessage(player, "PvP: " + zone.isPvpAllowed());
					PacketSendUtility.sendMessage(player, "canReturnBattle: " + zone.canReturnToBattle());
				}
			}
		}
		else if ("?".equalsIgnoreCase(params[0])) {
			PacketSendUtility.sendMessage(player, "Syntax: //zone refresh | inside");
		}
		else if ("refresh".equalsIgnoreCase(params[0])) {
			player.revalidateZones();
		}
		else if ("inside".equalsIgnoreCase(params[0])) {
			try {
				ZoneName name = ZoneName.get(params[1]);
				PacketSendUtility.sendMessage(player, "isInsideZone: " + player.isInsideZone(name));
			}
			catch (Exception e) {
				PacketSendUtility.sendMessage(player, "Zone name missing!");
				PacketSendUtility.sendMessage(player, "Syntax: //zone inside <zone name> ");
			}
		}
	}

}
