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
package org.lightning.digital.game.handlers.events.rvr;

import org.lightning.digital.game.configs.main.GroupConfig;
import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.EventType;
import org.lightning.digital.game.engines.events.models.rating.EventRatingType;
import org.lightning.digital.game.engines.events.models.rating.RatingType;
import org.lightning.digital.game.engines.events.services.KillerSerisService;
import org.lightning.digital.game.engines.events.services.PlayerEventRatingService;
import org.lightning.digital.game.engines.events.services.TeamKillerSerisService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
@EventID(7000)
public class RaceVsRaceEventHandler_7000 extends GeneralEventHandler {

	protected int RATING_SHOW_INTERVAL = 2 * 60 * 1000;
	protected int INVUL_SKILL_ID = 19145;
	protected int INVUL_SKILL_DURATION = 5000;
	private KillerSerisService killerSeries;
	private TeamKillerSerisService teamKillersSeries;
	
	@Override
	public void onEventCreate(final WorldMapInstance instance) {
		super.onEventCreate(instance);
		super.openAllDoors();
//		super.setRatingPoints(new PlayerEventRatingService(RatingType.ABYSS, EventRatingType.PLAYER, instance, eventTemplate, 2, EventType.RVR));
		this.killerSeries = new KillerSerisService(instance);
		this.teamKillersSeries = new TeamKillerSerisService(instance);
		startEvent();
	}
	
	protected void startEvent() {
		ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendTranslationMessage(player, 100020);
			}
			super.spawnEventObject(257004, 2080.8813f, 1392.2548f, 427.37604f, (byte) 69, 0, 0);
			super.spawnEventObject(257005, 2071.1296f, 1386.6287f, 427.526f, (byte) 9, 0, 0);
		}, 5 * 60 * 1000);
	}

	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
//		super.getRatingPoints().sendTimer(player, false);
	}
	
	@Override
	public void onLeaveEvent(final Player player) {
		super.onLeaveEvent(player);
//		super.getRatingPoints().sendTimer(player, true);
		this.killerSeries.resetKills(player);
		this.teamKillersSeries.resetKills(player);
	}
	
	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		switch(npc.getNpcId()) {
			case 257004:
				Npc asmoLord = instance.getNpc(257005);
				asmoLord.getController().onDelete();
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100021);
				}
				for (Player player : instance.getPlayersInside()) {
					if (player.getRace() != Race.ELYOS) {
						continue;
					}
					if (npc.getAggroList().getPlayerDamage(player) < 30000) {
						continue;
					}
//					if (points.getPlayerAp(player.getObjectId()) < 10000) {
//						continue;
//					}
					if(MathUtil.getDistance(player, npc) > GroupConfig.GROUP_MAX_DISTANCE)
						continue;
					
					log.info(player.getName()+ " got reward for RvR RAID Boss");
					ItemService.addItem(player, 186000325, 200);
					ItemService.addItem(player, 186000177, 200);
				}
				break;
			case 257005:
				Npc elyLord = instance.getNpc(257004);
				elyLord.getController().onDelete();
				for (Player player: instance.getPlayersInside()) {
					TranslationService.getInstance().sendTranslationMessage(player, 100022);
				}
				for (Player player : instance.getPlayersInside()) {
					if (player.getRace() != Race.ELYOS) {
						continue;
					}
					if (npc.getAggroList().getPlayerDamage(player) < 30000) {
						continue;
					}
//					if (points.getPlayerAp(player.getObjectId()) < 10000) {
//						continue;
//					}
					if(MathUtil.getDistance(player, npc) > GroupConfig.GROUP_MAX_DISTANCE)
						continue;
					log.info(player.getName()+ " got reward for RvR RAID Boss");
					ItemService.addItem(player, 186000325, 200);
					ItemService.addItem(player, 186000177, 200);
				}
				break;
		}
	}
	
	@Override
	public boolean onDie(Player victim, Creature lastAttacker) {
		if(victim.getAggroList().getMostPlayerDamage() != null)
			lastAttacker = victim.getAggroList().getMostPlayerDamage();
		PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0, victim.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		Player killer = null;
		if (lastAttacker instanceof Player) {
			killer = (Player) lastAttacker;
			onPvpKill(victim, killer);
		}
		else if(lastAttacker.getMaster() instanceof Player) {
			killer = (Player) lastAttacker.getMaster();
			onPvpKill(victim, killer);
		}
		boolean showPacket = victim.hasResurrectBase() ? false : true;
		if (showPacket) {
			PacketSendUtility.sendPacket(victim, new SM_DIE(victim.canUseRebirthRevive(), victim.haveSelfRezItem(), 0, 8));
		}
		if (lastAttacker instanceof Player || lastAttacker.getMaster() instanceof Player) {
			this.killerSeries.killedSuperKiller(killer, victim);
			this.killerSeries.resetKills(victim);
			this.teamKillersSeries.killedSuperKiller(killer, victim);
			this.teamKillersSeries.resetKills(victim);
			super.getRatingPoints().increasePoints(killer, victim, true);
		}
		return true;
	}

	private void onPvpKill(Player victim, Player killer) {
	  	if(killer.getObjectId() != victim.getObjectId()) {
	  		PvpService.getInstance().doReward(victim);
			this.killerSeries.increaseKills(killer);
			this.teamKillersSeries.increaseKills(killer);
		}
	}
	
	@Override
	public boolean onRevive(Player player, int skillId) {
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
 		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
 		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
 		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
 		SkillEngine.getInstance().applyEffectDirectly(INVUL_SKILL_ID, player, player, INVUL_SKILL_DURATION);
 		super.teleportToEventStart(player);
// 		super.getRatingPoints().sendTimer(player, false);
		player.getKnownList().doUpdate();
		return true;
	}
}
