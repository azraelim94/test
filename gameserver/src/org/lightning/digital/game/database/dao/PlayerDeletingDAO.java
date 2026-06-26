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
package org.lightning.digital.game.database.dao;

import java.util.Map;

import org.lightning.digital.game.model.account.PlayerDeleting;

import com.aionemu.commons.database.DAO;

/**
 * @author WeRn
 *
 */
public abstract class PlayerDeletingDAO implements DAO {

	public abstract Map<Integer, PlayerDeleting> loadRequests();
	
	public abstract void createRequest(PlayerDeleting pd);
	
	public abstract void updateRequest(int playerId);
	
	public abstract void deleteRequest(PlayerDeleting pd);
	
	public abstract boolean isDelete(int playerId);
	
	@Override
	public final String getClassName() {
		return PlayerDeletingDAO.class.getName();
	}
}
