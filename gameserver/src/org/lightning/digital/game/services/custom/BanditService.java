/*
 * This file is part of Lightning-Digital <aion.lightning-digital.org>.
 *
 *  Lightning-Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning-Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services.custom;

import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_MOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.models.InstanceType;

/**
 * @author WeRn
 *
 */
public class BanditService {

	private Future<?> scheduleCanBandit;

	public BanditService() {
		LoggerManager.info("[BanditService]: load service.", LoggerType.CONSOLE);
	}

	private boolean isEnabled() {
		return PvpServerConfig.BANDIT_SERVICE_ENABLED;
	}

	public void onEnterWorld(Player player) {
		canBanditStatus(player);
	}

	public void onLeaveWorld(Player player) {
		canBanditStatus(player);
	}

	public void onLogOut(Player player) {
		canBanditStatus(player);
	}

	public void onLogin(Player player) {
		canBanditStatus(player);
	}

	public void onEnterZone(Player player, ZoneInstance zone) {
	}

	public void onLeaveZone(Player player, ZoneInstance zone) {
	}

	public void onDie(Player player) {
		canScheduleBanditTask(player);
		canBanditStatus(player);
	}

	public void setBandit(Player player) {
		if (!isEnabled()) {
			return;
		}
		player.setBandit(true);
		player.clearKnownlist();
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		PacketSendUtility.sendPacket(player,
				new SM_MOTION(player.getObjectId(), player.getMotions().getActiveMotions()));
		player.updateKnownlist();
		setscheduleCanBandit(player);
		TranslationService.getInstance().sendColorMessage(player, Color.PINK,
				"Вы стали бандитом - все персонажи враждебны Вам.",
				"You have become a bandit - all the characters are hostile to You.");
	}

	public void setscheduleCanBandit(Player player) {
		this.scheduleCanBandit = ThreadPoolManager.getInstance().schedule(() -> {
			canBanditStatus(player);
			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Время режима Бандит истекло.",
					"Bandit mode has expired.");
		}, 50 * 60 * 1000);
	}

	public void canScheduleBanditTask(Player player) {
		if (isBandit(player) && this.scheduleCanBandit != null) {
			this.scheduleCanBandit.cancel(true);
			this.scheduleCanBandit = null;
		}
	}

	public boolean isBandit(Player player) {
		return player.isBandit();
	}

	public void canBanditStatus(Player player) {
		if (player == null || !isBandit(player)) {
			return;
		}
		player.setBandit(false);
		player.clearKnownlist();
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		PacketSendUtility.sendPacket(player,
				new SM_MOTION(player.getObjectId(), player.getMotions().getActiveMotions()));
		player.updateKnownlist();
		TranslationService.getInstance().sendColorMessage(player, Color.RED, "Режим Бандита деактивирован.");
	}

	public void setBanditStatus(Player player) {
		if (!isEnabled()) {
			return;
		}
		if (player == null) {
			return;
		}
		if (isBandit(player)) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED,
					"Невозможно использовать - Вы уже имеете статус Бандита.");
			return;
		}
		if (player.isInTeam() || player.isInLeague()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED,
					"Невозможно использовать Бандита пока Вы находитесь в группе/альянсе/союзе.");
			return;
		}
		if (player.getPosition().getWorldMapInstance().getInstanceType() == InstanceType.PVP) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED,
					"Невозможно использовать вне OW/RvR локаций.");
			return;
		}
		if (player.isInInstance() && !player.getPosition().getWorldMapInstance().isPVPInstance()) {
			TranslationService.getInstance().sendColorMessage(player, Color.RED,
					"Невозможно использовать находясь в инстансах.");
			return;
		}
//		if(player.isInsideZone(ZoneName.get("SETTLERS_CAMPSITE_220050000")) || player.isInsideZone(ZoneName.get("BUBU_VILLAGE_220050000"))) {
//			TranslationService.getInstance().sendColorMessage(player, Color.RED, "Невозможно использовать находясь в зонах респавнов рас.");
//			return;
//		}
	}

	/**
	 * @param player
	 * @param lastAttacker
	 */
	public boolean onDie(Player player, Creature lastAttacker) {
		if (!isEnabled()) {
			return false;
		}
		if (player.getAggroList().getMostPlayerDamage() != null)
			lastAttacker = player.getAggroList().getMostPlayerDamage();
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
				player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		if (lastAttacker instanceof Player) {
			Player killer = (Player) lastAttacker;
			if (checkHWID(player, ((Player) lastAttacker)) && checkMAC(player, ((Player) lastAttacker))
					&& checkIP(player, ((Player) lastAttacker))) {
				onPlayerKill(killer, player);
			}
		} else if (lastAttacker.getMaster() instanceof Player) {
			Player killer = (Player) lastAttacker.getMaster();
			if (checkHWID(player, killer) && checkMAC(player, killer) && checkIP(player, killer)) {
				onPlayerKill(killer, player);
			}
		}
		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
		return true;
	}

	public void onPlayerKill(Player killer, Player victim) {
		if (PvpService.getInstance().getKillsFor(killer.getObjectId(), victim.getObjectId()) < 50) {
			PvpService.getInstance().doReward(victim);
		}
	}

	public boolean checkHWID(Player a, Player b) {
		if (a.getClientConnection() == null || b.getClientConnection() == null)
			return true;
		if (a.getClientConnection().getHddSerial() == null || b.getClientConnection().getHddSerial() == null)
			return true;
		if (a.getClientConnection().getHddSerial().equals(b.getClientConnection().getHddSerial()))
			return false;
		else
			return true;
	}

	public boolean checkMAC(Player a, Player b) {
		if (a.getClientConnection() == null || b.getClientConnection() == null)
			return true;
		if (a.getClientConnection().getMacAddress() == null || b.getClientConnection().getMacAddress() == null)
			return true;
		if (a.getClientConnection().getMacAddress().equals(b.getClientConnection().getMacAddress()))
			return false;
		else
			return true;
	}

	public boolean checkIP(Player a, Player b) {
		if (a.getClientConnection() == null || b.getClientConnection() == null)
			return true;
		if (a.getClientConnection().getIP() == null || b.getClientConnection().getIP() == null)
			return true;
		if (a.getClientConnection().getIP().equals(b.getClientConnection().getIP()))
			return false;
		else
			return true;
	}

	public static final BanditService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final BanditService instance = new BanditService();
	}
}