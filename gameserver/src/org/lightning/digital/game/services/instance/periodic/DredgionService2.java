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

import java.util.Iterator;

import org.lightning.digital.game.configs.main.AutoGroupConfig;
import org.lightning.digital.game.model.autogroup.AutoGroupType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_AUTO_GROUP;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.bg.BgWindow;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 *
 * @author xTz
 */
public class DredgionService2 extends PeriodicInstance {

	private final byte maskLvlGradeC = 1, maskLvlGradeB = 2, maskLvlGradeA = 3;

	public DredgionService2() {
		super(AutoGroupConfig.DREDGION2_ENABLE, AutoGroupConfig.DREDGION_TIMES, AutoGroupConfig.DREDGION_TIMER, new byte[] {1, 2, 3}, (byte) 45, (byte) 66);
	}

	@Override
	public void startRegistration() {
		this.registerAvailable = true;
		startUnregisterTask();
		Iterator<Player> iter = World.getInstance().getPlayersIterator();
		while (iter.hasNext()) {
			Player player = iter.next();
			if (player.getLevel() > minLevel && player.getLevel() <= maxLevel) {
				for (byte maskId : this.maskIds) {
					AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
					PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), getInstanceMaskId(player) != maskId));
					onSendEntry(player, maskId);
				}
			}
		}
	}

	@Override
	protected void onSendEntry(Player player, byte maskId) {
		switch (maskId) {
			case maskLvlGradeC:
				if (getInstanceMaskId(player) == maskId)
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_OPEN_IDAB1_DREADGION);
				break;
			case maskLvlGradeB:
				if (getInstanceMaskId(player) == maskId)
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_OPEN_IDDREADGION_02);
				break;
			case maskLvlGradeA:
				if (getInstanceMaskId(player) == maskId)
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_OPEN_IDDREADGION_03);
				break;
		}
	}

	public byte getInstanceMaskId(Player player) {
		int level = player.getLevel();
		if (level < minLevel || level >= maxLevel) {
			return 0;
		}
		if (level < 51) {
			return this.maskLvlGradeC;
		}
		else if (level < 56) {
			return this.maskLvlGradeB;
		}
		else {
			return this.maskLvlGradeA;
		}
	}

	@Override
	public void showWindow(Player player) {
		int maskId = getInstanceMaskId(player);
		if (maskId == 0) {
			return;
		}
		if (!this.playersWithCooldown.contains(player.getObjectId())) {
			AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, 0));
		}
	}

	private static class SingletonHolder {
		protected static final DredgionService2 instance = new DredgionService2();
	}

	public static DredgionService2 getInstance() {
		return SingletonHolder.instance;
	}

}
