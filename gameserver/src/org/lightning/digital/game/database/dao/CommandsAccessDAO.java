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
package org.lightning.digital.game.database.dao;

import java.util.List;
import java.util.Map;

import com.aionemu.commons.database.DAO;


/**
 * @author ViAl
 *
 */
public abstract class CommandsAccessDAO  implements DAO {

	public abstract Map<Integer, List<String>> loadAccesses();
	
	public abstract void addAccess(int playerId, String commandName);
	
	public abstract void removeAccess(int playerId, String commandName);
	
	public abstract void removeAllAccesses(int playerId);
	
	@Override
	public String getClassName() {
		return CommandsAccessDAO.class.getName();
	}
	
}
