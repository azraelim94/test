package org.lightning.digital.game.database.dao;

import java.util.List;

import org.lightning.digital.game.model.templates.rewards.RewardEntryItem;

import com.aionemu.commons.database.DAO;

/**
 * @author KID
 */
public abstract class RewardServiceDAO implements DAO {

	@Override
	public final String getClassName() {
		return RewardServiceDAO.class.getName();
	}

	public abstract List<RewardEntryItem> getAvailable(int playerId);

	public abstract void uncheckAvailable(List<Integer> ids);
}