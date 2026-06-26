/*
 * This file is part of aion_gates 
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aiongates is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aiongates.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.controllers;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

import org.lightning.digital.game.controllers.attack.AttackResult;
import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.controllers.attack.AttackUtil;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.AiHandler;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.ai.handler.ShoutEventHandler;
import org.lightning.digital.game.engines.ai.models.AISubState;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.services.ZoneUpdateService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Homing;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.model.templates.item.ItemAttackType;
import org.lightning.digital.game.model.templates.item.enums.ItemGroup;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_MOVE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SKILL_CANCEL;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.services.anticheat.AnticheatService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.effect.EffectTemplate;
import org.lightning.digital.game.skillengine.model.ChargeSkill;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.PenaltySkill;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.Skill.SkillMethod;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.skillengine.model.SkillType;
import org.lightning.digital.game.taskmanager.tasks.MovementNotifyTask;
import org.lightning.digital.game.tasks.DelayedOnAttackTask;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.knownlist.KnownList.DeleteType;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.lightning.digital.game.world.models.InstanceType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * This class is for controlling Creatures [npc's, players etc]
 * 
 * @author -Nemesiss-, ATracer(2009-09-29), Sarynth
 * @modified by Wakizashi
 */
public abstract class CreatureController<T extends Creature> extends VisibleObjectController<Creature> {

	private static final Logger log = LoggerFactory.getLogger(CreatureController.class);
	private ConcurrentHashMap<Integer, Future<?>> tasks = new ConcurrentHashMap<>();

	@Override
	public void notSee(VisibleObject object, DeleteType deleteType) {
		super.notSee(object, deleteType);
		if (object == getOwner().getTarget()) {
			getOwner().setTarget(null);
		}
	}

	/**
	 * Perform tasks on Creature starting to move
	 */
	public void onStartMove() {
		getOwner().getObserveController().notifyMoveObservers();
		notifyAIOnMove();
	}

	/**
	 * Perform tasks on Creature move in progress
	 */
	public void onMove() {
		notifyAIOnMove();
		updateZone();
	}

	/**
	 * Perform tasks on Creature stop move
	 */
	public void onStopMove() {
		notifyAIOnMove();
	}

	/**
	 * Perform tasks on Creature return at home
	 */
	public void onReturnHome() {
	}

	/**
	 * Notify everyone in knownlist about move event
	 */
	protected void notifyAIOnMove() {
		MovementNotifyTask.getInstance().add(getOwner());
	}

	/**
	 * Refresh completely zone irrespective of the current zone
	 */
	public void refreshZoneImpl() {
		getOwner().revalidateZones();
	}

	/**
	 * Zone update mask management
	 * 
	 * @param mode
	 */
	public final void updateZone() {
		ZoneUpdateService.getInstance().add(getOwner());
	}

	/**
	 * Will be called by ZoneManager when creature enters specific zone
	 * 
	 * @param zoneInstance
	 */
	public void onEnterZone(ZoneInstance zoneInstance) {
	}

	/**
	 * Will be called by ZoneManager when player leaves specific zone
	 * 
	 * @param zoneInstance
	 */
	public void onLeaveZone(ZoneInstance zoneInstance) {
	}

	/**
	 * Perform tasks on Creature death
	 * 
	 * @param lastAttacker
	 */
	public void onDie(Creature lastAttacker) {
		this.getOwner().getMoveController().abortMove();
		this.getOwner().setCasting(null);

		if (getOwner() instanceof Player) {
			if(InstanceType.isInEventInstance((Player) getOwner())) {
				this.getOwner().getEffectController().removeAbnormalEffectsByTargetSlot(SkillTargetSlot.DEBUFF);
				this.getOwner().getEffectController().removeResurrectEffects();
			}
			else
				this.getOwner().getEffectController().removeAllEffects();
		}
		else
			this.getOwner().getEffectController().removeAllEffects();
		// exception for player
		if (getOwner() instanceof Player) {
			if (((Player) getOwner()).getIsFlyingBeforeDeath()) {
				getOwner().unsetState(CreatureState.ACTIVE);
				getOwner().setState(CreatureState.FLOATING_CORPSE);
			}
			else
				this.getOwner().setState(CreatureState.DEAD);
		}
		else {
			// Not clear when to set it; maybe only under water ?
			/*
			if (getOwner() instanceof Npc) {
				if (((Npc)getOwner()).getObjectTemplate().isFloatCorpse()) {
					getOwner().setState(CreatureState.FLOATING_CORPSE);
				}
			}
			*/
			this.getOwner().setState(CreatureState.DEAD);
		}
		this.getOwner().getObserveController().notifyDeathObservers(lastAttacker);
	}
	
	/**
     * Perform tasks on Creature death with out emotion effect(need for some quests).
     *
     */
    public void onDieSilence() {
        this.getOwner().getMoveController().abortMove();
        this.getOwner().setCasting(null);
        this.getOwner().getEffectController().removeAllEffects();
        // exception for player
        if (getOwner() instanceof Player) {
            if (((Player) getOwner()).getIsFlyingBeforeDeath()) {
                getOwner().unsetState(CreatureState.ACTIVE);
                getOwner().setState(CreatureState.FLOATING_CORPSE);
            } else
                this.getOwner().setState(CreatureState.DEAD);
        } else {
            if (getOwner() instanceof Npc) {
                if (((Npc) getOwner()).getObjectTemplate().isFloatCorpse()) {
                    getOwner().setState(CreatureState.FLOATING_CORPSE);
                }
            }
            this.getOwner().setState(CreatureState.DEAD);
        }
    }

	/**
	 * Perform tasks when Creature was attacked //TODO may be pass only Skill object - but need to add properties in it
	 */
	public void onAttack(final Creature attacker, int skillId, TYPE type, int damage, boolean notifyAttack, LOG logId, AttackStatus status) {
		if (attacker != getOwner() && !getOwner().isEnemy(attacker))
			return;
		
		if (damage != 0 && !((getOwner() instanceof Npc) && ((Npc) getOwner()).isBoss())) {
			Skill skill = getOwner().getCastingSkill();
			if (skill != null && notifyAttack) {
				if (skill.getSkillMethod() == SkillMethod.ITEM)
					cancelCurrentSkill();
				else {
					int cancelRate = skill.getSkillTemplate().getCancelRate();
					if (cancelRate == 100000)
						cancelCurrentSkill();
					else if (cancelRate > 0) {
						int conc = getOwner().getGameStats().getStat(StatEnum.CONCENTRATION, 0).getCurrent();
						float maxHp = getOwner().getGameStats().getMaxHp().getCurrent();

						float cancel = ((7f * (damage / maxHp) * 100f) - conc / 2f) * (cancelRate / 100f);
						if (Rnd.get(100) < cancel)
							cancelCurrentSkill();
					}
				}
			}
		}	
		
		if (getOwner() instanceof Npc)
			damage =  getOwner().getAi2().modifyDamage(attacker, damage);
	
		// Reduce the damage to exactly what is required to ensure death.
		// - Important that we don't include 7k worth of damage when the
		// creature only has 100 hp remaining. (For AggroList dmg count.)
		if (damage > getOwner().getLifeStats().getCurrentHp())
			damage = getOwner().getLifeStats().getCurrentHp() + 1;
		
	    if (getOwner() instanceof Npc) {
	    	AiHandler ai = getOwner().getAi2();
	    	damage = ai.modifyDamage(attacker, damage);
	    }

		getOwner().getAggroList().addDamage(attacker, damage);
		getOwner().getLifeStats().reduceHp(type, damage, skillId, logId, attacker);
		
		if (damage != 0 && notifyAttack) {
			getOwner().getObserveController().notifyAttackedObservers(attacker);
		}

		if (getOwner() instanceof Npc) {
			AiHandler ai = getOwner().getAi2();
			
			
			if (ai.poll(AIQuestion.CAN_SHOUT)) {
				if (attacker instanceof Player)
					ShoutEventHandler.onHelp((NpcAI2) ai, attacker);
				else
					ShoutEventHandler.onEnemyAttack((NpcAI2) ai, attacker);
			}
		}
		else if (getOwner() instanceof Player && attacker instanceof Npc) {
			AiHandler ai = attacker.getAi2();
			if (ai.poll(AIQuestion.CAN_SHOUT))
				ShoutEventHandler.onAttack((NpcAI2) ai, getOwner());
		}
		getOwner().incrementAttackedCount();
		
		if (attacker instanceof Player && notifyAttack) {
			applyEffectOnCritical((Player) attacker, getOwner(), status, skillId);
		}
				
		// notify all NPC's around that creature is attacking me
		getOwner().getKnownList().doOnAllNpcs(new Visitor<Npc>() {

			@Override
			public void visit(Npc object) {
				object.getAi2().onCreatureEvent(AIEventType.CREATURE_NEEDS_SUPPORT, getOwner());
			}

		});
	}
	
	public final void onReflectAttack(Creature attacker, int damage) {
		if (getOwner() instanceof Npc)
			damage =  getOwner().getAi2().modifyDamage(attacker, damage);

		if (damage > getOwner().getLifeStats().getCurrentHp())
			damage = getOwner().getLifeStats().getCurrentHp() + 1;

		getOwner().getAggroList().addDamage(attacker, damage);
		getOwner().getLifeStats().reduceHp(TYPE.REGULAR, damage, 0, LOG.REGULAR, attacker);

		if (damage != 0) {
			getOwner().getObserveController().notifyAttackedObservers(attacker);
		}
	}
	
	private void applyEffectOnCritical(Player attacker, Creature attacked, AttackStatus status, int skillId) {
		
		
		boolean blockedCriticalEffect = false;
		SkillTemplate atackSkilltemplate = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (atackSkilltemplate != null) {
		   if (atackSkilltemplate.getType().equals(SkillType.MAGICAL)) {
			  blockedCriticalEffect = true;
		   }
		   else {
			for (EffectTemplate et : atackSkilltemplate.getEffects().getEffects()) {
				if (et.getSubEffect() != null) {
					blockedCriticalEffect = true;
					break;
				}
			}
		   }
		}
		
		if (blockedCriticalEffect)
			return;
		
		
		if (status == AttackStatus.CRITICAL) {
			if (atackSkilltemplate != null) {
				if (atackSkilltemplate.getType() != SkillType.PHYSICAL)
					return;
			}
			int critSkillId = 0;
			ItemGroup mainHandWeaponType = attacker.getEquipment().getMainHandWeaponType();
			if(mainHandWeaponType != null){
				switch (mainHandWeaponType) {
					case POLEARM:
					case STAFF:
					case GREATSWORD:
						critSkillId = 8218;
						break;
					case BOW:
						critSkillId = 8217;
				}
			}
			
			if (critSkillId == 0)
				return;
			
			if (attacked.getEffectController().isUnderShield())
				return;
			// On retail this effect apply on each crit with 10% of base chance
			// plus bonus effect penetration calculated above
			if (Rnd.get(100) > 5)
				return;
			
			if(attacked.hasCritEffectCooldown())
				return;

			attacked.setCritEffectCooldown();

			SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(critSkillId);
			if (template == null)
				return;
			Effect e = new Effect(attacker, attacked, template, template.getLvl(), 0);
			e.initialize();
			e.applyEffect();
			
		}
		
	}

	/**
	 * Perform tasks when Creature was attacked
	 */
	public final void onAttack(Creature creature, int skillId, final int damage, boolean notifyAttack, AttackStatus attackStatus) {
		this.onAttack(creature, skillId, TYPE.REGULAR, damage, notifyAttack, LOG.REGULAR, attackStatus);
	}

	public final void onAttack(Creature creature, final int damage, boolean notifyAttack) {
		this.onAttack(creature, 0, TYPE.REGULAR, damage, notifyAttack, LOG.REGULAR, null);
	}
	
	public final void onAttack(Creature creature, final int damage, boolean notifyAttack, AttackStatus attackStatus) {
		this.onAttack(creature, 0, TYPE.REGULAR, damage, notifyAttack, LOG.REGULAR, attackStatus);
	}

	/**
	 * Perform drop operation
	 * 
	 * @param player
	 */
	public void doDrop(Player player) {
	}

	/**
	 * Perform reward operation
	 */
	public void doReward() {
	}

	/**
	 * This method should be overriden in more specific controllers
	 * 
	 * @param player
	 */
	public void onDialogRequest(Player player) {
	}

	/**
	 * @param target
	 * @param time
	 */
	public void attackTarget(final Creature target, int time) {
		boolean addAttackObservers = true;
		/**
		 * Check all prerequisites
		 */
		if (target == null || !getOwner().canAttack() || getOwner().getLifeStats().isAlreadyDead() || !getOwner().isSpawned()) {
			return;
		}

		/**
		 * Calculate and apply damage
		 */
		int attackType = 0;
		List<AttackResult> attackResult;
		if (getOwner() instanceof Homing) {
			attackResult = AttackUtil.calculateHomingAttackResult(getOwner(), target, getOwner().getAttackType().getMagicalElement());
			attackType = 1;
		}
		else {
			if (getOwner().getAttackType() == ItemAttackType.PHYSICAL)
				attackResult = AttackUtil.calculatePhysicalAttackResult(getOwner(), target);
			else {
				attackResult = AttackUtil.calculateMagicalAttackResult(getOwner(), target, getOwner().getAttackType().getMagicalElement());
				attackType = 1;
			}
		}

	    int damage = 0;
	    for (AttackResult result : attackResult) {
	      if (result.getAttackStatus() == AttackStatus.RESIST || result.getAttackStatus() == AttackStatus.DODGE) {
		if (getOwner().getEffectController().hasAbnormalEffect(2047) || getOwner().getEffectController().hasAbnormalEffect(2048) || getOwner().getEffectController().hasAbnormalEffect(2049) || getOwner().getEffectController().hasAbnormalEffect(2050) || getOwner().getEffectController().hasAbnormalEffect(2051) || getOwner().getEffectController().hasAbnormalEffect(2052)) {
		  if (target.getEffectController().hasAbnormalEffect(1009)) {
		    target.getEffectController().removeEffect(1009);
		  } else if (target.getEffectController().hasAbnormalEffect(3272)) {
		    target.getEffectController().removeEffect(3272);
		  } else if (target.getEffectController().hasAbnormalEffect(3328)) {
		    target.getEffectController().removeEffect(3328);
		  }
		}
		addAttackObservers = false;
	      }
	      damage += result.getDamage();
	    }
	    
	    AttackStatus firstAttackStatus = AttackStatus.getBaseStatus(attackResult.get(0).getAttackStatus());

	    PacketSendUtility.broadcastPacketAndReceive(getOwner(), new SM_ATTACK(getOwner(), target, getOwner().getGameStats().getAttackCounter(), time, attackType, attackResult), AIEventType.CREATURE_NEEDS_HELP);

	    getOwner().getGameStats().increaseAttackCounter();
	    if (addAttackObservers) {
	      getOwner().getObserveController().notifyAttackObservers(target);
	    }

	    final Creature creature = getOwner();
	    if (time == 0) {
	      target.getController().onAttack(getOwner(), damage, true, firstAttackStatus);
	    } else {
	      ThreadPoolManager.getInstance().schedule(new DelayedOnAttackTask(target, creature, damage, firstAttackStatus), time);
	    }
	    
	    WorldActionService.getInstance().onAttack(target, getOwner(), damage);
	    if (getOwner() instanceof Player)
	    	AnticheatService.getInstance().sendAttack((Player)getOwner(), damage);
	  }

	/**
	 * Stops movements
	 */
	public void stopMoving() {
		Creature owner = getOwner();
		World.getInstance().updatePosition(owner, owner.getX(), owner.getY(), owner.getZ(), owner.getHeading());
		PacketSendUtility.broadcastPacket(owner, new SM_MOVE(owner));
	}

	/**
	 * Handle Dialog_Select
	 * 
	 * @param dialogId
	 * @param player
	 * @param questId
	 */
	public void onDialogSelect(int dialogId, int prevDialogId, Player player, int questId, int extendedRewardIndex) {
		// TODO Auto-generated method stub
	}

	/**
	 * @param taskId
	 * @return
	 */
	public Future<?> getTask(TaskId taskId) {
		return tasks.get(taskId.ordinal());
	}

	/**
	 * @param taskId
	 * @return
	 */
	public boolean hasTask(TaskId taskId) {
		return tasks.containsKey(taskId.ordinal());
	}

	/**
	 * @param taskId
	 * @return
	 */
	public boolean hasScheduledTask(TaskId taskId) {
		Future<?> task = tasks.get(taskId.ordinal());
		return task != null ? !task.isDone() : false;
	}

	/**
	 * @param taskId
	 */
	public Future<?> cancelTask(TaskId taskId) {
		Future<?> task = tasks.remove(taskId.ordinal());
		if (task != null) {
			task.cancel(false);
		}
		return task;
	}

	/**
	 * If task already exist - it will be canceled
	 * 
	 * @param taskId
	 * @param task
	 */
	public void addTask(TaskId taskId, Future<?> task) {
		cancelTask(taskId);
		tasks.put(taskId.ordinal(), task);
	}

	/**
	 * Cancel all tasks associated with this controller (when deleting object)
	 */
	public void cancelAllTasks() {
		for (int i : tasks.keySet()) {
			Future<?> task = tasks.get(i);
			if (task != null && i != TaskId.RESPAWN.ordinal()) {
				task.cancel(false);
			}
		}
		tasks.clear();
	}

	@Override
	public void delete() {
		cancelAllTasks();
		super.delete();
	}

	/**
	 * Die by reducing HP to 0
	 */
	public void die() {
		getOwner().getLifeStats().reduceHp(getOwner().getLifeStats().getCurrentHp() + 1, getOwner());
	}

	/**
	 * Use skill with default level 1
	 */
	public final boolean useSkill(int skillId) {
		return useSkill(skillId, 1);
	}

	/**
	 * @param skillId
	 * @param skillLevel
	 * @return true if successful usage
	 */
	public boolean useSkill(int skillId, int skillLevel) {
		try {
			Creature creature = getOwner();
			Skill skill = SkillEngine.getInstance().getSkill(creature, skillId, skillLevel, creature.getTarget());
			if (skill != null) {
				return skill.useSkill();
			}
		}
		catch (Exception ex) {
			log.error("Exception during skill use: " + skillId, ex);
		}
		return false;
	}
	
	
	public boolean useChargeSkill(int skillId, int skillLevel, int time, VisibleObject firstTarget) {
		try {
			Player creature = (Player) getOwner();
			ChargeSkill skill = SkillEngine.getInstance().getChargeSkill(creature, skillId, skillLevel, firstTarget);
			if (skill != null) {
				skill.setHitTime(time);
				return skill.useSkill();
			}
		}
		catch (Exception ex) {
			log.error("Exception during skill use: " + skillId, ex);
		}
		return false;
	}
	
	public boolean usePenaltySkill(int skillId, int skillLevel, int time, VisibleObject firstTarget) {
		try {
			PenaltySkill skill = SkillEngine.getInstance().getPenaltySkill(getOwner(), skillId, skillLevel, firstTarget);
			if (skill != null) {
				skill.setHitTime(time);
				return skill.useSkill();
			}
		}
		catch (Exception ex) {
			log.error("Exception during skill use: " + skillId, ex);
		}
		return false;
	}

	/**
	 * Notify hate value to all visible creatures
	 * 
	 * @param value
	 */
	public void broadcastHate(int value) {
		for (VisibleObject visibleObject : getOwner().getKnownList().getKnownObjects().values())
			if (visibleObject instanceof Creature)
				((Creature) visibleObject).getAggroList().notifyHate(getOwner(), value);
	}

	public void abortCast() {
		Creature creature = getOwner();
		Skill skill = creature.getCastingSkill();
		if (skill == null)
			return;
		creature.setCasting(null);
		if (creature.getSkillNumber() > 0)
			creature.setSkillNumber(creature.getSkillNumber() - 1);
	}

	/**
	 * Cancel current skill and remove cooldown
	 */
	public void cancelCurrentSkill() {
		if (getOwner().getCastingSkill() == null) {
			return;
		}

		Creature creature = getOwner();
		Skill castingSkill = creature.getCastingSkill();
		castingSkill.cancelCast();
		creature.removeSkillCoolDown(castingSkill.getSkillTemplate().getCooldownId());
		creature.setCasting(null);
		castingSkill.cancellStartSkillTask();
		if(creature instanceof Player)
			((Player)creature).setNextSkillUse(0);
		PacketSendUtility.broadcastPacketAndReceive(creature, new SM_SKILL_CANCEL(creature, castingSkill.getSkillTemplate().getSkillId()));
		if (getOwner().getAi2() instanceof NpcAI2) {
			NpcAI2 npcAI = (NpcAI2) getOwner().getAi2();
			npcAI.setSubStateIfNot(AISubState.NONE);
			npcAI.onGeneralEvent(AIEventType.ATTACK_COMPLETE);
			if (creature.getSkillNumber() > 0)
				creature.setSkillNumber(creature.getSkillNumber() - 1);
		}
	}

	/**
	 * Cancel use Item
	 */
	public void cancelUseItem() {
		// TODO Auto-generated method stub
	}

	@Override
	public void onDespawn() {
		cancelTask(TaskId.DECAY);

		Creature owner = getOwner();
		if (owner == null || !owner.isSpawned()) {
			return;
		}
		owner.getAggroList().clear();
		owner.getObserveController().clear();
	}

	@Override
	public void onAfterSpawn() {
		super.onAfterSpawn();
		getOwner().revalidateZones();
	}
}
