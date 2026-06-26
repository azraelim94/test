package org.lightning.digital.game.database.dao;

import java.util.List;

import org.lightning.digital.game.model.gameobjects.BrokerItem;

import com.aionemu.commons.database.IDFactoryAwareDAO;

public abstract class BrokerDAO implements IDFactoryAwareDAO {

	public abstract List<BrokerItem> loadBroker();

	public abstract boolean store(BrokerItem brokerItem);

	public abstract boolean preBuyCheck(int itemForCheck);

	@Override
	public final String getClassName() {
		return BrokerDAO.class.getName();
	}
}
