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
package org.lightning.digital.game.services.custom.bg;

import org.lightning.digital.game.engines.events.services.CustomEventsService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_AUTO_GROUP;
import org.lightning.digital.game.services.custom.MatchMakingService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author ViAl
 *
 */
public class BgService {

	private static final Logger log = LoggerFactory.getLogger("CUSTOM_EVENTS_LOG");
	private static final BgService instance = new BgService();
	private CustomEvent activeEvent;
	
	public void onEnterWorld(Player player) {
		try {
			if(this.activeEvent == null)
				return;
			showRegIcon(player);
		}
		catch(Exception e) {
			log.error("Error in BgService.onEnterWorld", e);
		}
	}
	
	public void startRegistration(CustomEvent event) {
		if(this.activeEvent != null)
			closeRegistration(this.activeEvent);
		this.activeEvent = event;
		
		for(Player p : World.getInstance().getAllPlayers()) {
			try {
				showRegIcon(p);
			}
			catch(Exception e) {
				log.error("Error in BgService.startRegistration", e);
			}
		}
	}
	
	public void closeRegistration(CustomEvent event) {
		if(this.activeEvent.getEventId() == event.getEventId()) {
			for(Player p : World.getInstance().getAllPlayers()) {
				try {
					closeWaitWindow(p);
					closeRegIcon(p);
				}
				catch(Exception e) {
					log.error("Error in BgService.closeRegistration", e);
				}
			}
			this.activeEvent = null;
		}
	}
	
	public void registerPlayer(Player player) {
		if(this.activeEvent.isRankedEvent())
			MatchMakingService.getInstance().register(player);
		else
			CustomEventsService.getInstance().registerPlayer(player, this.activeEvent);
	}
	
	public void cancelRegister(Player player) {
		if(this.activeEvent != null) {
			if(this.activeEvent.isRankedEvent())
				MatchMakingService.getInstance().cancelRegister(player);
			else
				CustomEventsService.getInstance().cancelPreviousSoloRegistrations(player);
		}
	}
	
	public void showRegIcon(Player player) {
		if(this.activeEvent != null)
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(this.activeEvent, BgWindow.ENTRY_ICON.getId(), false));
	}
	
	public void closeRegIcon(Player player) {
		if(this.activeEvent != null)
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(this.activeEvent, BgWindow.ENTRY_ICON.getId(), true));
	}
	
	public void openRegWindow(Player player) {
		if(this.activeEvent == null) {
			log.info("Player "+player.getName()+" trying to open reg window while no bg events.");
			return;
		}
		PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(this.activeEvent, BgWindow.REGISTER_WINDOW.getId()));
		/*if(this.activeEvent.isRankedEvent()) {
			TranslationService.sendBrightYellowMessageOnCenter(player, "Зарегистрироваться на Random BattleGround?",
				"Register on Random BattleGround?");
		}
		else {*/
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, activeEvent.getDescriptions().getDescription(Language.RUSSIAN).getDialog(),
				activeEvent.getDescriptions().getDescription(Language.ENGLISH).getDialog());			
		//}
	}
	
	public void openWaitWindow(Player player, int entryType) {
		if(this.activeEvent != null)
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(this.activeEvent, BgWindow.WAITING_WINDOW.getId(), entryType, player.getName()));
	}
	
	public void closeWaitWindow(Player player) {
		if(this.activeEvent != null)
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(this.activeEvent, BgWindow.CANCEL_LOOKING.getId()));
	}
	
	public static final BgService getInstance() {
		return instance;
	}
}
