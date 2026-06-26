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
package org.lightning.digital.game.services.instance.periodic;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.configs.main.AutoGroupConfig;
import org.lightning.digital.game.model.autogroup.AutoGroupType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_AUTO_GROUP;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.Util;



/**
 * @author ViAl
 *
 */
public class PeriodicInstanceManager {
	/**
	 * InstanceMaskID - Service
	 */
	private Map<Byte, PeriodicInstance> services;
	
	private PeriodicInstanceManager() {
		this.services = new HashMap<Byte, PeriodicInstance>();
		if (AutoGroupConfig.AUTO_GROUP_ENABLE) {
			Util.printSection("Dredgion");
			DredgionService2.getInstance().initIfEnabled();
			registerInstance(DredgionService2.getInstance());
			Util.printSection("Kamar");
			KamarBattlefieldService.getInstance().initIfEnabled();
			registerInstance(KamarBattlefieldService.getInstance());
			Util.printSection("Engulfed OB");
			EngulfedOphidianBridgeService.getInstance().initIfEnabled();
			registerInstance(EngulfedOphidianBridgeService.getInstance());
			Util.printSection("Iron Wall Front");
			IronWallFrontService.getInstance().initIfEnabled();
			registerInstance(IronWallFrontService.getInstance());
			Util.printSection("Idgel Dome");
			IdgelDomeService.getInstance().initIfEnabled();
			registerInstance(IdgelDomeService.getInstance());
		}
	}
	
	public void registerInstance(PeriodicInstance instance) {
		for(byte maskId : instance.getMaskIds()) {
			this.services.put(maskId, instance);
		}
	}
	
	public void handleRequest(Player player, byte maskId) {
		if(this.services.containsKey(maskId)) {
			PeriodicInstance instance = this.services.get(maskId);
			instance.showWindow(player);
		}
		else {
			AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, 0));
		}
	}
	
	public static PeriodicInstanceManager getInstance() {
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder {
		private static final PeriodicInstanceManager INSTANCE = new PeriodicInstanceManager();
	}

}
