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
package org.lightning.digital.game.database.dao;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.html.HtmlQuestion;

import com.aionemu.commons.database.DAO;

/**
 * @author WeRn
 *
 */
public abstract class HTMLQuestionsUsageDAO implements DAO {
	
	public abstract boolean checkPlayer(int playerId, int questionId);
	
	public abstract boolean checkAccount(int accountId, int questionId);
	
	public abstract void sendUse(Player player, HtmlQuestion question, String answer);

	@Override
	public final String getClassName() {
		return HTMLQuestionsUsageDAO.class.getName();
	}

}
