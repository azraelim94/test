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

import java.util.Iterator;
import java.util.concurrent.Future;

import javolution.util.FastList;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.autogroup.AutoGroupType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_AUTO_GROUP;
import org.lightning.digital.game.services.AutoGroupService;
import org.lightning.digital.game.services.custom.bg.BgWindow;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.services.CronService;

/**
 * @author ViAl
 *
 */
public abstract class PeriodicInstance {

	protected static final Logger log = LoggerFactory.getLogger(PeriodicInstance.class);
	//required properties
	protected boolean isEnabled;
	protected byte[] maskIds;
	protected byte minLevel = 45;
	protected byte maxLevel = 66;
	protected String startExpression;
	protected long registrationPeriod;
	//inner variables
	protected boolean registerAvailable;
	protected FastList<Integer> playersWithCooldown;
	protected Future<?> unregisterTask;

	public PeriodicInstance(boolean isEnabled, String startExpression, long regPeriod, byte[] maskIds, byte minLevel, byte maxLevel) {
		this.isEnabled = isEnabled;
		this.startExpression = startExpression;
		this.registrationPeriod = regPeriod;
		this.maskIds = maskIds;
		this.minLevel = minLevel;
		this.maxLevel = maxLevel;
		this.registerAvailable = false;
		this.playersWithCooldown = new FastList<Integer>();
	}

	public void initIfEnabled() {
		if (this.isEnabled) {
			String[] times = this.startExpression.split("\\|");
			for (String cron : times) {
				CronService.getInstance().schedule(() -> {
					startRegistration();
				}, cron);
				log.info("Scheduled " + this.getClass().getSimpleName() + ": based on cron expression: " + cron + " Duration: " + this.registrationPeriod + " in minutes");
			}
		}
	}

	public void startRegistration() {
		this.registerAvailable = true;
		startUnregisterTask();
		Iterator<Player> iter = World.getInstance().getPlayersIterator();
		while (iter.hasNext()) {
			Player player = iter.next();
			if (player.getLevel() > minLevel && player.getLevel() <= maxLevel) {
				for (byte maskId : this.maskIds) {
					AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
					PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
					onSendEntry(player, maskId);
				}
			}
		}
	}

	protected void onSendEntry(Player player, byte maskId) {
	}

	public void stopRegistration() {
		registerAvailable = false;
		playersWithCooldown.clear();
		for (byte maskId : this.maskIds)
			AutoGroupService.getInstance().unRegisterInstance(maskId);
		Iterator<Player> iter = World.getInstance().getPlayersIterator();
		while (iter.hasNext()) {
			Player player = iter.next();
			if (player.getLevel() > minLevel && player.getLevel() <= maxLevel) {
				for (byte maskId : this.maskIds) {
					AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
					PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), true));
				}
			}
		}
		if (this.unregisterTask != null) {
			this.unregisterTask.cancel(false);
			this.unregisterTask = null;
		}
	}

	public boolean isEnterAvailable(Player player) {
		return registerAvailable && player.getLevel() > minLevel && player.getLevel() <= maxLevel;
	}

	public boolean isRegisterAvailable() {
		return registerAvailable;
	}

	public void addCooldown(Player player) {
		this.playersWithCooldown.add(player.getObjectId());
	}

	public boolean hasCooldown(Player player) {
		return this.playersWithCooldown.contains(player.getObjectId());
	}

	public void showWindow(Player player) {
		if (!this.playersWithCooldown.contains(player.getObjectId())) {
			for (byte maskId : this.maskIds) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, 0));
			}
				
		}
	}

	public byte[] getMaskIds() {
		return maskIds;
	}

	public byte getMinLevel() {
		return minLevel;
	}

	public byte getMaxLevel() {
		return maxLevel;
	}

	protected void startUnregisterTask() {
		this.unregisterTask = ThreadPoolManager.getInstance().schedule(() -> {
			stopRegistration();
		}, this.registrationPeriod * 60 * 1000);
	}

}
