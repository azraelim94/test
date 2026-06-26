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
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.templates.PlayerCommand;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "player_commands")
public class PlayerCommandsData {
	
	@XmlElement(name ="player_command")
	private List<PlayerCommand> playerCommands;

	private Map<String, Boolean> playrCommandByName = new HashMap<>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(playerCommands == null)
			playerCommands = new ArrayList<PlayerCommand>();
		for(PlayerCommand pc : playerCommands) {
			playrCommandByName.put(pc.getAlias(), pc.isEnabled());
		}
		playerCommands.clear();
		playerCommands = null;
	}
	
	public boolean getEnabledCommand(String alias) {
		return playrCommandByName.get(alias);
	}
	
	public Map<String, Boolean> getPlayerCommands() {
		return playrCommandByName;
	}
	
	public int size() {
		return this.playrCommandByName.size();
	}
}
