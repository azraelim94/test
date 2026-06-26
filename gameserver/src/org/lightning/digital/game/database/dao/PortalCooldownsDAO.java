package org.lightning.digital.game.database.dao;

import org.lightning.digital.game.model.gameobjects.player.Player;

import com.aionemu.commons.database.DAO;

public abstract class PortalCooldownsDAO implements DAO {

	/**
	 * Returns unique identifier for PortalCooldownsDAO
	 * 
	 * @return unique identifier for PortalCooldownsDAO
	 */
	@Override
	public final String getClassName() {
		return PortalCooldownsDAO.class.getName();
	}

	/**
	 * @param player
	 */
	public abstract void loadPortalCooldowns(Player player);

	/**
	 * @param player
	 */
	public abstract void storePortalCooldowns(Player player);

}
