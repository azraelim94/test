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
public class EngulfedOphidianBridgeService extends PeriodicInstance {
	
	private EngulfedOphidianBridgeService() {
		super(AutoGroupConfig.ENGULFED_OB_ENABLE, AutoGroupConfig.ENGULFED_OB_TIMES, AutoGroupConfig.ENGULFED_OB_TIMER, new byte[] {108}, (byte) 60, (byte) 66);
	}

    @Override
	protected void onSendEntry(Player player, byte maskId) {
        PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401947));
    }

	public static EngulfedOphidianBridgeService getInstance() {
		return EngulfedOphidianBridgeServiceHolder.INSTANCE;
	}
	
	private static class EngulfedOphidianBridgeServiceHolder {
		private static final EngulfedOphidianBridgeService INSTANCE = new EngulfedOphidianBridgeService();
	}
}
