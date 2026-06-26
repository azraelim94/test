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
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.BooleanUtils;
import org.lightning.digital.game.configs.database.HTMLQuestionDBConfig;
import org.lightning.digital.game.database.dao.HTMLQuestionsDAO;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.Gender;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.html.HTMLVisibleType;
import org.lightning.digital.game.model.html.HtmlQuestion;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 *
 */
public class HTMLQuestionsMySQL extends HTMLQuestionsDAO {

	@Override
	public Map<Integer, HtmlQuestion> loadQuestions() {
		Map<Integer, HtmlQuestion> result = new HashMap<>();
		
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(HTMLQuestionDBConfig.SELECT_ALL);
			try (ResultSet rset = stmt.executeQuery()) {
				while (rset.next()) {
					int id = rset.getInt("id");
					String title = rset.getString("title");
					String text = rset.getString("text");
					Timestamp start_date = rset.getTimestamp("start_date");
					Timestamp end_date = rset.getTimestamp("end_date");
					int min_level = rset.getInt("min_level");
					int max_level = rset.getInt("max_level");
					Race race = Race.valueOf(rset.getString("race"));
					PlayerClass playerClass = PlayerClass.valueOf(rset.getString("player_class"));
					Gender gender = Gender.valueOf(rset.getString("gender"));
					HTMLVisibleType type = HTMLVisibleType.valueOf(rset.getString("type"));
					boolean enable = BooleanUtils.toBoolean(rset.getInt("enable"));
					HtmlQuestion question = new HtmlQuestion(id, title, text, start_date, end_date, playerClass, race,  min_level, max_level,  gender, enable, type);
					result.put(id, question);
				}
			}
		}
		catch (SQLException e) {
			LoggerManager.error("Error HTMLQuestionsMySQL.loadQuestions", e, LoggerType.CONSOLE);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
		return result;
	}

}
