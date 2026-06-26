/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.controllers;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.Future;

import org.lightning.digital.game.controllers.attack.AggroInfo;
import org.lightning.digital.game.controllers.attack.AggroList;
import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.world.WorldService;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.drop.DropItem;
import org.lightning.digital.game.model.gameobjects.AionObject;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.RewardType;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.model.team2.common.service.PlayerTeamDistributionService;
import org.lightning.digital.game.model.templates.pet.PetFunctionType;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PET;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.DialogService;
import org.lightning.digital.game.services.RespawnService;
import org.lightning.digital.game.services.SiegeService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.services.drop.DropRegistrationService;
import org.lightning.digital.game.services.drop.DropService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.lightning.digital.game.utils.stats.StatFunctions;
import org.lightning.digital.game.world.knownlist.KnownList.DeleteType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This class is for controlling Npc's
 * 
 * @author WeRn
 */
public class NpcController extends CreatureController<Npc> {

	private static final Logger log = LoggerFactory.getLogger(NpcController.class);

	@Override
	public void notSee(VisibleObject object, DeleteType deleteType) {
		super.notSee(object, deleteType);
		if (object instanceof Creature) {
			getOwner().getAi2().onCreatureEvent(AIEventType.CREATURE_NOT_SEE, (Creature) object);
			getOwner().getAggroList().remove((Creature) object);
		}
		// TODO not see player ai event
	}

	@Override
	public void see(VisibleObject object) {
		super.see(object);
		Npc owner = getOwner();
		if (object instanceof Creature) {
			Creature creature = (Creature) object;
			owner.getAi2().onCreatureEvent(AIEventType.CREATURE_SEE, creature);
		}
		if (object instanceof Player) {
			// TODO see player ai event
			if (owner.getLifeStats().isAlreadyDead())
				DropService.getInstance().see((Player) object, owner);
		} else if (object instanceof Summon) {
			// TODO see summon ai event
		}
	}

	@Override
	public void onEnterZone(ZoneInstance zoneInstance) {
		if (zoneInstance.getAreaTemplate().getZoneName() == null) {
			log.error("No name found for a Zone in the map " + zoneInstance.getAreaTemplate().getWorldId());
		}
		WorldActionService.getInstance().onEnterZone(getOwner(), zoneInstance);
	}

	@Override
	public void onLeaveZone(ZoneInstance zoneInstance) {
		WorldActionService.getInstance().onLeaveZone(getOwner(), zoneInstance);
	}

	@Override
	public void onBeforeSpawn() {
		super.onBeforeSpawn();
		Npc owner = getOwner();

		// set state from npc templates
		if (owner.getObjectTemplate().getState() != 0)
			owner.setState(owner.getObjectTemplate().getState());
		else
			owner.setState(CreatureState.NPC_IDLE);

		owner.getLifeStats().setCurrentHpPercent(100);
		owner.getAi2().onGeneralEvent(AIEventType.RESPAWNED);

		if (owner.getSpawn().canFly()) {
			owner.setState(CreatureState.FLYING);
		}
		if (owner.getSpawn().getState() != 0) {
			owner.setState(owner.getSpawn().getState());
		}
	}

	@Override
	public void onAfterSpawn() {
		super.onAfterSpawn();
		getOwner().getAi2().onGeneralEvent(AIEventType.SPAWNED);
	}

	@Override
	public void onDespawn() {
		Npc owner = getOwner();
		DropService.getInstance().unregisterDrop(getOwner());
		owner.getAi2().onGeneralEvent(AIEventType.DESPAWNED);
		super.onDespawn();
	}

	@Override
	public void onDie(Creature lastAttacker) {
		Npc owner = getOwner();
		if (owner.getSpawn().hasPool()) {
			owner.getSpawn().setUse(owner.getInstanceId(), false);
		}
		PacketSendUtility.broadcastPacket(owner,
				new SM_EMOTION(owner, EmotionType.DIE, 0, owner.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()));

		boolean shouldReward = false;
		boolean deleteImmediately = false;
		boolean shouldRespawn = true;
		try {
			deleteImmediately = !owner.getAi2().poll(AIQuestion.SHOULD_DECAY);
			shouldRespawn = owner.getAi2().poll(AIQuestion.SHOULD_RESPAWN);
			if ((shouldReward = owner.getAi2().poll(AIQuestion.SHOULD_REWARD)))
				this.doReward();
			WorldActionService.getInstance().onDie(owner, lastAttacker);
			WorldService.onDie(getOwner(), lastAttacker);
			owner.getAi2().onGeneralEvent(AIEventType.DIED);
		} catch (Exception e) {
			log.warn("LOOT DEBUG: EXCEPTION:" + e.getMessage());
		} finally { // always make sure npc is schedulled to respawn
			if (!deleteImmediately) {
				addTask(TaskId.DECAY, RespawnService.scheduleDecayTask(owner));
			} else if (shouldReward && owner.getAi2().poll(AIQuestion.SHOULD_LOOT)) {
				log.warn("AI " + owner.getAi2().getName()
						+ " has SHOULD_REWARD && SHOULD_LOOT but not SHOULD_DECAY, rewards will be lost!");
			}
			// TODO: refactor this: used for rift AI, better to use getDecayTime for AI
			if (shouldRespawn && !owner.isDeleteDelayed()
					&& !SiegeService.getInstance().isSiegeNpcInActiveSiege(owner)) {
				Future<?> task = scheduleRespawn();
				if (task != null) {
					addTask(TaskId.RESPAWN, task);
				}
			}
		}
		super.onDie(lastAttacker);

		if (lastAttacker instanceof Player) {
			Player player = (Player) lastAttacker;
			int npcObjId = owner.getObjectId();
			if (player.getPet() != null && player.getPet().getPetTemplate().getPetFunction(PetFunctionType.LOOT) != null
					&& player.getPet().getCommonData().isLooting()) {
				PacketSendUtility.sendPacket(player, new SM_PET(true, npcObjId));
				Set<DropItem> drops = DropRegistrationService.getInstance().getCurrentDropMap().get(npcObjId);
				if (drops != null && drops.size() != 0) {
					DropItem[] dropItems = drops.toArray(new DropItem[0]);
					for (int i = 0; i < dropItems.length; i++) {
						DropService.getInstance().requestDropItem(player, npcObjId, dropItems[i].getIndex(), true);
					}
				}
				PacketSendUtility.sendPacket(player, new SM_PET(false, npcObjId));
				if ((drops == null || drops.size() == 0) && !deleteImmediately) {
					// without drop it's 2 seconds, re-schedule it
					addTask(TaskId.DECAY, RespawnService.scheduleDecayTask(owner, RespawnService.IMMEDIATE_DECAY));
				}
			}
		}
		if (deleteImmediately) {
			onDelete();
		}
	}

	@Override
	public void onDieSilence() {
		Npc owner = getOwner();
		if (owner.getSpawn().hasPool()) {
			owner.getSpawn().setUse(owner.getInstanceId(), false);
		}

		try {
			if (owner.getAi2().poll(AIQuestion.SHOULD_REWARD))
				this.doReward();
			WorldActionService.getInstance().onDie(owner, null);
			WorldService.onDie(getOwner(), null);
			owner.getAi2().onGeneralEvent(AIEventType.DIED);
		} finally { // always make sure npc is schedulled to respawn
			if (owner.getAi2().poll(AIQuestion.SHOULD_DECAY)) {
				addTask(TaskId.DECAY, RespawnService.scheduleDecayTask(owner));
			}
			if (owner.getAi2().poll(AIQuestion.SHOULD_RESPAWN) && !owner.isDeleteDelayed()
					&& !SiegeService.getInstance().isSiegeNpcInActiveSiege(owner)) {
				Future<?> task = scheduleRespawn();
				if (task != null) {
					addTask(TaskId.RESPAWN, task);
				}
			} else if (!hasScheduledTask(TaskId.DECAY)) {
				onDelete();
			}
		}
		super.onDieSilence();
	}

	@Override
	public void doReward() {
		super.doReward();
		AggroList list = getOwner().getAggroList();
		Collection<AggroInfo> finalList = list.getFinalDamageList(true);
		AionObject winner = list.getMostDamage();

		if (winner == null) {
			return;
		}

		float totalDmg = 0;
		for (AggroInfo info : finalList) {
			totalDmg += info.getDamage();
		}

		if (totalDmg <= 0) {
			log.warn(
					"WARN total damage to " + getOwner().getName() + " is " + totalDmg + " reward process was skiped!");
			return;
		}

		for (AggroInfo info : finalList) {
			AionObject attacker = info.getAttacker();

			// We are not reward Npc's
			if (attacker instanceof Npc) {
				continue;
			}

			float percentage = info.getDamage() / totalDmg;
			if (percentage > 1) {
				log.warn("WARN BIG REWARD PERCENTAGE: " + percentage + " damage: " + info.getDamage()
						+ " total damage: " + totalDmg + " name: " + info.getAttacker().getName() + " obj: "
						+ info.getAttacker().getObjectId() + " owner: " + getOwner().getName() + " player was skiped");
				continue;
			}
			if (attacker instanceof TemporaryPlayerTeam<?>) {
				PlayerTeamDistributionService.doReward((TemporaryPlayerTeam<?>) attacker, percentage, getOwner(),
						winner);
			} else if (attacker instanceof Player && ((Player) attacker).isInGroup2()) {
				PlayerTeamDistributionService.doReward(((Player) attacker).getPlayerGroup2(), percentage, getOwner(),
						winner);
			} else if (attacker instanceof Player) {
				Player player = (Player) attacker;
				if (!player.getLifeStats().isAlreadyDead()) {
					// Reward init
					long rewardXp = StatFunctions.calculateSoloExperienceReward(player, getOwner());
					int rewardDp = StatFunctions.calculateSoloDPReward(player, getOwner());
					float rewardAp = 1;

					// Dmg percent correction
					rewardXp *= percentage;
					rewardDp *= percentage;
					rewardAp *= percentage;

					QuestEngine.getInstance().onKill(new QuestEnv(getOwner(), player, 0, 0));
					// AchievementEngine
					AchievementEngine.getInstance().onKill(new AchievementEnv(getOwner(), player, 0));

					player.getCommonData().addExp(rewardXp, RewardType.HUNTING,
							this.getOwner().getObjectTemplate().getNameId());
					if (player.getCommonData().getDp() != player.getGameStats().getMaxDp().getCurrent()) {
						player.getCommonData().addDp(rewardDp);
					}
					if (getOwner().isRewardAP()) {
						int calculatedAp = StatFunctions.calculatePvEApGained(player, getOwner());
						rewardAp *= calculatedAp;
						if (rewardAp >= 1) {
							AbyssPointsService.getInstance().addAp(player, getOwner(), (int) rewardAp);
						}
					}

					if (getOwner().getAi2().poll(AIQuestion.SHOULD_LOOT) && attacker.equals(winner)) {
						DropRegistrationService.getInstance().registerDrop(getOwner(), player, player.getLevel(), null);
					}
				}
			}
		}
	}

	@Override
	public Npc getOwner() {
		return (Npc) super.getOwner();
	}

	@Override
	public void onDialogRequest(Player player) {
		// notify npc dialog request observer
		if (!MathUtil.isInRange(getOwner(), player, getOwner().getObjectTemplate().getTalkDistance() + 2)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_WAREHOUSE_TOO_FAR_FROM_NPC);
			AuditLogger.info(player, "Player " + player.getName() + " try to talk NPC in wrong distance ");
			return;
		}
		if (!getOwner().getObjectTemplate().canInteract()) {
			return;
		}
		player.getObserveController().notifyRequestDialogObservers(getOwner());

		getOwner().getAi2().onCreatureEvent(AIEventType.DIALOG_START, player);
	}

	@Override
	public void onDialogSelect(int dialogId, int prevDialogId, final Player player, int questId,
			int extendedRewardIndex) {
		QuestEnv env = new QuestEnv(getOwner(), player, questId, dialogId);
		if (!MathUtil.isInRange(getOwner(), player, getOwner().getObjectTemplate().getTalkDistance() + 2)
				&& !QuestEngine.getInstance().onDialog(env)) {
			return;
		}
		if (!getOwner().getAi2().onDialogSelect(player, dialogId, questId, extendedRewardIndex)) {
			DialogService.onDialogSelect(dialogId, player, getOwner(), questId, extendedRewardIndex);
		}
	}

	@Override
	public void onAttack(Creature creature, int skillId, TYPE type, int damage, boolean notifyAttack, LOG logId,
			AttackStatus attackStatus) {
		if (getOwner().getLifeStats().isAlreadyDead())
			return;
		final Creature actingCreature;
		
		if (getOwner().isFlag() || getOwner().getAi2().getName().equals("skillarea"))
			damage = 0;

		// summon should gain its own aggro
		if (creature instanceof Summon)
			actingCreature = creature;
		else
			actingCreature = creature.getActingCreature();

		super.onAttack(actingCreature, skillId, type, damage, notifyAttack, logId, attackStatus);

		Npc npc = getOwner();

		if (actingCreature instanceof Player) {
			AchievementEngine.getInstance().onAttack(new AchievementEnv(npc, (Player) actingCreature, 0));
			QuestEngine.getInstance().onAttack(new QuestEnv(npc, (Player) actingCreature, 0, 0));
		}
	}

	@Override
	public void onStopMove() {
		getOwner().getMoveController().setInMove(false);
		super.onStopMove();
	}

	@Override
	public void onStartMove() {
		getOwner().getMoveController().setInMove(true);
		super.onStartMove();
	}

	@Override
	public void onReturnHome() {
		if (getOwner().isDeleteDelayed()) {
			onDelete();
		}
		super.onReturnHome();
	}

	/**
	 * Schedule respawn of npc In instances - no npc respawn
	 */
	public Future<?> scheduleRespawn() {
		if (!getOwner().getSpawn().isNoRespawn()) {
			return RespawnService.scheduleRespawnTask(getOwner());
		}
		return null;
	}

	public final float getAttackDistanceToTarget() {
		return getOwner().getGameStats().getAttackRange().getCurrent() / 1000f;
	}

	@Override
	public boolean useSkill(int skillId, int skillLevel) {
		SkillTemplate skillTemplate = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (getOwner().getAi2().getName().equals("servant")) {
			getOwner().getGameStats().renewLastSkillTime();
			return super.useSkill(skillId, skillLevel);
		} else if (!getOwner().isSkillDisabled(skillTemplate)) {
			getOwner().getGameStats().renewLastSkillTime();
			return super.useSkill(skillId, skillLevel);
		}
		return false;
	}

}
