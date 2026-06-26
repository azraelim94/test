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
package org.lightning.digital.game.configs.database;

import com.aionemu.commons.configuration.Property;

/**
 * @author WeRn
 *
 */
public class HTMLQuestionUsageDBConfig {

	@Property(key = "htmlquestionsusage.db.select.player.check", defaultValue = "SELECT count(player_id) as cnt FROM html_questions_usage WHERE player_id=? AND question_id=?;")
	public static String SELECT_PLAYER_CHECK;
	
	@Property(key = "htmlquestionsusage.db.select.account.check", defaultValue = "SELECT count(account_id) as cnt FROM html_questions_usage WHERE account_id=? AND question_id=?;")
	public static String SELECT_ACCOUNT_CHECK;
	
	@Property(key = "htmlquestionsusage.db.insert.usage", defaultValue = "INSERT INTO html_questions_usage (player_id, account_id, question_id, text, date) VALUES (?,?,?,?,?);")
	public static String INSERT_USAGE;
}
