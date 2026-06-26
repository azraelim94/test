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

import java.util.Set;

import com.aionemu.commons.database.DAO;


/**
 * @author ViAl
 *
 */
public abstract class LegionWarsDAO implements DAO {

	public abstract Set<Integer> loadLegionWars(int legionId);
	
	public abstract void insertLegionWar(int legionId1, int legionId2);
	
	public abstract void deleteLegionWar(int legionId1, int legionId2);
	
	public abstract int getWarsCount();
	
	@Override
	public String getClassName() {
		return LegionWarsDAO.class.getName();
	}

	/**
	 * @param legionId
	 */
	public void onLegionDisband(int legionId) {
		// TODO Auto-generated method stub
		
	}

}
