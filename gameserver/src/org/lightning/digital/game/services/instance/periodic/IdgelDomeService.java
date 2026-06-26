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
 * @author Ritsu
 */
public class IdgelDomeService extends PeriodicInstance {
	
	private IdgelDomeService() {
		super(AutoGroupConfig.IDGEL_DOME_ENABLE, AutoGroupConfig.IDGEL_DOME_TIMES, AutoGroupConfig.IDGEL_DOME_TIMER, new byte[] {111}, (byte) 60, (byte) 66);
	}
   
	@Override
	protected void onSendEntry(Player player, byte maskId) {
        PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402192));
    }
   
	private static class SingletonHolder {
		protected static final IdgelDomeService instance = new IdgelDomeService();
	}

	public static IdgelDomeService getInstance() {
		return SingletonHolder.instance;
	}
}
