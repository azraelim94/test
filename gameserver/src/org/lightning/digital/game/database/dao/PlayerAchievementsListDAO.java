package org.lightning.digital.game.database.dao;

import org.lightning.digital.game.model.gameobjects.player.AchievementsStateList;
import org.lightning.digital.game.model.gameobjects.player.Player;

import com.aionemu.commons.database.DAO;

/**
 *
 * @author Source
 */
public abstract class PlayerAchievementsListDAO implements DAO {

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String getClassName() {
		return PlayerAchievementsListDAO.class.getName();
	}

	/**
	 * @param playerId
	 * @return AchievementStateList
	 */
	public abstract AchievementsStateList load(final Player player);

	/**
	 * @param Player
	 */
	public abstract void store(final Player player);

}
