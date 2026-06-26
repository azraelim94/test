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
package org.lightning.digital.game.model.gameobjects.player;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PortalCooldownsDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.network.aion.serverpackets.SM_INSTANCE_INFO;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ATracer
 */
public class PortalCooldownList {

	private Player owner;
	private Map<Integer, PortalCooldown> portalCooldowns;
	
	/**
	 * @param owner
	 */
	PortalCooldownList(Player owner) {
		this.owner = owner;
	}

	/**
	 * @param worldId
	 ** @return
	 */
	public boolean isPortalUseDisabled(int worldId) {
		if (portalCooldowns == null || !portalCooldowns.containsKey(worldId))
			return false;

		PortalCooldown coolDown = portalCooldowns.get(worldId);
		if (coolDown == null)
			return false;

		if (coolDown.getReuseTime() < System.currentTimeMillis()) {
			portalCooldowns.remove(worldId);
			return false;
		}
		
		if (coolDown.getEnterCount() < DataManager.INSTANCE_COOLTIME_DATA.getInstanceMaxCountByWorldId(worldId)) {
			return false;
		}

		return true;
	}

	/**
	 * @return
	 */
	public boolean hasCooldowns() {
		return portalCooldowns != null && portalCooldowns.size() > 0;
	}
	
	public long getPortalCooldownTime(int worldId) {
		if (portalCooldowns == null || !portalCooldowns.containsKey(worldId))
			return 0;
		long coolDown = portalCooldowns.get(worldId).getReuseTime();
		
		if (coolDown < System.currentTimeMillis()) {
			portalCooldowns.remove(worldId);
			return 0;
		}

		return coolDown;
	}
	
	public PortalCooldown getPortalCooldown(int worldId) {
		if (portalCooldowns == null || !portalCooldowns.containsKey(worldId))
			return null;

		return portalCooldowns.get(worldId);
	}

	public Map<Integer, PortalCooldown> getPortalCoolDowns() {
		return portalCooldowns;
	}

	public void setPortalCoolDowns(Map<Integer, PortalCooldown> portalCoolDowns) {
		this.portalCooldowns = portalCoolDowns;
	}

	/**
	 * @param worldId
	 * @param time
	 */
	public void addPortalCooldown(int worldId, long useDelay) {
		if (portalCooldowns == null) {
			portalCooldowns = new HashMap<>();
		}
		PortalCooldown portalCooldown = portalCooldowns.get(worldId);
		if(portalCooldown == null) {
			portalCooldown = new PortalCooldown(worldId, useDelay, 0);
		}
		portalCooldown.increaseEnterCount();
		portalCooldowns.put(worldId, portalCooldown);
		
		MySQLDataBaseLoader.get(PortalCooldownsDAO.class).storePortalCooldowns(owner);

		if (owner.isInTeam()) {
			owner.getCurrentTeam().sendPacket(new SM_INSTANCE_INFO(owner, worldId));
		}
		else {
		  PacketSendUtility.sendPacket(owner, new SM_INSTANCE_INFO(owner, worldId));
		}
	}

	/**
	 * @param worldId
	 */
	public void removePortalCoolDown(int worldId) {
		if (portalCooldowns != null) {
			portalCooldowns.remove(worldId);
		}
	}

	/**
	 * @return
	 */
	public int size() {
		return portalCooldowns != null ? portalCooldowns.size() : 0;
	}

}
