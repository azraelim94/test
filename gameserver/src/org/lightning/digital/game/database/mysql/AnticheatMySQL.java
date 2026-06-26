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
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.lightning.digital.game.configs.database.AnticheatMySQLConfig;
import org.lightning.digital.game.database.dao.AnticheatDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;

import com.aionemu.commons.database.DB;
import com.aionemu.commons.database.IUStH;
import com.aionemu.commons.database.MySQLDatabaseFactory;
import com.aionemu.commons.database.ParamReadStH;

/**
 * @author WeRn
 *
 */
public class AnticheatMySQL extends AnticheatDAO {

	@Override
	public void onAttackCount(Player player) {;
		DB.select(AnticheatMySQLConfig.SELECT_QUERY, new ParamReadStH() {

			@Override
			public void setParams(PreparedStatement stmt) throws SQLException {
				stmt.setInt(1, player.getObjectId());
			}

			@Override
			public void handleRead(ResultSet rset) throws SQLException {
				if (rset.next())
					player.getAnticheatSettings().setOnAttackTarget(rset.getInt("on_attack_target"));
			}
		});
	}

	private boolean onAttackIsCreate(Player player) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection();
				PreparedStatement stmt = con.prepareStatement(AnticheatMySQLConfig.SELECT_QUERY_IS_CREATED)) {
				stmt.setInt(1, player.getObjectId());
				try (ResultSet rs = stmt.executeQuery()) {
					if (rs.next())
						return true;
				}
			}
		}
		catch (Exception e) {
			return false;
		}
		
		return false;
	}

	@Override
	public void onAttackUpdate(Player player) {
		if (onAttackIsCreate(player)) {
			DB.insertUpdate(AnticheatMySQLConfig.UPDATE_QUERY, new IUStH() {

				@Override
				public void handleInsertUpdate(PreparedStatement stmt) throws SQLException {
					stmt.setInt(1, player.getObjectId());
					stmt.execute();
				}
			});
		}
		else {
			DB.insertUpdate(AnticheatMySQLConfig.INSERT_QUERY, new IUStH() {

				@Override
				public void handleInsertUpdate(PreparedStatement stmt) throws SQLException {
					stmt.setInt(1, player.getObjectId());
					stmt.setInt(2, player.getPlayerAccount().getId());
					stmt.setInt(3, 1);
					stmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
					stmt.execute();
				}
			});	
		}

	}

}
