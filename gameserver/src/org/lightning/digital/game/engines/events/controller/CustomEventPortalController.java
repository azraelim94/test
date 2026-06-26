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
package org.lightning.digital.game.engines.events.controller;

import org.lightning.digital.game.controllers.NpcController;
import org.lightning.digital.game.engines.events.services.CustomEventsService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.CreatureType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.RequestResponseHandler;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUESTION_WINDOW;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
public class CustomEventPortalController extends NpcController {

	private final CustomEvent event;
	
	public CustomEventPortalController(CustomEvent loc) {
		this.event = loc;
	}

	   public void onDialogRequest(final Player player) {
		     String messageRU = this.event.getDescriptions().getDescription(Language.RUSSIAN).getDialog();
		     String messageEN = this.event.getDescriptions().getDescription(Language.ENGLISH).getDialog();
		     RequestResponseHandler responseHandler = new RequestResponseHandler((Creature)player) {
		         public void acceptRequest(Creature requester, Player responder) {
		           if (player.isNewPlayer() && CustomEventPortalController.this.event.getEventId() != 100) {
		             TranslationService.getInstance().sendTranslationMessage(player, 100066);
		             return;
		           } 
		           CustomEventsService.getInstance().registerPlayer(player, CustomEventPortalController.this.event);
		         }
		 
		         
		         public void denyRequest(Creature requester, Player responder) {}
		       };
		     boolean requested = player.getResponseRequester().putRequest(902247, responseHandler);
		     if (requested) {
		       switch (player.getLanguage()) {
		         case RUSSIAN:
		           PacketSendUtility.sendPacket(player, (AionServerPacket)new SM_QUESTION_WINDOW(902247, 0, 0, new Object[] { messageRU }));
		           break;
		         case ENGLISH:
		           PacketSendUtility.sendPacket(player, (AionServerPacket)new SM_QUESTION_WINDOW(902247, 0, 0, new Object[] { messageEN }));
		           break;
		       } 
		       return;
		     } 
		   }
		 
	
	@Override
	public void onBeforeSpawn() {
		getOwner().setPortalEvent(true);
		getOwner().setPortalEventTemplate(event);
		getOwner().setTribe(TribeClass.USEALL);
		getOwner().setLevel((byte) 80);
		getOwner().setRace(Race.BROWNIE);
		getOwner().setNpcType(CreatureType.FRIEND.getId());
		getOwner().setTitleId(466595);
	}
}
