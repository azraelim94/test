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
package org.lightning.digital.game.services.teleport;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.hotspot.HotspotTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_BIND_POINT_TELEPORT;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemPacketService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;


/**
 * @author ViAl
 *
 */
public class BindPointTeleportService {
	private static final int COOLDOWN_IN_SECONDS = 600; //10 mins
	/**
	 * player id - cooldown
	 */
	private static final Map<Integer, Cooldown> cooldowns = new HashMap<Integer, Cooldown>();
	
	public static void onLogin(Player player) {
		Cooldown cooldown = getCooldown(player);
		if(cooldown != null && cooldown.getTimeLeft() > 0)
			PacketSendUtility.sendPacket(player, new SM_BIND_POINT_TELEPORT(3, player.getObjectId(), cooldown.getLocId(), cooldown.getTimeLeft()));
	}
	
	public static void teleport(Player player, int locId, long kinah) {
		HotspotTemplate hotspot = DataManager.HOTSPOT_DATA.getHotspotTemplateById(locId);
		if (hotspot == null) {
			AuditLogger.info(player, "Try to use null Hotspot #" + locId);
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CANNOT_MOVE_TO_AIRPORT_NO_ROUTE);
			return;
		}
		final long price = computePrice(player, hotspot, kinah);
		
		if(!checkRequirements(player, hotspot, price))
			return;
		
		if (player.getInstanceId() > 1) {
			TranslationService.getInstance().sendMessage(player, 
					"Нельзя использовать в этой локации.",
					"Can't use in Open World location");
			return;
		}

		PacketSendUtility.broadcastPacket(player, new SM_BIND_POINT_TELEPORT(1, player.getObjectId(), locId, 0), true);

		player.getController().addTask(TaskId.SKILL_USE, ThreadPoolManager.getInstance().schedule(() -> {
			if (!player.getInventory().tryDecreaseKinah(price, ItemPacketService.ItemUpdateType.DEC_KINAH_FLY)) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CANNOT_MOVE_TO_AIRPORT_NOT_ENOUGH_FEE);
				return;
			}
			addCooldown(player, locId);
			PacketSendUtility.broadcastPacket(player, new SM_BIND_POINT_TELEPORT(3, player.getObjectId(), locId, COOLDOWN_IN_SECONDS), true);
			TeleportService2.teleportTo(player, hotspot.getWorldId(), hotspot.getX(), hotspot.getY(), hotspot.getZ());
		}, 10000));
	}
	
	public static void cancelTeleport(Player player, int locId) {
		player.getController().cancelTask(TaskId.SKILL_USE);
		PacketSendUtility.broadcastPacket(player, new SM_BIND_POINT_TELEPORT(2, player.getObjectId(), locId, 0), true);
	}
	
	private static long computePrice(Player player, HotspotTemplate hotspot, long kinah) {
		long price = kinah > hotspot.getPrice() ? kinah : hotspot.getPrice();
		if (player.getController().isHiPassInEffect() || price < 1)
			price = 1;
		return price;
	}
	
	private static boolean checkRequirements(Player player, HotspotTemplate hotspot, long price) {
		if (player.getWorldId() != hotspot.getWorldId()) {
			AuditLogger.info(player, "Try to use Hotspot #" + hotspot.getId()
					+ " from not native start world " + player.getWorldId() + ". expected " + hotspot.getWorldId());
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CANNOT_MOVE_TO_AIRPORT_NO_ROUTE);
			return false;
		}
		if(!(player.getRace() == Race.PC_ALL) && player.getRace() != hotspot.getRace() && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE){
			AuditLogger.info(player, "Try to use Hotspot #" + hotspot.getId()
					+ " from race " + player.getRace() + ". expected " + hotspot.getRace());
			return false;	
		}
		if(player.getInventory().getKinah() < price) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CANNOT_MOVE_TO_AIRPORT_NOT_ENOUGH_FEE);
			return false;
		}
		Cooldown cooldown = getCooldown(player);
		if(cooldown != null && cooldown.getTimeLeft() > 0) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_FLYING_TIME_NOT_READY);
			return false;
		}
		
		return true;
	}
	
	private static void addCooldown(Player player, int locId) {
		long cooldown = System.currentTimeMillis() + COOLDOWN_IN_SECONDS * 1000;
		cooldowns.put(player.getObjectId(), new Cooldown(locId, cooldown));
	}
	
	private static Cooldown getCooldown(Player player) {
		return cooldowns.get(player.getObjectId());
	}
	
	private static class Cooldown {
		int locId;
		long cdEnd;
		
		protected Cooldown(int locId, long cdEnd) {
			this.locId = locId;
			this.cdEnd = cdEnd;
		}

		protected int getLocId() {
			return locId;
		}
		
		protected int getTimeLeft() {
			int estimated = (int) ((cdEnd - System.currentTimeMillis()) / 1000);
			if(estimated > 0)
				return estimated;
			else 
				return 0;
		}
	}
	
}
