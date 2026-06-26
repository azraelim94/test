/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services.instance.periodic;

import org.lightning.digital.game.configs.main.AutoGroupConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 *
 * @author xTz
 */
public class KamarBattlefieldService extends PeriodicInstance {
	
	private KamarBattlefieldService() {
		super(AutoGroupConfig.KAMAR_ENABLE, AutoGroupConfig.KAMAR_TIMES, AutoGroupConfig.KAMAR_TIMER, new byte[] {107}, (byte) 60, (byte) 66);
	}

    @Override
	protected void onSendEntry(Player player, byte maskId) {
        PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401730));
    }
 
	private static class SingletonHolder {
		protected static final KamarBattlefieldService instance = new KamarBattlefieldService();
	}

	public static KamarBattlefieldService getInstance() {
		return SingletonHolder.instance;
	}
}
