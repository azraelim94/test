/*
 * This file is part of aion-unique <aion-unique.com>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.skillengine.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.controllers.attack.AttackResult;
import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.controllers.observer.AttackCalcObserver;
import org.lightning.digital.game.controllers.observer.ObserverType;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.SkillElement;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.StatOwner;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_SKILL_ACTIVATION;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.skillengine.effect.DamageEffect;
import org.lightning.digital.game.skillengine.effect.EffectTemplate;
import org.lightning.digital.game.skillengine.effect.EffectType;
import org.lightning.digital.game.skillengine.effect.Effects;
import org.lightning.digital.game.skillengine.model.EffectReserved.ResourceType;
import org.lightning.digital.game.skillengine.periodicaction.PeriodicAction;
import org.lightning.digital.game.skillengine.periodicaction.PeriodicActions;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.aionemu.commons.utils.Rnd;

/**
 * @author ATracer
 * @modified by Wakizashi
 * @modified by Sippolo
 * @modified by kecimis
 */
public class Effect implements StatOwner {

	private Skill skill;
	private SkillTemplate skillTemplate;
	private int skillLevel;
	private int duration;
	private long endTime;
	private PeriodicActions periodicActions;
	private SkillMoveType skillMoveType = SkillMoveType.DEFAULT;
	private Creature effected;
	private Creature effector;
	private Future<?> task = null;
	private Future<?>[] periodicTasks = null;
	private Future<?> periodicActionsTask = null;
	private boolean isSubEffect = false;

	private float targetX = 0;
	private float targetY = 0;
	private float targetZ = 0;

	private int effectedHp = -1;
	
	private HashSet<EffectReserved> reserveds = new HashSet<EffectReserved>();

	/**
	 * Spell Status 1 : stumble 2 : knockback 4 : open aerial 8 : close aerial 16 : spin 32 : block 64 : parry 128 : dodge
	 * 256 : resist
	 */
	private SpellStatus spellStatus = SpellStatus.NONE;
	private DashStatus dashStatus = DashStatus.NONE;

	private AttackStatus attackStatus = AttackStatus.NORMALHIT;

	/**
	 * shield effects related
	 */
	private boolean ignoreShield = false;
	private int shieldDefense;
	private int reflectedDamage = 0;
	private int reflectedSkillId = 0;
	private int protectedSkillId = 0;
	private int protectedDamage = 0;
	private int protectorId = 0;
	private int mpAbsorbed = 0;
	private int mpShieldSkillId = 0;

	private boolean addedToController;
	private AttackCalcObserver[] attackStatusObserver;

	private AttackCalcObserver[] attackShieldObserver;

	private boolean launchSubEffect = true;
	private Effect subEffect;

	private boolean isStopped;

	private boolean isCancelOnDmg;

	private boolean subEffectAbortedBySubConditions;

	private ItemTemplate itemTemplate;

	/**
	 * Hate that will be placed on effected list
	 */
	private int tauntHate;
	/**
	 * Total hate that will be broadcasted
	 */
	private int effectHate;

	private Map<Integer, EffectTemplate> successEffects = new ConcurrentHashMap<>();

	private int carvedSignet = 0;

	private int signetBurstedCount = 0;

	protected int abnormals;

	/**
	 * Action observer that should be removed after effect end
	 */
	private ActionObserver[] actionObserver;

	float x, y, z;
	int worldId, instanceId;

	/**
	 * used to force duration, you should be very careful when to use it
	 */
	private boolean forcedDuration = false;

	private boolean isForcedEffect = false;

	/**
	 * power of effect ( used for dispels)
	 */
	private int power = 10;
	/**
	 * accModBoost used for SignetBurstEffect
	 */
	private int accModBoost = 0;

	private EffectResult effectResult = EffectResult.NORMAL;
	
	boolean endedByTime = false;
	
	private int noRemoveType;
	private boolean isProvoker;
	
	private Map<Integer, Boolean> chanceEffects = new HashMap<Integer, Boolean>();

	public final Skill getSkill() {
		return skill;
	}

	public void setAbnormal(int mask) {
		abnormals |= mask;
	}

	public int getAbnormals() {
		return abnormals;
	}
	
    public Effect() {
    }

	public Effect(Creature effector, Creature effected, SkillTemplate skillTemplate, int skillLevel, int duration) {
		this.effector = effector;
		this.effected = effected;
		this.skillTemplate = skillTemplate;
		this.skillLevel = skillLevel;
		this.duration = duration;
		this.periodicActions = skillTemplate.getPeriodicActions();

		this.power = initializePower();
	}
	
	public Effect(Creature effector, Creature effected, SkillTemplate skillTemplate, int skillLevel, int duration, int noRemoveType) {
		this(effector, effected, skillTemplate, skillLevel, duration);
		this.noRemoveType = noRemoveType;
	}

	public Effect(Creature effector, Creature effected, SkillTemplate skillTemplate, int skillLevel, int duration, ItemTemplate itemTemplate) {
		this(effector, effected, skillTemplate, skillLevel, duration);
		this.itemTemplate = itemTemplate;
	}

	public Effect(Skill skill, Creature effected, int duration, ItemTemplate itemTemplate) {
		this(skill.getEffector(), effected, skill.getSkillTemplate(), skill.getSkillLevel(), duration, itemTemplate);
		this.skill = skill;
	}

	public void setWorldPosition(int worldId, int instanceId, float x, float y, float z) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.worldId = worldId;
		this.instanceId = instanceId;
	}

	public int getEffectorId() {
		return effector.getObjectId();
	}

	public int getSkillId() {
		return skillTemplate.getSkillId();
	}

	public String getSkillName() {
		return skillTemplate.getName();
	}

	public final SkillTemplate getSkillTemplate() {
		return skillTemplate;
	}

	public SkillSubType getSkillSubType() {
		return skillTemplate.getSubType();
	}

	public String getStack() {
		return skillTemplate.getStack();
	}

	public int getSkillLevel() {
		return skillLevel;
	}

	public int getSkillStackLvl() {
		return skillTemplate.getLvl();
	}

	public SkillType getSkillType() {
		return skillTemplate.getType();
	}

	public int getDuration() {
		return duration;
	}

	public void setDuration(int newDuration) {
		this.duration = newDuration;
	}

	public Creature getEffected() {
		return effected;
	}

	public Creature getEffector() {
		return effector;
	}

	public boolean isPassive() {
		return skillTemplate.isPassive();
	}

	public void setTask(Future<?> task) {
		this.task = task;
	}

	public Future<?> getPeriodicTask(int i) {
		return periodicTasks[i - 1];
	}

	public void setPeriodicTask(Future<?> periodicTask, int i) {
		if (periodicTasks == null)
			periodicTasks = new Future<?>[4];
		this.periodicTasks[i - 1] = periodicTask;
	}

	public AttackStatus getAttackStatus() {
		return attackStatus;
	}

	public void setAttackStatus(AttackStatus attackStatus) {
		this.attackStatus = attackStatus;
	}

	public List<EffectTemplate> getEffectTemplates() {
		return skillTemplate.getEffects().getEffects();
	}

	public boolean isMphealInstant() {
		Effects effects = skillTemplate.getEffects();
		return effects != null && effects.isMpHealInstant();
	}

	public boolean isToggle() {
		return skillTemplate.getActivationAttribute() == ActivationAttribute.TOGGLE;
	}

	public boolean isChant() {
		return skillTemplate.getTargetSlot() == SkillTargetSlot.CHANT;
	}

	public int getTargetSlot() {
		return skillTemplate.getTargetSlot().ordinal();
	}

	public SkillTargetSlot getTargetSlotEnum() {
		return skillTemplate.getTargetSlot();
	}

	public int getTargetSlotLevel() {
		return skillTemplate.getTargetSlotLevel();
	}

	public DispelCategoryType getDispelCategory() {
		return skillTemplate.getDispelCategory();
	}

	public int getReqDispelLevel() {
		return skillTemplate.getReqDispelLevel();
	}

	/**
	 * @param i
	 * @return attackStatusObserver for this effect template or null
	 */
	public AttackCalcObserver getAttackStatusObserver(int i) {
		return attackStatusObserver != null ? attackStatusObserver[i - 1] : null;
	}

	/**
	 * @param attackStatusObserver
	 *          the attackCalcObserver to set
	 */
	public void setAttackStatusObserver(AttackCalcObserver attackStatusObserver, int i) {
		if (this.attackStatusObserver == null)
			this.attackStatusObserver = new AttackCalcObserver[4];
		this.attackStatusObserver[i - 1] = attackStatusObserver;
	}

	/**
	 * @param i
	 * @return attackShieldObserver for this effect template or null
	 */
	public AttackCalcObserver getAttackShieldObserver(int i) {
		return attackShieldObserver != null ? attackShieldObserver[i - 1] : null;
	}

	/**
	 * @param attackShieldObserver
	 *          the attackShieldObserver to set
	 */
	public void setAttackShieldObserver(AttackCalcObserver attackShieldObserver, int i) {
		if (this.attackShieldObserver == null)
			this.attackShieldObserver = new AttackCalcObserver[4];
		this.attackShieldObserver[i - 1] = attackShieldObserver;
	}
	
	/**
	 * @return the effectedHp
	 */
	public int getEffectedHp() {
		return effectedHp;
	}

	public EffectReserved getReserveds(int i) {
		for (EffectReserved er : this.reserveds) {
			if (er.getPosition() == i)
				return er;
		}
		return new EffectReserved(0, 0, "HP", true, false);
	}

	public void setReserveds(EffectReserved er, boolean overTimeEffect) {
		// set effected hp
		//TODO RI_ChargeAttack_G, RI_ChargingFlight_G
		boolean instantSkill = false;
		if (this.getSkill() != null && this.getSkill().isInstantSkill())
			instantSkill = true;
		if (er.getType() == ResourceType.HP	&& er.getValue() != 0 && !overTimeEffect && !instantSkill) {
			int value = (er.isDamage() ? -er.getValue() : er.getValue());
			value += effected.getLifeStats().getCurrentHp();
			if (value <= 0) {
				value = 0;
			}
			effectedHp = (int) (100f * value / effected.getLifeStats().getMaxHp());
		}

		this.reserveds.add(er);
	}
	
	public TreeSet<EffectReserved> getReservedsToSend() {
		TreeSet<EffectReserved> toSend = new TreeSet<EffectReserved>();
		
		for (EffectReserved er : this.reserveds) {
			if (er.isSend() && er.getValue() != 0)
				toSend.add(er);
		}
		
		if (toSend.isEmpty())
			toSend.add(new EffectReserved(0, 0, "HP", true, true));
		
		return toSend;
	}

	/**
	 * @return the launchSubEffect
	 */
	public boolean isLaunchSubEffect() {
		return launchSubEffect;
	}

	/**
	 * @param launchSubEffect
	 *          the launchSubEffect to set
	 */
	public void setLaunchSubEffect(boolean launchSubEffect) {
		this.launchSubEffect = launchSubEffect;
	}

	public boolean isIgnoreShield() {
		return ignoreShield;
	}

	public void setIgnoreShield(boolean ignoreShield) {
		this.ignoreShield = ignoreShield;
	}

	/**
	 * @return the shieldDefense
	 */
	public int getShieldDefense() {
		return shieldDefense;
	}

	/**
	 * @param shieldDefense
	 *          the shieldDefense to set
	 */
	public void setShieldDefense(int shieldDefense) {
		this.shieldDefense = shieldDefense;
	}

	/**
	 * reflected damage
	 * 
	 * @return
	 */
	public int getReflectedDamage() {
		return this.reflectedDamage;
	}

	public void setReflectedDamage(int value) {
		this.reflectedDamage = value;
	}

	public int getReflectedSkillId() {
		return this.reflectedSkillId;
	}

	public void setReflectedSkillId(int value) {
		this.reflectedSkillId = value;
	}

	public int getProtectedSkillId() {
		return this.protectedSkillId;
	}

	public void setProtectedSkillId(int skillId) {
		this.protectedSkillId = skillId;
	}

	public int getProtectedDamage() {
		return this.protectedDamage;
	}

	public void setProtectedDamage(int protectedDamage) {
		this.protectedDamage = protectedDamage;
	}

	public int getProtectorId() {
		return this.protectorId;
	}

	public void setProtectorId(int protectorId) {
		this.protectorId = protectorId;
	}

	/**
	 * @return the spellStatus
	 */
	public SpellStatus getSpellStatus() {
		return spellStatus;
	}

	/**
	 * @param spellStatus
	 *          the spellStatus to set
	 */
	public void setSpellStatus(SpellStatus spellStatus) {
		this.spellStatus = spellStatus;
	}

	/**
	 * @return the dashStatus
	 */
	public DashStatus getDashStatus() {
		return dashStatus;
	}

	/**
	 * @param dashStatus
	 *          the dashStatus to set
	 */
	public void setDashStatus(DashStatus dashStatus) {
		this.dashStatus = dashStatus;
	}

	/**
	 * Number of signets carved on target
	 * 
	 * @return
	 */
	public int getCarvedSignet() {
		return this.carvedSignet;
	}

	public void setCarvedSignet(int value) {
		this.carvedSignet = value;
	}

	/**
	 * @return the subEffect
	 */
	public Effect getSubEffect() {
		return subEffect;
	}

	/**
	 * @param subEffect
	 *          the subEffect to set
	 */
	public void setSubEffect(Effect subEffect) {
		this.subEffect = subEffect;
	}

	/**
	 * @param effectId
	 * @return true or false
	 */
	public boolean containsEffectId(int effectId) {
		for (EffectTemplate template : successEffects.values()) {
			if (template.getEffectid() == effectId)
				return true;
		}
		return false;
	}

	public void setForcedDuration(boolean forcedDuration) {
		this.forcedDuration = forcedDuration;
	}

	public void setIsForcedEffect(boolean isForcedEffect) {
		this.isForcedEffect = isForcedEffect;
	}

	public boolean getIsForcedEffect() {
		return this.isForcedEffect || DataManager.MATERIAL_DATA.isMaterialSkill(this.getSkillId());
	}

	public boolean isPhysicalEffect() {
		for (EffectTemplate template : getEffectTemplates()) {
			return template.getElement() == SkillElement.NONE;
		}
		return false;
	}

	/**
	 * Correct lifecycle of Effect - INITIALIZE - APPLY - START - END
	 */

	/**
	 * Do initialization with proper calculations
	 */
	public void initialize() {
		if (skillTemplate.getEffects() == null)
			return;
		
		for(EffectTemplate template : getEffectTemplates()) {
			if(template.getPreEffectProb() < 100) {
				if(Rnd.get(0, 100) <= template.getPreEffectProb())
					this.chanceEffects.put(template.getPosition(), true);
				else
					this.chanceEffects.put(template.getPosition(), false);
			}
			else {
				this.chanceEffects.put(template.getPosition(), true);
			}
		}

		for (EffectTemplate template : getEffectTemplates()) {
			template.calculate(this);
		}
		
		if (!successEffects.isEmpty()) {
			if (effected != null && effected.getEffectController().searchConflict(this)) {
				List<EffectTemplate> effectToRemove = successEffects.values().stream().filter(p-> !(p instanceof DamageEffect)).collect(Collectors.toList());
				successEffects.values().removeAll(effectToRemove);
				return;
			}
		}

		for (EffectTemplate template : getEffectTemplates()) {
			template.calculateHate(this);
		}
		
		if (!isInSuccessEffects(1)) {
			successEffects.clear();
		}
		
		if (this.isLaunchSubEffect()) {
			for (EffectTemplate template : successEffects.values()) {
				template.calculateSubEffect(this);
			}
		}

		if (successEffects.isEmpty()) {
			if (isPhysicalEffect()) {
				if (getAttackStatus() == AttackStatus.CRITICAL)
					setAttackStatus(AttackStatus.CRITICAL_DODGE);
				else
					setAttackStatus(AttackStatus.DODGE);
				setSpellStatus(SpellStatus.DODGE2);
				skillMoveType = SkillMoveType.DODGE;
				effectResult = EffectResult.DODGE;
				
			}
			else {
				if (getAttackStatus() == AttackStatus.CRITICAL)
					setAttackStatus(AttackStatus.CRITICAL_RESIST);// TODO recheck
				else {
					setAttackStatus(AttackStatus.RESIST);
				}
				setSpellStatus(SpellStatus.NONE);
				effectResult = EffectResult.RESIST;
			}
		}
		
		if (effected != null && effector.getObjectId() != effected.getObjectId() && !this.isDamageEffect() && this.getTargetSlotEnum() == SkillTargetSlot.DEBUFF) {
			AttackResult attackResult = new AttackResult(0, AttackStatus.NORMALHIT, HitType.SKILL);
			List<AttackResult> attackList = new ArrayList<AttackResult>();
			attackList.add(attackResult);
			effected.getObserveController().checkShieldStatus(attackList, this, effector);
			this.setReflectedDamage(attackResult.getReflectedDamage());
			this.setReflectedSkillId(attackResult.getReflectedSkillId());
			this.setShieldDefense(attackResult.getShieldType());
		}

		// set spellstatus for sm_castspell_end packet
		switch (AttackStatus.getBaseStatus(getAttackStatus())) {
			case DODGE:
				setSpellStatus(SpellStatus.DODGE);
				break;
			case PARRY:
				if (getSpellStatus() == SpellStatus.NONE)
					setSpellStatus(SpellStatus.PARRY);
				break;
			case BLOCK:
				if (getSpellStatus() == SpellStatus.NONE)
					setSpellStatus(SpellStatus.BLOCK);
				break;
			case RESIST:
				setSpellStatus(SpellStatus.RESIST);
				break;
		default:
			break;
		}
	}

	/**
	 * Apply all effect templates
	 */
	public void applyEffect() {
		/**
		 * broadcast final hate to all visible objects
		 */
		// TODO hostile_type?
		if (effectHate != 0) {
			if (getEffected() instanceof Npc && !isDelayedDamage() && !isPetOrder() && !isSummoning())
				getEffected().getAggroList().addHate(effector, 1);

			effector.getController().broadcastHate(effectHate);
		}

		if (skillTemplate.getEffects() == null || successEffects.isEmpty())
			return;

		for (EffectTemplate template : successEffects.values()) {
			if (getEffected() != null) {
				if (getEffected().getLifeStats().isAlreadyDead() && !skillTemplate.hasResurrectEffect()) {
					continue;
				}
				WorldActionService.getInstance().onApplyEffect(getEffector(), getEffected(), this.getSkillId());
			}
			template.applyEffect(this);
			template.startSubEffect(this);
		}
	}

	/**
	 * Start effect which includes: - start effect defined in template - start subeffect if possible - activate toogle
	 * skill if needed - schedule end of effect
	 */
	public void startEffect(boolean restored) {
		if (successEffects.isEmpty())
			return;
		
		if (itemTemplate != null) {
			noRemoveType = 1;
		}

		shedulePeriodicActions();

		for (EffectTemplate template : successEffects.values()) {
			template.startEffect(this);
			checkUseEquipmentConditions();
			checkCancelOnDmg();
		}
		
		if (isToggle() && effector instanceof Player) {
			activateToggleSkill();
		}
		if (!restored && !forcedDuration)
			duration = getEffectsDuration();
		if (isToggle())
			duration = skillTemplate.getToggleTimer();
		if (duration == 0)
			return;
		
		if(effector instanceof Player) {
			Player player = (Player) effector;
			duration = WorldActionService.getInstance().getEffectDuration(player, this);
		}
		
		endTime = System.currentTimeMillis() + duration;

		task = ThreadPoolManager.getInstance().schedule(() -> {
			endEffect(true, true);
		}, duration);
	}

	/**
	 * Will activate toggle skill and start checking task
	 */
	private void activateToggleSkill() {
		PacketSendUtility.sendPacket((Player) effector, new SM_SKILL_ACTIVATION(getSkillId(), true));
	}

	/**
	 * Will deactivate toggle skill and stop checking task
	 */
	private void deactivateToggleSkill() {
		PacketSendUtility.sendPacket((Player) effector, new SM_SKILL_ACTIVATION(getSkillId(), false));
	}

	/**
	 * End effect and all effect actions This method is synchronized and prevented to be called several times which could
	 * cause unexpected behavior
	 */
	public synchronized void endEffect(boolean replacement, boolean endedByTime) {
		if (isStopped)
			return;

		if (endedByTime)
			this.setEndedByTime(true);
		
		for (EffectTemplate template : successEffects.values()) {
			template.endEffect(this);
		}

		// TODO better way to finish
		if (getSkillTemplate().getTargetSlot() == SkillTargetSlot.SPEC2) {
			getEffected().getLifeStats().increaseHp((int) (getEffected().getLifeStats().getMaxHp() * 0.2));
			getEffected().getLifeStats().increaseMp((int) (getEffected().getLifeStats().getMaxMp() * 0.2));
		}

		try {
			if (effected instanceof Player) {
				if (isToggle()) {
					deactivateToggleSkill();
				}
			}
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
		

		stopTasks();
		effected.getEffectController().clearEffect(this, replacement);
		if (this.isStumbleEffect() || this.isOpenAerialEffect()) {
			if (effected instanceof Player) {
				((Player) effected).setStumbleBug(true);
			}
		}
		this.isStopped = true;
		if (getEffected() != null)
			WorldActionService.getInstance().onEndEffect(getEffector(), getEffected(), this.getSkillId());
	}
	
	public void endEffect() {
		endEffect(true, false);
	}

	/**
	 * Stop all scheduled tasks
	 */
	public void stopTasks() {
		if (task != null) {
			task.cancel(false);
			task = null;
		}

		if (periodicTasks != null) {
			for (Future<?> periodicTask : this.periodicTasks) {
				if (periodicTask != null) {
					periodicTask.cancel(false);
					periodicTask = null;
				}
			}
		}

		stopPeriodicActions();
	}

	/**
	 * Time till the effect end
	 * 
	 * @return
	 */
	public int getRemainingTime() {
		return this.getDuration() >= 86400000 ? -1 : (int) (endTime - System.currentTimeMillis());
	}

	/**
	 * @return the endTime
	 */
	public long getEndTime() {
		return endTime;
	}

	/**
	 * PVP damage ration
	 * 
	 * @return
	 */
	public int getPvpDamage() {
		return skillTemplate.getPvpDamage();
	}

	public ItemTemplate getItemTemplate() {
		return itemTemplate;
	}

	/**
	 * Try to add this effect to effected controller
	 */
	public void addToEffectedController() {
		if ((!addedToController) && (effected.getLifeStats() != null) && (!effected.getLifeStats().isAlreadyDead())) {
			effected.getEffectController().addEffect(this);
			addedToController = true;
		}
	}

	/**
	 * @return the effectHate
	 */
	public int getEffectHate() {
		return effectHate;
	}

	/**
	 * @param effectHate
	 *          the effectHate to set
	 */
	public void setEffectHate(int effectHate) {
		this.effectHate = effectHate;
	}

	/**
	 * @return the tauntHate
	 */
	public int getTauntHate() {
		return tauntHate;
	}

	/**
	 * @param tauntHate
	 *          the tauntHate to set
	 */
	public void setTauntHate(int tauntHate) {
		this.tauntHate = tauntHate;
	}

	/**
	 * @param i
	 * @return actionObserver for this effect template
	 */
	public ActionObserver getActionObserver(int i) {
		return actionObserver != null ? actionObserver[i - 1] : null;
	}

	/**
	 * @param observer
	 *          the observer to set
	 */
	public void setActionObserver(ActionObserver observer, int i) {
		if (actionObserver == null)
			actionObserver = new ActionObserver[4];
		actionObserver[i - 1] = observer;
	}

	public void addSucessEffect(EffectTemplate effect) {
		successEffects.put(effect.getPosition(), effect);
	}

	public boolean isInSuccessEffects(int position) {
		if (successEffects.get(position) != null)
			return true;

		return false;
	}
	
	public EffectTemplate effectInPos(int pos) {
		return successEffects.get(pos);
	}

	/**
	 * @return
	 */
	public Collection<EffectTemplate> getSuccessEffect() {
		return successEffects.values();
	}
	
	public void addAllEffectToSucess() {
		successEffects.clear();
		for (EffectTemplate template : getEffectTemplates()) {
			successEffects.put(template.getPosition(), template);
		}
	}

	public void clearSucessEffects() {
		successEffects.clear();
	}

	private void shedulePeriodicActions() {
		if (periodicActions == null || periodicActions.getPeriodicActions() == null || periodicActions.getPeriodicActions().isEmpty())
			return;
		int checktime = periodicActions.getChecktime();
		periodicActionsTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			for (PeriodicAction action : periodicActions.getPeriodicActions())
				action.act(Effect.this);
		}, checktime, checktime);
	}

	private void stopPeriodicActions() {
		if (periodicActionsTask != null) {
			periodicActionsTask.cancel(false);
			periodicActionsTask = null;
		}
	}

	public int getEffectsDuration() {
		int duration = 0;

		// iterate skill's effects until we can calculate a duration time, which is valid for all of them
		Iterator<EffectTemplate> itr = successEffects.values().iterator();
		while (itr.hasNext() && duration == 0) {
			EffectTemplate et = itr.next();
			int effectDuration = et.getDuration2() + et.getDuration1() * getSkillLevel();
			if (et.getRandomTime() > 0)
				effectDuration -= Rnd.get(et.getRandomTime());
			duration = duration > effectDuration ? duration : effectDuration;
		}

		// adjust with BOOST_DURATION
		switch (skillTemplate.getSubType()) {
			case BUFF:
				duration = effector.getGameStats().getStat(StatEnum.BOOST_DURATION_BUFF, duration).getCurrent();
				break;
		}

		// adjust with pvp duration
		if ((effected instanceof Summon || effected instanceof Player) && skillTemplate.getPvpDuration() != 0)
			duration = duration * skillTemplate.getPvpDuration() / 100;
		
		if(PvpServerConfig.NEW_CHARACTERS_INFINITE_SCROLLS_AND_POTIONS) {
			switch(skillTemplate.getStack()) {
				case "ITEM_SPEED_ATK":
				case "ITEM_SPEED_RUN":
				case "ITEM_SPEED_BOOSTCASTINGTIME":
				case "ITEM_SPEED_FLY":
				case "ITEM_SCROLL_CRITICAL_PHY_70A":
				case "ITEM_SCROLL_CRITICAL_MAG_70A":
				case "ITEM_SCROLL_REGIST_EARTH":
				case "ITEM_SCROLL_REGIST_AIR":
				case "ITEM_SCROLL_REGIST_WATER":
				case "ITEM_SCROLL_REGIST_FIRE":
				case "ITEM_SCROLL_CRITICAL_PHYRESIST":
				case "ITEM_CRITICAL_PHYRESIST":
				case "ITEM_CRITICAL_MAGRESIST":
				case "ITEM_SCROLL_CRITICAL_MAG":
				case "ITEM_SCROLL_CRITICAL_PHY":
					break;
			}
			if(itemTemplate != null) {
				switch(itemTemplate.getTemplateId()) {
					case 164002119:
					case 164002120:
					case 160001316:
					case 164002272:
					case 164000257:
					case 164000258:
						break;
				}
			}
		}


		if (duration > 86400000)
			duration = 86400000;

		return duration;
	}
	
	public void removeSucessEffectsWithoutDamage() {
		Iterator<Map.Entry<Integer, EffectTemplate>> iterator = successEffects.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<Integer, EffectTemplate> effect = iterator.next();
			if (effect.getValue() instanceof DamageEffect)
				continue;
			iterator.remove();
		}
	}

	public boolean isDeityAvatar() {
		return skillTemplate.isDeityAvatar();
	}

	/**
	 * @return the x
	 */
	public float getX() {
		return x;
	}

	/**
	 * @return the y
	 */
	public float getY() {
		return y;
	}

	/**
	 * @return the z
	 */
	public float getZ() {
		return z;
	}

	public int getWorldId() {
		return worldId;
	}

	public int getInstanceId() {
		return instanceId;
	}

	/**
	 * @return the skillMoveType
	 */
	public SkillMoveType getSkillMoveType() {
		return skillMoveType;
	}

	/**
	 * @param skillMoveType
	 *          the skillMoveType to set
	 */
	public void setSkillMoveType(SkillMoveType skillMoveType) {
		this.skillMoveType = skillMoveType;
	}

	/**
	 * @return the targetX
	 */
	public float getTargetX() {
		return targetX;
	}

	/**
	 * @return the targetY
	 */
	public float getTargetY() {
		return targetY;
	}

	/**
	 * @return the targetZ
	 */
	public float getTargetZ() {
		return targetZ;
	}

	public void setTargetLoc(float x, float y, float z) {
		this.targetX = x;
		this.targetY = y;
		this.targetZ = z;
	}

	public void setSubEffectAborted(boolean value) {
		this.subEffectAbortedBySubConditions = value;
	}

	public boolean isSubEffectAbortedBySubConditions() {
		return this.subEffectAbortedBySubConditions;
	}

	/**
	 * Check all in use equipment conditions
	 * 
	 * @return true if all conditions have been satisfied
	 */
	private boolean useEquipmentConditionsCheck() {
		/*Conditions useEquipConditions = skillTemplate.getUseEquipmentconditions();
		return useEquipConditions != null ? useEquipConditions.validate(this) : true;*/
		return true;
	}

	/**
	 * Check use equipment conditions by adding Unequip observer if needed
	 */
	private void checkUseEquipmentConditions() {
		// If skill has use equipment conditions
		// Observe for unequip event and remove effect if event occurs
		if ((getSkillTemplate().getUseEquipmentconditions() != null)
			&& (getSkillTemplate().getUseEquipmentconditions().getConditions().size() > 0)) {
			ActionObserver observer = new ActionObserver(ObserverType.UNEQUIP) {

				@Override
				public void unequip(Item item, Player owner) {
					if (!useEquipmentConditionsCheck()) {
						endEffect();
						if (this != null)
							effected.getObserveController().removeObserver(this);
					}
				}
			};
			effected.getObserveController().addObserver(observer);
		}
	}

	/**
	 * Add Attacked/Dot_Attacked observers if this effect needs to be removed on damage received by effected
	 */
	private void checkCancelOnDmg() {
		if (isCancelOnDmg()) {
			effected.getObserveController().attach(new ActionObserver(ObserverType.ATTACKED) {

				@Override
				public void attacked(Creature creature) {
					effected.getEffectController().removeEffect(getSkillId());
				}
			});

			effected.getObserveController().attach(new ActionObserver(ObserverType.DOT_ATTACKED) {

				@Override
				public void dotattacked(Creature creature, Effect dotEffect) {
					effected.getEffectController().removeEffect(getSkillId());
				}
			});
		}
	}

	public void setCancelOnDmg(boolean value) {
		this.isCancelOnDmg = value;
	}

	public boolean isCancelOnDmg() {
		return this.isCancelOnDmg;
	}

	public void endEffects() {
		for (EffectTemplate template : successEffects.values()) {
			template.endEffect(this);
		}
	}

	private int initializePower() {
		// tweak for pet order spirit substitution and bodyguard
		if (skillTemplate.getActivationAttribute().equals(ActivationAttribute.MAINTAIN)) {
			return 30;
		}
		else if (skillTemplate.getActivationAttribute().equals(ActivationAttribute.TOGGLE)) {
			return 60;
		}
		switch (skillTemplate.getName()) {
			case "Explosion of Wrath": // Tahabata fear
			case "Soul Petrify": // Tahabata paralyse
			case "Protective Shield":
				return 30;
			case "Surkana Aetheric Field":
			case "Tremor Effect":
				return 60;
			case "Sap Damage":
			case "Resistance":
			case "Weeping Curtain":
			case "Submissive Strike":
			case "Spinning Smash":
			case "Conqueror's Strike":
			case "Weaken":
			case "Canyonguard's Target":
			case "Relic Explosion":
			case "Ide Shielding" :
				return 255;

		}
		if (skillTemplate.getGroup() != null) {
			switch (skillTemplate.getGroup()) {
				case "PR_GODSVOICE":// Word of Destruction I
				case "RA_SILENTARROW":
					return 20;
				case "WA_STEADINESS":// Unwavering Devotion
				case "KN_IRONBODY":// Iron Skin
				case "FI_CRUSADE": // Nezekans Blessing
				case "FI_BERSERK": // Zikels Threat
				case "KN_PURIFYWING":// Prayer of Freedom
				case "EL_ORDER_SACRIFICE":// Spirit Substitution
				case "EL_ETERNALSHIELD": // Spirit Preserve
				case "CH_IMPROVEDBODY": // Elemental Screen
				case "WI_GAINMANA": // Gain Mana
				case "RA_SHOCKARROW":// Shock Arrow
				case "RA_ROOTARROW":
				case "FI_ANKLEGRAB":// Ankle Snare
				case "WI_COUNTERMAGIC":// Curse Of Weakness
				case "PR_PAINLINKS":// Chain of Suffering
				case "CH_ETERNALSEAL": // Stilling Word
				case "EL_DECAYINGWING":
				case "AS_VENOMSTAB":
				case "CH_SOAREDROCK":
				case "EL_HELLCURSE":
					return 30;
				case "EL_PLAGUESWAM":// Cursecloud
				case "BA_SONGOFBRAVE":
					return 40; // need 2 cleric dispels or potions
				case "BA_SONGOFFIRM":
				case "KN_INVINSIBLEPROTECT": // Empyrean Providence
				case "EL_WATERFEAR":
				case "EL_FIREFEAR":
					return 50;
				case "RI_MAGNETICFIELD":
					return 255;
			}
		}
		return 10;
	}

	/**
	 * @return the power
	 */
	public int getPower() {
		return power;
	}

	/**
	 * @param power
	 *          the power to set
	 */
	public void setPower(int power) {
		this.power = power;
	}

	public int removePower(int power) {
		this.power -= power;

		return this.power;
	}

	public void setAccModBoost(int accModBoost) {
		this.accModBoost = accModBoost;
	}

	public int getAccModBoost() {
		return this.accModBoost;
	}
	/**
	 * functions that check for given effecttype
	 */
	public boolean isHideEffect() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.HIDE);
	}

	public boolean isParalyzeEffect() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.PARALYZE);
	}
	
	public boolean isStunEffect() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.STUN);
	}

	public boolean isSanctuaryEffect() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.SANCTUARY);
	}

	public boolean isDamageEffect() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isDamageEffect();
	}

	public boolean isXpBoost() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.XPBOOST);
	}

	public boolean isNoDeathPenalty() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.NODEATHPENALTY);
	}

	public boolean isNoResurrectPenalty() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.NORESURRECTPENALTY);
	}

	public boolean isHiPass() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.HIPASS);
	}
	
	public boolean isDelayedDamage() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.DELAYEDSPELLATTACKINSTANT);
	}

	public boolean isPetOrder() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.PETORDERUSEULTRASKILL);
	}

	public boolean isSummoning() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isSummoning();
	}
	
	public boolean isPetOrderUnSummonEffect() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.PETORDERUNSUMMON);
	}
	
	public boolean isSleepEffect() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.SLEEP);
	}

	/**
	 * @return the signetBurstedCount
	 */
	public int getSignetBurstedCount() {
		return signetBurstedCount;
	}

	/**
	 * @param signetBurstedCount
	 *          the signetBurstedCount to set
	 */
	public void setSignetBurstedCount(int signetBurstedCount) {
		this.signetBurstedCount = signetBurstedCount;
	}

	public final EffectResult getEffectResult() {
		return effectResult;
	}

	public final void setEffectResult(EffectResult effectResult) {
		this.effectResult = effectResult;
	}
	/**
	 * @return the endedByTime
	 */
	public boolean isEndedByTime() {
		return endedByTime;
	}

	
	/**
	 * @param endedByTime the endedByTime to set
	 */
	public void setEndedByTime(boolean endedByTime) {
		this.endedByTime = endedByTime;
	}

	public boolean isSubEffect() {
		return isSubEffect;
	}

	public void setSubEffect(boolean isSubEffect) {
		this.isSubEffect = isSubEffect;
	}

	public int getMpAbsorbed() {
		return mpAbsorbed;
	}

	public void setMpAbsorbed(int mpAbsorbed) {
		this.mpAbsorbed = mpAbsorbed;
	}

	
	/**
	 * @return the mpShieldSkillId
	 */
	public int getMpShieldSkillId() {
		return mpShieldSkillId;
	}

	
	/**
	 * @param mpShieldSkillId the mpShieldSkillId to set
	 */
	public void setMpShieldSkillId(int mpShieldSkillId) {
		this.mpShieldSkillId = mpShieldSkillId;
	}
	
	public EffectTemplate getFirstSuccessEffect() {
		for (EffectTemplate et : getSuccessEffect()) {
			return et;
		}
		
		return null;
	}
	
	public int getNoRemoveType() {
		return noRemoveType;
	}
	
	public void setNoRemoveType(int type) {
		this.noRemoveType = type;
	}

	public boolean isProvoker() {
		return isProvoker;
	}

	public void setProvoker(boolean isProvoker) {
		this.isProvoker = isProvoker;
	}
	
	public boolean isPreEffectProbSuccess(int position) {
		return this.chanceEffects.get(position);
	}
	
	public boolean isStumbleEffect() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.STUMBLE);
	}

	public boolean isOpenAerialEffect() {
		return this.getSkillTemplate().getEffects() != null && this.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.OPENAERIAL);
	}
}
