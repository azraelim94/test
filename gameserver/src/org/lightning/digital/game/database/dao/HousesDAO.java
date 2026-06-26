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

import java.util.Collection;
import java.util.Map;

import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.model.templates.housing.HousingLand;

import com.aionemu.commons.database.IDFactoryAwareDAO;

/**
 * @author Rolandas
 */
public abstract class HousesDAO implements IDFactoryAwareDAO {

	@Override
	public String getClassName() {
		return HousesDAO.class.getName();
	}

	public abstract boolean isIdUsed(int houseObjectId);

	public abstract void storeHouse(House house);
	
	public abstract Map<Integer, House> loadHouses(Collection<HousingLand> lands, boolean studios);

	public abstract void deleteHouse(int playerId);
}
