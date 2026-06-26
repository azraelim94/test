package org.lightning.digital.game.database.dao;

import java.util.Map;

import org.lightning.digital.game.engines.events.models.EventPortalCooldown;
import org.lightning.digital.game.model.gameobjects.player.Player;

import com.aionemu.commons.database.DAO;

/**
 * @author WeRn
 * 
 */
public abstract class EventPortalCooldownsDAO implements DAO {

	public abstract Map<Integer, EventPortalCooldown> load(Player player);

	public abstract void create(Player player, int eventId, long reuseTime, int enterCount);
	
	public abstract void delete(Player player, int cooldownId);
	
	public abstract void updateEnterCount(Player player, int cooldownId);
	
	@Override
	public final String getClassName() {
		return EventPortalCooldownsDAO.class.getName();
	}
}
