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

import java.util.Map;

import org.lightning.digital.game.model.challenge.ChallengeTask;
import org.lightning.digital.game.model.templates.challenge.ChallengeType;

import com.aionemu.commons.database.DAO;


/**
 * @author ViAl
 *
 */
public abstract class ChallengeTasksDAO implements DAO {

	public abstract Map<Integer, ChallengeTask> load(int ownerId, ChallengeType type);
	
	public abstract void storeTask(ChallengeTask task);
	
	@Override
	public String getClassName() {
		return ChallengeTasksDAO.class.getName();
	}

}
