/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 * aion-emu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-emu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.FriendListDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.model.gameobjects.player.Friend;
import org.lightning.digital.game.model.gameobjects.player.FriendList;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.DB;
import com.aionemu.commons.database.IUStH;
import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author Ben
 */
public class FriendListMySQL extends FriendListDAO {

   private static final Logger log = LoggerFactory.getLogger(FriendListMySQL.class);
   public static final String LOAD_QUERY = "SELECT * FROM `friends` WHERE `player`=?";
   public static final String ADD_QUERY = "INSERT INTO `friends` (`player`,`friend`) VALUES (?, ?)";
   public static final String DEL_QUERY = "DELETE FROM friends WHERE player = ? AND friend = ?";
   public static final String SET_MEMO_QUERY = "UPDATE friends SET memo=? WHERE player=? AND friend=?";

   @Override
   public FriendList load(final Player player) {
	  final List<Friend> friends = new ArrayList<Friend>();
	  Connection con = null;
	  try {
		 con = MySQLDatabaseFactory.getConnection();
		 PreparedStatement stmt = con.prepareStatement(LOAD_QUERY);
		 stmt.setInt(1, player.getObjectId());
		 ResultSet rset = stmt.executeQuery();
		 PlayerDAO dao = MySQLDataBaseLoader.get(PlayerDAO.class);
		 while (rset.next()) {
			int objId = rset.getInt("friend");
			Player temp;
			PlayerCommonData pcd;
			if ((temp = World.getInstance().findPlayer(objId)) != null) {
			   pcd = temp.getCommonData();
			}
			else {
			   pcd = dao.loadPlayerCommonData(objId);
			}
			if (pcd != null) {
			   Friend friend = new Friend(pcd, rset.getString("memo"));
			   friends.add(friend);
			}
		 }
	  }
	  catch (Exception e) {
		 log.error("Could not restore FriendList data for player: " + player.getObjectId() + " from DB: " + e.getMessage(), e);
	  }
	  finally {
		  MySQLDatabaseFactory.close(con);
	  }

	  return new FriendList(player, friends);
   }

   /**
    * {@inheritDoc}
    */
   @Override
   public boolean addFriends(final Player player, final Player friend) {
	  return DB.insertUpdate(ADD_QUERY, new IUStH() {
		 @Override
		 public void handleInsertUpdate(PreparedStatement ps) throws SQLException {
			ps.setInt(1, player.getObjectId());
			ps.setInt(2, friend.getObjectId());
			ps.addBatch();

			ps.setInt(1, friend.getObjectId());
			ps.setInt(2, player.getObjectId());
			ps.addBatch();

			ps.executeBatch();
		 }
	  });

   }

   @Override
   public boolean delFriends(final int playerOid, final int friendOid) {
	  return DB.insertUpdate(DEL_QUERY, new IUStH() {
		 @Override
		 public void handleInsertUpdate(PreparedStatement ps) throws SQLException {
			ps.setInt(1, playerOid);
			ps.setInt(2, friendOid);
			ps.addBatch();

			ps.setInt(1, friendOid);
			ps.setInt(2, playerOid);
			ps.addBatch();

			ps.executeBatch();
		 }
	  });
   }

   @Override
   public boolean setFriendMemo(final int playerOid, final int friendOid, final String memo) {
	  return DB.insertUpdate(SET_MEMO_QUERY, new IUStH() {
		 @Override
		 public void handleInsertUpdate(PreparedStatement stmt) throws SQLException {
			stmt.setString(1, memo);
			stmt.setInt(2, playerOid);
			stmt.setInt(3, friendOid);
			stmt.execute();
		 }
	  });
   }
}
