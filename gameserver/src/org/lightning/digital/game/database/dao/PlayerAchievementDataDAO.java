package org.lightning.digital.game.database.dao;

import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;

import com.aionemu.commons.database.DAO;

/**
 *
 * @author Source
 */
public abstract class PlayerAchievementDataDAO implements DAO {

	public abstract void load();

	public abstract void store(Player player);

	public abstract void storeTask(int playerId, int score, int access, PersistentState state);

	@Override
	public String getClassName() {
		return PlayerAchievementDataDAO.class.getName();
	}

}
