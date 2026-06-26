/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package org.lightning.digital.game.services.instance.periodic;

import org.lightning.digital.game.configs.main.AutoGroupConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 *
 * @author Tibald
 */
public class IronWallFrontService extends PeriodicInstance {
	
	private IronWallFrontService() {
		super(AutoGroupConfig.IRON_WALL_FRONT_ENABLE, AutoGroupConfig.IRON_WALL_FRONT_TIMES, AutoGroupConfig.IRON_WALL_FRONT_TIMER, new byte[] {109}, (byte) 60, (byte) 66);
	}
   
	@Override
	protected void onSendEntry(Player player, byte maskId) {
        PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402032));
    }
   
	private static class SingletonHolder {
		protected static final IronWallFrontService instance = new IronWallFrontService();
	}

	public static IronWallFrontService getInstance() {
		return SingletonHolder.instance;
	}
}
