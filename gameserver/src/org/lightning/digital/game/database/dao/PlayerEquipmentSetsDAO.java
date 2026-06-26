/*
 *   Lightning Digital - Aion Game Server.
 *   Copyright (C) 2017 - 2019 Lightning Digital <lightning-team.ovh>
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package org.lightning.digital.game.database.dao;

import org.lightning.digital.game.model.gameobjects.player.Player;

import com.aionemu.commons.database.DAO;

/**
 * @author WeRn
 *
 */
public abstract class PlayerEquipmentSetsDAO implements DAO {

	public abstract void select(Player player);
	
	public abstract boolean delete(Player player, String name);
	
	public abstract boolean add(Player player, String name, String value);

	@Override
	public String getClassName() {
		return PlayerEquipmentSetsDAO.class.getName();
	}
}
