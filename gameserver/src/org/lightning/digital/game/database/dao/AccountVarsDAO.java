package org.lightning.digital.game.database.dao;

import java.util.Map;

import com.aionemu.commons.database.DAO;

/**
 * @author ViAl
 * 
 */
public abstract class AccountVarsDAO implements DAO {
	@Override
	public String getClassName() {
		return AccountVarsDAO.class.getName();
	}
	
	public abstract Map<String, Object> load(final int accountId);
	public abstract boolean set(final int accountId, final String key, final Object value);
	public abstract boolean remove(final int accountId, final String key);
}
