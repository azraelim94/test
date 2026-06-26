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
package org.lightning.digital.game.engines.commands.player;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public abstract class GeneralPlayerCommandHandler implements PlayerCommandHandler {

	private static final Logger log = LoggerFactory.getLogger(GeneralPlayerCommandHandler.class);
	private static final String[] EMPTY_PARAMS = new String[]{};
	
	public String getCommand() {
		return this.getClass().getAnnotation(PlayerCommandName.class).value();
	}
	
	public boolean process(Player player, String text) {
		if (player.isInPrison()) {
			TranslationService.getInstance().sendTranslationMessage(player, 100043);
			return true;
		}
		
		boolean success = false;
	    if (text.length() == getCommand().length()) {
	    	success = this.run(player, EMPTY_PARAMS);
	    } 
	    else {
	    	success = this.run(player, text.substring(getCommand().length() + 1).split(" "));
	    }
	    
	    if (!success) {
	        PacketSendUtility.sendMessage(player, "<You have failed to execute " + text + ">");
	        return true;
	    } 
	    else {
	    	return success;
	    }
	}

	public boolean run(Player player, String... params) {
		try {
			execute(player, params);
			return true;
		}
		catch (Exception e) {
	      log.error("", e);
	      return false;
	    }
	}
}
