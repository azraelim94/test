/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services;

import org.lightning.digital.game.configs.main.PremiumConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.login.LoginServer;
import org.lightning.digital.game.network.login.serverpackets.SM_PREMIUM_UPDATE;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PrivilegesService {

	private static final Logger log = LoggerFactory.getLogger(PrivilegesService.class);
	private static final PrivilegesService instance = new PrivilegesService();

	private static int REWARD_RATE = 25;
	
	public static PrivilegesService getInstance() {
		return instance;
	}
	
	public PrivilegesService() {
		log.info("[PremiumService]: load service.");
	}
	
	public void onPlayerLogin(Player player) {
		if (!player.isPremium()) {
			return;
		}
		setPremiumBuff(player);
	}
	
	public void onPlayerLogOut(Player player) {
		removePremiumBuff(player);
	}
	
	public int setPremiunTemperinChance(Player player, int base) {
		if (!player.isPremium() && !PremiumConfig.TEMPERING_ACCESSORIES_ENABLED)
			return base;
		else
			return base + PremiumConfig.TEMPERING_ACCESSORIES_CHANCE;
	}
	
	public int setPremiunTemperinPlumeChance(Player player, int base) {
		if (!player.isPremium() && !PremiumConfig.TEMPERING_PLUME_ENABLED)
			return base;
		else
			return base + PremiumConfig.TEMPERING_PLUME_CHANCE;
	}
	
	public void setPremiumBuff(Player player) {
		if (!player.isPremium() && !PremiumConfig.BUFF_ENABLED) {
			return;
		} 
		SkillEngine.getInstance().applyEffectDirectly(PremiumConfig.BUFF_ID, player, player, 86400000);
	}
	
	public void removePremiumBuff(Player player) {
		if (!player.isPremium()) {
			return;
		} 
		player.getEffectController().removeEffect(PremiumConfig.BUFF_ID);
	}

	public static int getREWARD_RATE() {
		return REWARD_RATE;
	}
	
	public void onEnterWorld(Player player) {
		if (!player.isPremium() && player.getPlayerAccount().getPremiumEndTime() == 0) {
			return;
		}
		
		if (player.getPlayerAccount().getPremiumEndTime() == 0 && player.getPlayerAccount().isPremium()) {
			log.error("[PremiumService]: Premum end time = 0. AccountID: " + player.getPlayerAccount().getId());
			return;
		}
		if (System.currentTimeMillis() >= player.getPlayerAccount().getPremiumEndTime()) {
			LoginServer.getInstance().sendPacket(new SM_PREMIUM_UPDATE(player.getPlayerAccount().getId(), player.getObjectId()));
			log.info("[PremiumService]: Premium disable. AccountID: " + player.getPlayerAccount().getId());
		}
	}
}
