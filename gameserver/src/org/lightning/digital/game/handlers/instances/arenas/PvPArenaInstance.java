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
package org.lightning.digital.game.handlers.instances.arenas;

import org.lightning.digital.game.controllers.attack.AggroInfo;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.actions.PlayerActions;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticDoor;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.instancereward.InstanceReward;
import org.lightning.digital.game.model.instance.instancereward.PvPArenaReward;
import org.lightning.digital.game.model.instance.playerreward.PvPArenaPlayerReward;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.AutoGroupService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.DispelCategoryType;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 *
 * @author xTz
 */
public class PvPArenaInstance extends GeneralInstanceHandler {

	private boolean isInstanceDestroyed;
	protected PvPArenaReward instanceReward;
	protected int killBonus;
	protected int deathFine;

	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		PvPArenaPlayerReward ownerReward = getPlayerReward(player.getObjectId());
		ownerReward.endBoostMoraleEffect(player);
		ownerReward.applyBoostMoraleEffect(player);
		sendPacket();
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
				player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);

		PacketSendUtility.sendPacket(player, new SM_DIE(false, false, 0, 8));

		if (lastAttacker != null && lastAttacker != player) {
			if (lastAttacker instanceof Player) {
				Player winner = (Player) lastAttacker;
				PvPArenaPlayerReward reward = getPlayerReward(winner.getObjectId());
				reward.addPvPKillToPlayer();

				// notify Kill-Quests
				int worldId = winner.getWorldId();
				// AchievementEngine
				AchievementEngine.getInstance().onKillInWorld(new AchievementEnv(player, winner, 0), worldId);
				QuestEngine.getInstance().onKillInWorld(new QuestEnv(player, winner, 0, 0), worldId);
			}
		}

		updatePoints(player);

		return true;
	}

	private void updatePoints(Creature victim) {

		if (!instanceReward.isStartProgress()) {
			return;
		}

		int bonus = 0;
		int rank = 0;

		// Decrease victim points
		if (victim instanceof Player) {
			PvPArenaPlayerReward victimFine = getPlayerReward(victim.getObjectId());
			victimFine.addPoints(deathFine);
			bonus = killBonus;
			rank = instanceReward.getRank(victimFine.getPoints());
		} else
			bonus = getNpcBonus(((Npc) victim).getNpcId());

		if (bonus == 0) {
			return;
		}

		// Reward all damagers
		for (AggroInfo damager : victim.getAggroList().getList()) {
			if (!(damager.getAttacker() instanceof Creature)) {
				continue;
			}
			Creature master = ((Creature) damager.getAttacker()).getMaster();
			if (master == null) {
				continue;
			}
			if (master instanceof Player) {
				Player attaker = (Player) master;
				int rewardPoints = (victim instanceof Player && instanceReward.getRound() == 3 && rank == 0 ? bonus * 3
						: bonus) * damager.getDamage() / victim.getAggroList().getTotalDamage();
				getPlayerReward(attaker.getObjectId()).addPoints(rewardPoints);
				sendSystemMsg(attaker, victim, rewardPoints);
			}
		}
		if (instanceReward.hasCapPoints()) {
			instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
			reward();
		}
		sendPacket();
	}

	protected void sendSystemMsg(Player player, Creature creature, int rewardPoints) {
		int nameId = creature.getObjectTemplate().getNameId();
		DescriptionId name = new DescriptionId(nameId * 2 + 1);
		PacketSendUtility.sendPacket(player,
				new SM_SYSTEM_MESSAGE(1400237, nameId == 0 ? creature.getName() : name, rewardPoints));
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		if (npc.getAggroList().getMostPlayerDamage() == null) {
			return;
		}
		updatePoints(npc);
		final int npcId = npc.getNpcId();
		if (npcId == 701187 || npcId == 701188) {
			spawnRndRelics(30000);
		}
	}

	@Override
	public void onEnterInstance(Player player) {
		Integer object = player.getObjectId();
		if (!containPlayer(object)) {
			instanceReward.regPlayerReward(object);
			getPlayerReward(object).applyBoostMoraleEffect(player);
			instanceReward.setRndPosition(object);
		} else {
			instanceReward.portToPosition(player);
		}
		sendPacket();
	}

	private void spawnRndRelics(int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed && !instanceReward.isRewarded()) {
				spawn(Rnd.get(1, 2) == 1 ? 701187 : 701188, 1841.951f, 1733.968f, 300.242f, (byte) 0);
			}
		}, time);
	}

	private int getNpcBonus(int npcId) {
		switch (npcId) {
		case 701187: // Blessed Relics
		case 701188: // Cursed Relics
			return 1750;
		case 218690: // Pale Carmina
		case 218703: // Pale Carmina
		case 218716: // Pale Carmina
		case 218691: // Corrupt Casus
		case 218704: // Corrupt Casus
		case 218717: // Corrupt Casus
			return 1500;
		case 218682: // MuMu Rake Gatherer
		case 218695: // MuMu Rake Gatherer
		case 218708: // MuMu Rake Gatherer
			return 1250;
		case 218685: // Casus Manor Guard
		case 218698: // Casus Manor Guard
		case 218711: // Casus Manor Guard
		case 218687: // Casus Manor Maid
		case 218700: // Casus Manor Maid
		case 218713: // Casus Manor Maid
		case 218686: // Casus Manor Maidservant
		case 218699: // Casus Manor Maidservant
		case 218712: // Casus Manor Maidservant
			return 250;
		case 701172: // Plaza Flame Thrower
		case 701171: // Plaza Flame Thrower
		case 701170: // Plaza Flame Thrower
		case 701169: // Plaza Flame Thrower
		case 218806: // Casus Manor Chief Maid
		case 218807: // Casus Manor Chief Maid
		case 218808: // Casus Manor Chief Maid
		case 701317: // Blessed Relics
		case 701318: // Blessed Relics
		case 701319: // Blessed Relics
			return 500;
		case 218701: // Casus Manor Butler
		case 218688: // Casus Manor Butler
		case 218714: // Casus Manor Butler
			return 650;
		case 701181: // Cursed Relics
		case 701195: // Cursed Relics
		case 701209: // Cursed Relics
		case 218689: // Casus Manor Noble
		case 218702: // Casus Manor Noble
		case 218715: // Casus Manor Noble
			return 750;
		case 218683: // Black Claw Scratcher
		case 218696: // Black Claw Scratcher
		case 218709: // Black Claw Scratcher
		case 218684: // Mutated Drakan Fighter
		case 218697: // Mutated Drakan Fighter
		case 218710: // Mutated Drakan Fighter
		case 218693: // Red Sand Tog
		case 218706: // Red Sand Tog
		case 218719: // Red Sand Tog
		case 701215: // Blesed Relic
		case 701220: // Blesed Relic
		case 701225: // Blesed Relic
		case 701216: // Blesed Relic
		case 701221: // Blesed Relic
		case 701226: // Blesed Relic
			return 100;
		default:
			return 0;
		}
	}

	@Override
	public InstanceReward<?> getInstanceReward() {
		return instanceReward;
	}

	@Override
	public void onPlayerLogOut(Player player) {
		getPlayerReward(player.getObjectId()).updateLogOutTime();
	}

	@Override
	public void onPlayerLogin(Player player) {
		getPlayerReward(player.getObjectId()).updateBonusTime();
	}

	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		instanceReward = new PvPArenaReward(mapId, instanceId, instance);
		instanceReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		spawnRings();
		if (!instanceReward.isSoloArena()) {
			spawnRndRelics(0);
		}
		instanceReward.setInstanceStartTime();
		ThreadPoolManager.getInstance().schedule(() -> {
			// start round 1
			if (!isInstanceDestroyed && !instanceReward.isRewarded() && canStart()) {
				openDoors();
				sendPacket(new SM_SYSTEM_MESSAGE(1401058));
				instanceReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
				sendPacket();
				ThreadPoolManager.getInstance().schedule(() -> {
					// start round 2
					if (!isInstanceDestroyed && !instanceReward.isRewarded()) {
						instanceReward.setRound(2);
						instanceReward.setRndZone();
						sendPacket();
						changeZone();
						ThreadPoolManager.getInstance().schedule(() -> {
							// start round 3
							if (!isInstanceDestroyed && !instanceReward.isRewarded()) {
								instanceReward.setRound(3);
								instanceReward.setRndZone();
								sendPacket(new SM_SYSTEM_MESSAGE(1401203));
								sendPacket();
								changeZone();
								ThreadPoolManager.getInstance().schedule(() -> {
									// end
									if (!isInstanceDestroyed && !instanceReward.isRewarded()) {
										instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
										reward();
										sendPacket();
									}
								}, 180000);
							}
						}, 180000);
					}
				}, 180000);
			}
		}, 120000);
	}

	private boolean canStart() {
		if (instance.getPlayersInside().size() < 2) {
			sendPacket(new SM_SYSTEM_MESSAGE(1401303));
			instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
			reward();
			sendPacket();
			return false;
		}
		return true;
	}

	@Override
	public void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}

	private void openDoors() {
		for (StaticDoor door : instance.getDoors().values()) {
			if (door != null) {
				door.setOpen(true);
			}
		}
	}

	private boolean containPlayer(Integer object) {
		return instanceReward.containPlayer(object);
	}

	protected PvPArenaPlayerReward getPlayerReward(Integer object) {
		instanceReward.regPlayerReward(object);
		return (PvPArenaPlayerReward) instanceReward.getPlayerReward(object);
	}

	@Override
	public boolean onRevive(Player player) {
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
		PlayerReviveService.revive(player, 100, 100, false, 0);
		player.getGameStats().updateStatsAndSpeedVisually();
		if (!isInstanceDestroyed) {
			instanceReward.portToPosition(player);
		}
		return true;
	}

	@Override
	public void onLeaveInstance(Player player) {
		clearDebuffs(player);
		PvPArenaPlayerReward playerReward = getPlayerReward(player.getObjectId());
		if (playerReward != null) {
			playerReward.endBoostMoraleEffect(player);
			instanceReward.clearPosition(playerReward.getPosition(), Boolean.FALSE);
			instanceReward.removePlayerReward(playerReward);
		}
	}

	private void clearDebuffs(Player player) {
		for (Effect ef : player.getEffectController().getAbnormalEffects()) {
			DispelCategoryType category = ef.getSkillTemplate().getDispelCategory();
			if (category == DispelCategoryType.DEBUFF || category == DispelCategoryType.DEBUFF_MENTAL
					|| category == DispelCategoryType.DEBUFF_PHYSICAL || category == DispelCategoryType.ALL) {
				ef.endEffect();
				player.getEffectController().clearEffect(ef);
			}
		}
	}

	protected void sendPacket() {
		instanceReward.sendPacket();
	}

	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		instanceReward.clear();
	}

	private void changeZone() {
		ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : instance.getPlayersInside()) {
				instanceReward.portToPosition(player);
			}
			sendPacket();
		}, 1000);
	}

	protected void reward() {
		for (Player player : instance.getPlayersInside()) {
			if (PlayerActions.isAlreadyDead(player))
				PlayerReviveService.duelRevive(player);
			PvPArenaPlayerReward reward = getPlayerReward(player.getObjectId());
			if (!reward.isRewarded()) {
				reward.setRewarded();
				// AbyssPointsService.addAp(player, reward.getBasicAP() + reward.getRankingAP()
				// + reward.getScoreAP());
				int courage = reward.getBasicCourage() + reward.getRankingCourage() + reward.getScoreCourage();
				if (courage != 0) {
					ItemService.addItem(player, 186000137, courage);
				}
				int crucible = reward.getBasicCrucible() + reward.getRankingCrucible() + reward.getScoreCrucible();
				if (crucible != 0) {
					ItemService.addItem(player, 186000130, crucible);
				}
				int opportunity = reward.getOpportunity();
				if (opportunity != 0) {
					ItemService.addItem(player, 186000165, opportunity);
				}
				int gloryTicket = reward.getGloryTicket();
				if (gloryTicket != 0) {
					ItemService.addItem(player, 186000185, gloryTicket);
				}
				int mithrilMedal = reward.getMithrilMedal();
				if (mithrilMedal != 0) {
					ItemService.addItem(player, 186000147, mithrilMedal);
				}
				int platinumMedal = reward.getPlatinumMedal();
				if (platinumMedal != 0) {
					ItemService.addItem(player, 186000096, platinumMedal);
				}
				int gloriousInsignia = reward.getGloriousInsignia();
				if (gloriousInsignia != 0) {
					ItemService.addItem(player, 182213259, gloriousInsignia);
				}
				int lifeSerum = reward.getLifeSerum();
				if (lifeSerum != 0) {
					ItemService.addItem(player, 162000077, lifeSerum);
				}
			}
		}
		for (Npc npc : instance.getNpcs()) {
			npc.getController().onDelete();
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				for (Player player : instance.getPlayersInside()) {
					onExitInstance(player);
				}
				AutoGroupService.getInstance().unRegisterInstance(instanceId);
			}
		}, 10000);
	}

	protected void spawnRings() {
	}

	protected Npc getNpc(float x, float y, float z) {
		if (!isInstanceDestroyed) {
			for (Npc npc : instance.getNpcs()) {
				SpawnTemplate st = npc.getSpawn();
				if (st.getX() == x && st.getY() == y && st.getZ() == z) {
					return npc;
				}
			}
		}
		return null;
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		if (!instanceReward.isStartProgress()) {
			return;
		}
		int rewardetPoints = getNpcBonus(npc.getNpcId());
		int skill = instanceReward.getNpcBonusSkill(npc.getNpcId());
		if (skill != 0) {
			useSkill(npc, player, skill >> 8, skill & 0xFF);
		}
		getPlayerReward(player.getObjectId()).addPoints(rewardetPoints);
		sendSystemMsg(player, npc, rewardetPoints);
		sendPacket();
	}

	protected void useSkill(Npc npc, Player player, int skillId, int level) {
		SkillEngine.getInstance().getSkill(npc, skillId, level, player).useNoAnimationSkill();
	}

}