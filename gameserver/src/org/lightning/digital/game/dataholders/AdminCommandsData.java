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

import org.lightning.digital.game.model.Command;
import org.lightning.digital.game.templates.AdminCommand;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "admin_commands")
public class AdminCommandsData {
	
	@XmlElement(name ="admin_command")
	private List<AdminCommand> adminCommands;

	private Map<String, Command> adminCommandByName = new HashMap<>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(adminCommands == null)
			adminCommands = new ArrayList<AdminCommand>();
		for(AdminCommand pc : adminCommands) {
			adminCommandByName.put(pc.getAlias(), new Command(pc.getAlias(), pc.getAccessLevel(), pc.isEnabled()));
		}
		adminCommands.clear();
		adminCommands = null;
	}
	
	public Command getCommand(String alias) {
		return adminCommandByName.get(alias);
	}
	
	public Map<String, Command> getAdminCommands() {
		return adminCommandByName;
	}
	
	public int size() {
		return this.adminCommandByName.size();
	}
}
