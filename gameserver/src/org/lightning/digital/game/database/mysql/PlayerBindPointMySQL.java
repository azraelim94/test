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
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.lightning.digital.game.database.dao.PlayerBindPointDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.PlayerInitialData;
import org.lightning.digital.game.dataholders.PlayerInitialData.LocationData;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.BindPointPosition;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.world.MapRegion;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;
/**
 * @author evilset
 */
public class PlayerBindPointMySQL extends PlayerBindPointDAO {

	private static final Logger log = LoggerFactory.getLogger(PlayerBindPointMySQL.class);

	public static final String INSERT_QUERY = "REPLACE INTO `player_bind_point` (`player_id`, `map_id`, `x`, `y`, `z`, `heading`) VALUES (?,?,?,?,?,?)";
	public static final String SELECT_QUERY = "SELECT `map_id`, `x`, `y`, `z`, `heading` FROM `player_bind_point` WHERE `player_id`=?";
	public static final String UPDATE_QUERY = "UPDATE player_bind_point set `map_id`=?, `x`=?, `y`=? , `z`=?, `heading`=? WHERE `player_id`=?";

	@Override
	public void loadBindPoint(Player player) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY)) {
				stmt.setInt(1, player.getObjectId());
				try (ResultSet rset = stmt.executeQuery()) {
					if (rset.next()) {
						int mapId = rset.getInt("map_id");
						float x = rset.getFloat("x");
						float y = rset.getFloat("y");
						float z = rset.getFloat("z");
						byte heading = rset.getByte("heading");
						//check if map  exist, if not retrieve inizial data
						PlayerInitialData playerInitialData = DataManager.PLAYER_INITIAL_DATA;
						MapRegion mr = null;
						//check if map  exist, if not retrieve inizial data
						try {
							mr = World.getInstance().getWorldMap(mapId).getMainWorldMapInstance().getRegion(x, y, z);
						} catch (Exception e) { }
						
						if (mr == null && playerInitialData != null) {
							LocationData ld = playerInitialData.getSpawnLocation(player.getRace());
							x = ld.getX();
							y = ld.getY();
							z = ld.getZ();
							heading = ld.getHeading();
							mapId = ld.getMapId();
						}
							
						BindPointPosition bind = new BindPointPosition(mapId, x, y, z, heading);
						if (mr == null)
							bind.setPersistentState(PersistentState.UPDATE_REQUIRED);
						else
							bind.setPersistentState(PersistentState.UPDATED);

						player.setBindPoint(bind);
					}
				}
			}
		}
		catch (Exception e) {
			log.error("Could not restore BindPointPosition data for playerObjId: " + player.getObjectId() + " from DB: " + e.getMessage(), e);
		}
	}

	@Override
	public boolean insertBindPoint(Player player) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(INSERT_QUERY)) {
				BindPointPosition bpp = player.getBindPoint();
				stmt.setInt(1, player.getObjectId());
				stmt.setInt(2, bpp.getMapId());
				stmt.setFloat(3, bpp.getX());
				stmt.setFloat(4, bpp.getY());
				stmt.setFloat(5, bpp.getZ());
				stmt.setByte(6, bpp.getHeading());
				stmt.execute();
			}
		}
		catch (Exception e) {
			log.error("Could not store BindPointPosition data for player " + player.getObjectId() + " from DB: " + e.getMessage(), e);
			return false;
		}
		return true;
	}

	@Override
	public boolean updateBindPoint(Player player) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(UPDATE_QUERY)) {
				BindPointPosition bpp = player.getBindPoint();
				stmt.setInt(1, bpp.getMapId());
				stmt.setFloat(2, bpp.getX());
				stmt.setFloat(3, bpp.getY());
				stmt.setFloat(4, bpp.getZ());
				stmt.setByte(5, bpp.getHeading());
				stmt.setFloat(6, player.getObjectId());
				stmt.execute();
			}
		}
		catch (Exception e) {
			log.error("Could not update BindPointPosition data for player " + player.getObjectId() + " from DB: " + e.getMessage(), e);
			return false;
		}
		return true;
	}

	@Override
	public boolean store(final Player player) {
		boolean insert = false;
		BindPointPosition bind = player.getBindPoint();

		switch (bind.getPersistentState()) {
			case NEW:
				insert = insertBindPoint(player);
				break;
			case UPDATE_REQUIRED:
				insert = updateBindPoint(player);
				break;
		}
		bind.setPersistentState(PersistentState.UPDATED);
		return insert;
	}
}
