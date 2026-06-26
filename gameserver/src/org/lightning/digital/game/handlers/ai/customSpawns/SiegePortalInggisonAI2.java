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
package org.lightning.digital.game.handlers.ai.customSpawns;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.world.World;


/**
 * @author ViAl
 *
 */
@AIName("siege_portal_inggison")
public class SiegePortalInggisonAI2 extends NpcAI2 {
	
	private static final long LIFETIME = 90 * 60 * 1000; //1.5 hours
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		for(Player p : World.getInstance().getAllPlayers()) 
			TranslationService.getInstance().sendGroupLeaderMessageOnCenter(p, "Siege", "Появился портал на осаду Ингисона. Осада начнётся через 30 минут.",
				"Portal to Inggison siege appeared. The siege will start in 30 minutes.");
		ThreadPoolManager.getInstance().schedule(() -> { getOwner().getController().onDelete(); }, LIFETIME);
	}
	
	@Override
	protected void handleDialogStart(Player player) {
		super.handleDialogStart(player);
		if(player.getRace() != getPortalRace()) {
			TranslationService.getInstance().sendMessage(player, "Портал противоположной расы. Нельзя переместиться.","Enemy race portal. Can't teleport.");
			return;
		}
		if(player.getRace() == Race.ELYOS)
			TeleportService2.teleportTo(player, 210050000, 1063f, 2002f, 392f, (byte) 14);
		else
			TeleportService2.teleportTo(player, 210050000, 2774f, 2163f, 284f, (byte) 79);
	}
	
	private Race getPortalRace() {
		if(this.getOwner().getX() == 112f)
			return Race.ELYOS;
		else
			return Race.ASMODIANS;
	}
}
