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
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import org.lightning.digital.game.database.dao.PlayerEquipmentSetsDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.playerSet.EquipmentSet;
import org.lightning.digital.game.services.custom.playerSet.PlayerEquipmentSetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 *
 */
public class PlayerEquipmentSetsMySQL extends PlayerEquipmentSetsDAO {
	
	private static final Logger log = LoggerFactory.getLogger(PlayerEquipmentSetsMySQL.class);
	
	private static final String SELECT_QUERY = "SELECT * FROM `player_equipment_sets` WHERE player_id=?;";
	private static final String DELETE_QUERY = "DELETE FROM `player_equipment_sets` WHERE player_id=? AND name=?";
	private static final String INSERT_QUERY = "INSERT INTO `player_equipment_sets`(player_id, name, value) VALUES (?,?,?)";

	@Override
	public void select(Player player) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY)) {
				stmt.setInt(1, player.getObjectId());
				try (ResultSet rset = stmt.executeQuery()) {
					while (rset.next()) {
						Map<Integer, Integer> tmp = PlayerEquipmentSetService.getInstance().parseString(rset.getString("value"));
						EquipmentSet tmpSet = new EquipmentSet(player, rset.getString("name"), tmp);
						player.addEquiomentSet(rset.getString("name"), tmpSet);
					}
				}
			}
		}
		catch (SQLException e) {
			log.error("PlayerEquipmentSetsMySQ.select", e);
		}
	}
	
	@Override
	public boolean delete(Player player, String name) {
		try {
			try(Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement(DELETE_QUERY);) {
				ps.setInt(1, player.getObjectId());
				ps.setString(2, name.toString());
				ps.execute();
				return true;
			}
		}
		catch (SQLException e) {
			log.error("PlayerEquipmentSetsMySQ.delete", e);
		}
		return false;
	}
	
	
	@Override
	public boolean add(Player player, String name, String value) {
		try {
			try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = conn.prepareStatement(INSERT_QUERY);) {
				ps.setInt(1, player.getObjectId());
				ps.setString(2, name);
				ps.setString(3, value);
				ps.executeUpdate();
				return true;
			}
		}
		catch (SQLException e) {
			log.error("PlayerEquipmentSetsMySQ.add", e);
		}
		return false;
	}
}
