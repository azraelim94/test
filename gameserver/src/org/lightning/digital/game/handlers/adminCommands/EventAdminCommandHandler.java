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

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.engines.events.services.CustomEventsService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("event")
public class EventAdminCommandHandler extends GeneralAdminCommandHandler {

	private static final String SYNTAX = "SYNTAX: //event start id\n//event reload\n//event list";
	
	@Override
	public void execute(Player player, String... params) {
		if(params.length < 1) {
			PacketSendUtility.sendMessage(player, SYNTAX);
			return;
		}
		if(params[0].equals("start")) {
			try {
				Integer eventId = Integer.parseInt(params[1]);
				CustomEvent event = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(eventId);
				if(event == null) {
					PacketSendUtility.sendMessage(player, "There is no event with id "+eventId);
					return;
				}
				CustomEventsService.getInstance().openEventRegistration(event, event.getActiveSchedule());
			}
			catch(Exception e) {
				PacketSendUtility.sendMessage(player, SYNTAX);
				return;
			}
		}
		else if(params[0].equals("list")) {
			for(CustomEvent event : DataManager.CUSTOM_EVENTS_DATA.getCustomEvents()) {
				PacketSendUtility.sendMessage(player, event.getEventId()+" "+event.getDescriptions().getDescription(Language.RUSSIAN).getName());
			}
		}
	}

}
