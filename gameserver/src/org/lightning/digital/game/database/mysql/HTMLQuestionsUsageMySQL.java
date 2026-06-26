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

import org.lightning.digital.game.configs.database.HTMLQuestionUsageDBConfig;
import org.lightning.digital.game.database.dao.HTMLQuestionsUsageDAO;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.html.HtmlQuestion;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 *
 */
public class HTMLQuestionsUsageMySQL extends HTMLQuestionsUsageDAO {

	@Override
	public boolean checkPlayer(int playerId, int questionId) {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(HTMLQuestionUsageDBConfig.SELECT_PLAYER_CHECK);
			stmt.setInt(1, playerId);
			stmt.setInt(2, questionId);
			try (ResultSet rset = stmt.executeQuery()) {
				rset.next();
				return rset.getInt("cnt") > 0;
			}
		}
		catch (SQLException e) {
			LoggerManager.error("Error HTMLQuestionsUsageMySQL.checkPlayer", e, LoggerType.CONSOLE);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
		return false;
	}
	
	@Override
	public boolean checkAccount(int accountId, int questionId) {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(HTMLQuestionUsageDBConfig.SELECT_ACCOUNT_CHECK);
			stmt.setInt(1, accountId);
			stmt.setInt(2, questionId);
			try (ResultSet rset = stmt.executeQuery()) {
				rset.next();
				return rset.getInt("cnt") > 0;
			}
		}
		catch (SQLException e) {
			LoggerManager.error("Error HTMLQuestionsUsageMySQL.checkAccount", e, LoggerType.CONSOLE);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
		return false;
	}

	@Override
	public void sendUse(Player player, HtmlQuestion question, String answer) {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(HTMLQuestionUsageDBConfig.INSERT_USAGE);
			stmt.setInt(1, player.getObjectId());
			stmt.setInt(2, player.getPlayerAccount().getId());
			stmt.setInt(3, question.getId());
			stmt.setString(4, answer);
			stmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
			stmt.executeUpdate();
		}
		catch (SQLException e) {
			LoggerManager.error("Error HTMLQuestionsUsageMySQL.sendUse", e, LoggerType.CONSOLE);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
	}
}
