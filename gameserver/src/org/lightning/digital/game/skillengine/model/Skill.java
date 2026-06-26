/*
 Aion-Core
 */
package org.lightning.digital.game.skillengine.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.GeoDataConfig;
import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.configs.main.SecurityConfig;
import org.lightning.digital.game.controllers.PlayerController;
import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.controllers.observer.StartMovingListener;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.ai.handler.ShoutEventHandler;
import org.lightning.digital.game.engines.ai.managers.SkillAttackManager;
import org.lightning.digital.game.engines.ai.models.AISubState;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.Stat2;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_CASTSPELL;
import org.lightning.digital.game.network.aion.serverpackets.SM_CASTSPELL_RESULT;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUIT_RESPONSE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.restrictions.RestrictionsManager;
import org.lightning.digital.game.services.MotionLoggingService;
import org.lightning.digital.game.services.item.ItemPacketService.ItemUpdateType;
import org.lightning.digital.game.skillengine.action.Action;
import org.lightning.digital.game.skillengine.action.Actions;
import org.lightning.digital.game.skillengine.condition.Conditions;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.skillengine.effect.EffectTemplate;
import org.lightning.digital.game.skillengine.effect.EffectType;
import org.lightning.digital.game.skillengine.properties.FirstTargetAttribute;
import org.lightning.digital.game.skillengine.properties.Properties;
import org.lightning.digital.game.skillengine.properties.Properties.CastState;
import org.lightning.digital.game.skillengine.properties.TargetRangeAttribute;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * @author ATracer Modified by Wakzashi
 */
public class Skill {

	protected SkillMethod skillMethod = SkillMethod.CAST;

	protected List<Creature> effectedList;

	private Creature firstTarget;

	protected Creature effector;
	private int skillLevel;

	private int skillStackLvl;

	protected StartMovingListener conditionChangeListener;

	protected SkillTemplate skillTemplate;

	private boolean firstTargetRangeCheck = true;

	protected ItemTemplate itemTemplate;
	protected int itemObjectId = 0;

	private int targetType;

	protected boolean chainSuccess = true;

	protected boolean isCancelled = false;
	protected boolean blockedPenaltySkill = false;

	protected float x;
	protected float y;
	protected float z;
	private byte h;

	protected int boostSkillCost;

	private FirstTargetAttribute firstTargetAttribute;
	private TargetRangeAttribute targetRangeAttribute;

	/**
	 * Duration that depends on BOOST_CASTING_TIME
	 */
	protected int duration;
	protected int hitTime;// from CM_CASTSPELL
	private int serverTime;// time when effect is applied
	private long castStartTime;
	
	protected String chainCategory = null;
	private volatile boolean isMultiCast = false;
	private List<ChargedSkill> chargeSkillList = new ArrayList<ChargedSkill>();
	private boolean skillConflict;
	private boolean instantSkill;
	private long finalTime;

	public enum SkillMethod {
		CAST,
		ITEM,
		PASSIVE,
		PROVOKED,
		CHARGE;
	}

	private Logger log = LoggerFactory.getLogger(Skill.class);

	private Map<ChargedSkill, Integer> chargeSkillMap = new HashMap<ChargedSkill, Integer>();

	private int chargeSkillDuration;

	private Future<?> startSkillTask;

	/**
	 * Each skill is a separate object upon invocation Skill level will be populated from player SkillList
	 * 
	 * @param skillTemplate
	 * @param effector
	 * @param world
	 */
	public Skill(SkillTemplate skillTemplate, Player effector, Creature firstTarget) {
		this(skillTemplate, effector, effector.getSkillList().getSkillLevel(skillTemplate.getSkillId()), firstTarget, null);
	}

	public Skill(SkillTemplate skillTemplate, Player effector, Creature firstTarget, int skillLevel) {
		this(skillTemplate, effector, skillLevel, firstTarget, null);
	}

	/**
	 * @param skillTemplate
	 * @param effector
	 * @param skillLvl
	 * @param firstTarget
	 */
	public Skill(SkillTemplate skillTemplate, Creature effector, int skillLvl, Creature firstTarget, ItemTemplate itemTemplate) {
		this.effectedList = new ArrayList<Creature>();
		this.conditionChangeListener = new StartMovingListener();
		this.firstTarget = firstTarget;
		this.skillLevel = skillLvl;
		this.skillStackLvl = skillTemplate.getLvl();
		this.skillTemplate = skillTemplate;
		this.effector = effector;
		this.duration = skillTemplate.getDuration();
		this.itemTemplate = itemTemplate;

		if (itemTemplate != null)
			skillMethod = SkillMethod.ITEM;
		else if (skillTemplate.isPassive())
			skillMethod = SkillMethod.PASSIVE;
		else if (skillTemplate.isProvoked())
			skillMethod = SkillMethod.PROVOKED;
		else if (skillTemplate.isCharge())
			skillMethod = SkillMethod.CHARGE;
	}

	/**
	 * Check if the skill can be used
	 * 
	 * @return True if the skill can be used
	 */
	public boolean canUseSkill(CastState castState) {
		Properties properties = skillTemplate.getProperties();
		if (properties != null && !properties.validate(this, castState)) {
			log.debug("properties failed");
			return false;
		}

		if (!preCastCheck())
			return false;

		// check for counter skill
		if (effector instanceof Player) {
			Player player = (Player) effector;
			if (this.skillTemplate.getCounterSkill() != null) {
				long time = player.getLastCounterSkill(skillTemplate.getCounterSkill());
				if ((time + 5000) < System.currentTimeMillis()) {
					log.debug("chain skill failed, too late");
					return false;
				}
			}
			
			if (skillMethod == SkillMethod.ITEM && duration > 0 && player.getMoveController().isInMove()) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_ITEM_CANCELED(new DescriptionId(getItemTemplate().getNameId())));
				return false;
			}
		}
		
		return validateEffectedList();
	}
	
	protected boolean validateEffectedList() {
		Iterator<Creature> effectedIter = effectedList.iterator();
		while (effectedIter.hasNext()) {
			Creature effected = effectedIter.next();
			if (effected == null)
				effected = effector;

			if (effector instanceof Player) {
				if (!RestrictionsManager.canAffectBySkill((Player) effector, effected, this))
					effectedIter.remove();
			}
			else {
				if (effector.getEffectController().isInAnyAbnormalState(AbnormalState.CANT_ATTACK_STATE))
					effectedIter.remove();
			}
		}

		// TODO: Enable non-targeted, non-point AOE skills to trigger.
		if (targetType == 0 && effectedList.isEmpty() && firstTargetAttribute != FirstTargetAttribute.ME
			&& targetRangeAttribute != TargetRangeAttribute.AREA) {
			log.debug("targettype failed");
			if (effector instanceof Player) {
				PacketSendUtility.sendPacket((Player) effector, SM_SYSTEM_MESSAGE.STR_SKILL_TARGET_IS_NOT_VALID);
			}
			return false;
		}
		
		return true;	
	}

	/**
	 * Skill entry point
	 * 
	 * @return true if usage is successfull
	 */
	public boolean useSkill() {
		return useSkill(true, true);
	}

	public boolean useNoAnimationSkill() {
		return useSkill(false, true);
	}

	public boolean useWithoutPropSkill() {
		return useSkill(false, false);
	}

	private boolean useSkill(boolean checkAnimation, boolean checkproperties) {
		if (effector.getCastingSkill() != null)
			effector.getCastingSkill().cancellStartSkillTask();

		if (!preUsageCheck()) {
			effector.getController().cancelCurrentSkill();
			return false;
		}
		
		boostSkillCost = 0;
		effector.getObserveController().notifyBoostSkillCostObservers(this);
		
		if (checkproperties && !canUseSkill(CastState.CAST_START)) {
			return false;
		}
		
		calculateSkillDuration();

		if (checkAnimation && !checkAnimationTime()) {
			log.debug("check animation time failed");
			return false;
		}

		// notify skill use observers
		if (skillMethod == SkillMethod.CAST || skillMethod == SkillMethod.ITEM || skillMethod == SkillMethod.CHARGE)
			effector.getObserveController().notifyStartSkillCastObservers(this);

		// start casting
		effector.setCasting(this);

		// log skill time if effector instance of player
		// TODO config
		if (effector instanceof Player) {
			MotionLoggingService.getInstance().logTime((Player) effector, this.getSkillTemplate(), this.getHitTime(),
				MathUtil.getDistance(effector, firstTarget));
			//мувшоты и джампы
			if (skillMethod != SkillMethod.CHARGE)
				((Player) effector).setNextSkillUse(System.currentTimeMillis() + finalTime + this.duration + 25);
			if (skillMethod != SkillMethod.ITEM) {
				if (((PlayerController) effector.getController()).isUnderStance()) {
					((PlayerController) effector.getController()).stopStance();
				}
			}
		}

		// send packets to start casting
		if (skillMethod == SkillMethod.CAST || skillMethod == SkillMethod.ITEM || skillMethod == SkillMethod.CHARGE) {
			castStartTime = System.currentTimeMillis();
			startCast();
				
			if (effector instanceof Npc) {
				Npc npc = (Npc) effector;
				((NpcAI2) npc.getAi2()).setSubStateIfNot(AISubState.CAST);
				((NpcAI2) npc.getAi2()).cancelSkillUseTask();
			}
		}

		effector.getObserveController().attach(conditionChangeListener);
		
		if (this.duration > 0) {
			schedule(this.duration);
		}
		else {
			endCast();
		}
		return true;
	}

	private void setCooldowns() {
		int cooldown = effector.getSkillCooldown(skillTemplate);
		if (cooldown != 0) {
			if(skillTemplate.getCooldownDeltaLv() != 0)
				cooldown = cooldown + skillTemplate.getCooldownDeltaLv() * this.skillLevel;
			effector.setSkillCoolDown(skillTemplate.getCooldownId(), cooldown * 100 + System.currentTimeMillis());
			effector.setSkillCoolDownBase(skillTemplate.getCooldownId(), System.currentTimeMillis());
		}
	}
	
	public int getCooldown() {
		int cooldown = effector.getSkillCooldown(skillTemplate);
		if (cooldown != 0)
			if(skillTemplate.getCooldownDeltaLv() != 0)
				cooldown = cooldown + skillTemplate.getCooldownDeltaLv() * this.skillLevel;
		return cooldown;
	}

	protected void calculateSkillDuration() {
		// Skills that are not affected by boost casting time
		if (skillMethod == SkillMethod.CHARGE) {
			// calculate duration for charge
			chargeSkillDuration = duration;

			for (int i = 0; i < this.getChargeSkillList().size(); i++) {
				ChargedSkill skill = this.getChargeSkillList().get(i);
				int time = 0;
				if (!isCastTimeFixed()) {
					time = effector.getGameStats().getChargeSkillCastTime(skill.getTime());
				}
				else {
					time = skill.getTime();
				}
				chargeSkillMap.put(skill, time);
				
			}
			
			if (!isCastTimeFixed()) {
				this.duration = effector.getGameStats().getChargeSkillCastTime(this.duration);
			}
		}
		else {
			duration = 0;
			int boostValue = 0;
			boolean noBaseDurationCap = false;
		if (skillTemplate.getType() == SkillType.MAGICAL) {
			duration = effector.getGameStats().getPositiveReverseStat(StatEnum.BOOST_CASTING_TIME, skillTemplate.getDuration());
			boostValue = effector.getGameStats().getPositiveReverseStat(StatEnum.BOOST_CASTING_TIME_SKILL, skillTemplate.getDuration());
			switch (skillTemplate.getSubType()) {
				case SUMMON:
					boostValue = effector.getGameStats().getPositiveReverseStat(StatEnum.BOOST_CASTING_TIME_SUMMON, boostValue);
					if (effector.getEffectController().hasAbnormalEffect(3779))
						noBaseDurationCap = true;
					break;
				case SUMMONHOMING:
					boostValue = effector.getGameStats().getPositiveReverseStat(StatEnum.BOOST_CASTING_TIME_SUMMONHOMING, boostValue);
					if (effector.getEffectController().hasAbnormalEffect(3779))
						noBaseDurationCap = true;
					break;
				case SUMMONTRAP:
					int tempBoostVal = boostValue;
					boostValue = effector.getGameStats().getPositiveReverseStat(StatEnum.BOOST_CASTING_TIME_TRAP, boostValue);
					if (boostValue == 0 && duration < tempBoostVal) {
						boostValue = tempBoostVal - duration;
					}
					if (effector.getEffectController().hasAbnormalEffect(913))
						noBaseDurationCap = true;
					break;
				case HEAL:
					boostValue = effector.getGameStats().getPositiveReverseStat(StatEnum.BOOST_CASTING_TIME_HEAL, boostValue);
					break;
				case ATTACK:
					boostValue = effector.getGameStats().getPositiveReverseStat(StatEnum.BOOST_CASTING_TIME_ATTACK, boostValue);
					break;
			}
			duration -= skillTemplate.getDuration() - boostValue;	
		}
		else
			duration = skillTemplate.getDuration();

		// 70% of base skill duration cap
		// No cast speed cap for skill Summoning Alacrity I(skillId: 1778) and Nimble Fingers I(skillId: 2386)
		if (!noBaseDurationCap) {
			int baseDurationCap = Math.round(skillTemplate.getDuration() * 0.25f);
			if (duration < baseDurationCap) {
				duration = baseDurationCap;
			}
		}

		if (effector instanceof Player) {
			if (this.isMulticast()
				&& ((Player) effector).getChainSkills().getChainCount((Player) effector, this.getSkillTemplate(), this.chainCategory) != 0) {
				duration = 0;
			}
		}
		
		
		if (isCastTimeFixed()) {
			duration = skillTemplate.getDuration();
		}
		}
		
		if (duration < 0) {
			duration = 0;
		}
	}

	private boolean checkAnimationTime() {
		if (!(effector instanceof Player) || skillMethod != SkillMethod.CAST)// TODO item skills?
			return true;
		Player player = (Player) effector;

		// if player is without weapon, dont check animation time
		if (player.getEquipment().getMainHandWeaponType() == null)
			return true;

		/**
		 * exceptions for certain skills -herb and mana treatment -traps
		 */
		if (this.getSkillTemplate().getGroup() != null) {
			switch (this.getSkillTemplate().getGroup()) {
			case "MENDING_L": // Bandage Heal
			case "MENDING": //Herb Treatment
			case "AROMATHERAPY": //Mana Treatment
			case "PR_FOCUSCASTING"://Prayer of focus
			case "RI_SUMMONARMOR": // Embark skill
				return true;
			}
		}
		if (this.getSkillId() == 11580)
			return true;
		
		if (player.getTransformModel().isActive()) {
			if (player.getTransformModel().getType() == TransformType.FORM1) {
				return true;
			}
		}

		if (this.getSkillTemplate().getSubType() == SkillSubType.SUMMONTRAP)
			return true;

		Motion motion = this.getSkillTemplate().getMotion();

		if (motion == null || motion.getName() == null) {
//			log.warn("missing motion for skillId: " + this.getSkillId());
			return true;
		}

		if (motion.getInstantSkill() && hitTime != 0) {
			log.warn("Instant and hitTime not 0! modified client_skills? player objectid: " + player.getObjectId());
			return false;
		}
		else if (!motion.getInstantSkill() && hitTime == 0) {
//			log.warn("modified client_skills! player objectid: " + player.getObjectId());
			return false;
		}

		MotionTime motionTime = DataManager.MOTION_DATA.getMotionTime(motion.getName());

		if (motionTime == null) {
//			log.warn("missing motiontime for motionName: " + motion.getName() + " skillId: " + this.getSkillId());
			return true;
		}

		WeaponTypeWrapper weapons = new WeaponTypeWrapper(player.getEquipment().getMainHandWeaponType(), player.getEquipment()
			.getOffHandWeaponType());
		float serverTime = motionTime.getTimeForWeapon(player.getRace(), player.getGender(), weapons);
		int clientTime = hitTime;

		if (serverTime == 0) {
			log.warn("missing weapon time for motionName: " + motion.getName() + " weapons: " + weapons.toString() 
			+ " Race: " + player.getRace() + " Gender: " + player.getGender()  + " skillId: " + this.getSkillId());
			return true;
		}

		// adjust client time with ammotime
		long ammoTime = 0;
		double distance = MathUtil.getDistance(effector, firstTarget);
		if (getSkillTemplate().getAmmoSpeed() != 0)
			ammoTime = Math.round(distance / getSkillTemplate().getAmmoSpeed() * 1000);// checked with client
		clientTime -= ammoTime;

		// adjust servertime with motion play speed
		if (motion.getSpeed() != 100) {
			serverTime /= 100f;
			serverTime *= (float) motion.getSpeed();
		}

		Stat2 attackSpeed = player.getGameStats().getAttackSpeed();

		// adjust serverTime with attackSpeed
		if (attackSpeed.getBase() != attackSpeed.getCurrent())
			serverTime *= ((float) attackSpeed.getCurrent() / (float) attackSpeed.getBase());

		// tolerance
		if (duration == 0)
		 serverTime *= 0.9f;
		else
		 serverTime *= 0.5f;

		int finalTime = Math.round(serverTime);
		if (motion.getInstantSkill() && hitTime == 0) {
			this.serverTime = (int) ammoTime;
		}
		else {
			if (clientTime < finalTime) {
				// check for no animation Hacks
				if (SecurityConfig.NO_ANIMATION) {
					float clientTme = clientTime;
					float serverTme = serverTime;
					float checkTme = clientTme / serverTme;
					// check if values are too low
					if (clientTime < 0 || checkTme < SecurityConfig.NO_ANIMATION_VALUE) {
						if (SecurityConfig.NO_ANIMATION_KICK) {
							player.getClientConnection().close(new SM_QUIT_RESPONSE(), false);
							AuditLogger.info(player, "Modified client_skills:" + this.getSkillId() + " (clientTime<finalTime:" + clientTime + "/"
								+ finalTime + ") Kicking Player: " + player.getName());
						}
						else {
							AuditLogger.info(player, "Modified client_skills:" + this.getSkillId() + " (clientTime<finalTime:" + clientTime + "/"
								+ finalTime + ")");
						}
						return false;
					}
				}
				log.warn("Possible modified client_skills:" + this.getSkillId() + " (clientTime<finalTime:" + clientTime + "/" + finalTime
					+ ") player Name: " + player.getName());
			}
			this.serverTime = hitTime;
		}
		player.setNextSkillUse(System.currentTimeMillis() + duration + finalTime);
		return true;
	}

	/**
	 * Penalty success skill
	 */
	private void startPenaltySkill() {
		int penaltySkill = skillTemplate.getPenaltySkillId();
		if (penaltySkill == 0)
			return;
		SkillTemplate penaltyTemplate = DataManager.SKILL_DATA.getSkillTemplate(penaltySkill);
		effector.getController().usePenaltySkill(penaltySkill, penaltyTemplate.getLvl(), 0, effector);
	}

	/**
	 * Start casting of skill
	 */
	protected void startCast() {
		int targetObjId = firstTarget != null ? firstTarget.getObjectId() : 0;
		boolean needsCast = itemTemplate != null && itemTemplate.isCombatActivated();
		float castSpeed = skillTemplate.getDuration() != 0 ? (float) duration / skillTemplate.getDuration() : effector.getGameStats().getReverseStat(StatEnum.BOOST_CASTING_TIME, this.duration).getCurrent() / 1000f;
        if (skillMethod == SkillMethod.CHARGE) {
        	castSpeed = (float) duration / chargeSkillDuration;
        }
        if (isCastTimeFixed() || castSpeed == 0)
        	castSpeed = 1;

		if (skillMethod == SkillMethod.CAST || skillMethod == SkillMethod.CHARGE || needsCast) {
			switch (targetType) {
				case 0: // PlayerObjectId as Target
					PacketSendUtility.broadcastPacketAndReceive(effector, new SM_CASTSPELL(effector, skillTemplate.getSkillId(),
						skillLevel, targetType, targetObjId, this.duration, castSpeed));
					if (effector instanceof Npc && firstTarget instanceof Player) {
						NpcAI2 ai = (NpcAI2) effector.getAi2();
						if (ai.poll(AIQuestion.CAN_SHOUT))
							ShoutEventHandler.onCast(ai, firstTarget);
					}
					break;

				case 3: // Target not in sight?
					PacketSendUtility.broadcastPacketAndReceive(effector, new SM_CASTSPELL(effector, skillTemplate.getSkillId(),
						skillLevel, targetType, targetObjId, this.duration, castSpeed));
					break;

				case 1: // XYZ as Target
					PacketSendUtility.broadcastPacketAndReceive(effector, new SM_CASTSPELL(effector, skillTemplate.getSkillId(),
						skillLevel, targetType, x, y, z, this.duration, castSpeed));
					break;
			}
		}
		else if (skillMethod == SkillMethod.ITEM && duration > 0) {
			PacketSendUtility.broadcastPacketAndReceive(effector, new SM_ITEM_USAGE_ANIMATION(effector.getObjectId(), firstTarget.getObjectId(),
				(this.itemObjectId == 0 ? 0 : this.itemObjectId), itemTemplate.getTemplateId(), this.duration, 0, 0));
		}
	}

	/**
	 * Set this skill as canceled
	 */
	public void cancelCast() {
		isCancelled = true;
	}

	/**
	 * Apply effects and perform actions specified in skill template
	 */
	protected void endCast() {
		if (!effector.isCasting()) {
			effector.getController().cancelCurrentSkill();
			return;
		}
		
		
		// if target out of range
		if (skillTemplate == null) {
			effector.getController().cancelCurrentSkill();
			return;
		}

		// Check if target is out of skill range
		Properties properties = skillTemplate.getProperties();
		if (properties != null && !properties.endCastValidate(this)) {
			effector.getController().cancelCurrentSkill();
			return;
		}
		
		if (!validateEffectedList()) {
			effector.getController().cancelCurrentSkill();
			return;
		}

		effector.setCasting(null);
		
		cancellStartSkillTask();
		
		/**
		 * try removing item, if its not possible return to prevent exploits
		 */
		if (effector instanceof Player && skillMethod == SkillMethod.ITEM) {
			Item item = ((Player) effector).getInventory().getItemByObjId(this.itemObjectId);
			if (item == null)
				return;
			if (item.getActivationCount() > 1) {
				item.setActivationCount(item.getActivationCount() - 1);
			}
			else {
				boolean infinite = PvpServerConfig.NEW_CHARACTERS_INFINITE_SCROLLS_AND_POTIONS;
				if(!infinite) {
					if (!((Player) effector).getInventory().decreaseByObjectId(item.getObjectId(), 1, ItemUpdateType.DEC_ITEM_USE))
						return;
				}
				else {
					if (!skillTemplate.getStack().equals("ITEM_SPEED_ATK") && !skillTemplate.getStack().equals("ITEM_SPEED_ATK")
						&& !skillTemplate.getStack().equals("ITEM_SPEED_RUN") && !skillTemplate.getStack().equals("ITEM_SPEED_BOOSTCASTINGTIME")
						&& !skillTemplate.getStack().equals("ITEM_SPEED_FLY") && !skillTemplate.getStack().equals("ITEM_SCROLL_CRITICAL_MAG") && !skillTemplate.getStack().equals("ITEM_SCROLL_CRITICAL_PHY")
						&& !skillTemplate.getStack().equals("POTION_HP_MP_70") && !skillTemplate.getStack().equals("FOOD_HPREGEN_MPREGEN")
						&& !skillTemplate.getStack().equals("ITEM_POTION_CURE_PHYSICAL") && item.getItemId() != 164002119 && item.getItemId() != 164002120
						&& item.getItemId() != 160001316 && item.getItemId() != 164002272 && item.getItemId() != 162000124) {
							if (!((Player) effector).getInventory().decreaseByObjectId(item.getObjectId(), 1, ItemUpdateType.DEC_ITEM_USE)) {
								return;
						}
					}
				}
			}
		}
		
		/**
		 * set instantSkill, must be before calculate effect
		 */
		/**
		 * set instantSkill, must be before calculate effect
		 */
		Motion motion = this.getSkillTemplate().getMotion();
		if (motion != null) {
			if (!"suction".equals(motion.getName())) {
				if ((motion.getName() != null && (motion.getName().equalsIgnoreCase("buff") || motion.getName().equalsIgnoreCase("heal")
						|| motion.getName().equalsIgnoreCase("phburst"))))
					hitTime = 0;
			}
		}
		
		if ("PR_HOLYGRAIL".equals(skillTemplate.getGroup())) {
			hitTime += 1000;
		}

		if ("PR_TRANQUILITY".equals(skillTemplate.getGroup()) || "EL_TERRORSPIRIT".equals(skillTemplate.getGroup()) || "WI_CURSEDTREE".equals(skillTemplate.getGroup())) {
			hitTime += 200;
		}
		
		if (hitTime == 0)
			instantSkill = true;
		
		if ("PR_HOLYGRAIL".equals(skillTemplate.getGroup())) {
			System.out.println(hitTime);
		}
		
		/**
		 * Perform necessary actions (use mp,dp items etc)
		 */
		Actions skillActions = skillTemplate.getActions();
		if (skillActions != null) {
			for (Action action : skillActions.getActions()) {
				if (!action.act(this))
					return;
			}
		}

		/**
		 * Create effects and precalculate result
		 */
		int dashStatus = 0;
		int resistCount = 0;
		boolean blockedChain = false;
		boolean blockedStance = false;
		final List<Effect> effects = new ArrayList<Effect>();
		if (skillTemplate.getEffects() != null) {
			boolean blockAOESpread = false;
			for (Creature effected : effectedList) {
			  // Find logic. Skill Steam Rushe Twice dmg
				String skillGroup = getSkillTemplate().getGroup();
				int count = 1;
				if (skillGroup != null && skillGroup.equalsIgnoreCase("RI_CHARGEATTACK"))
					count = 2;
				for (int i = 0; i < count; i++) {
					Effect effect = new Effect(this, effected, 0, itemTemplate);
					if (effected instanceof Player) {
						if (effect.getEffectResult() == EffectResult.CONFLICT)
							blockedStance = true;
					}
					// Force RESIST status if AOE spell spread must be blocked
					if (blockAOESpread)
						effect.setAttackStatus(AttackStatus.RESIST);
					effect.initialize();
					final int worldId = effector.getWorldId();
					final int instanceId = effector.getInstanceId();
					effect.setWorldPosition(worldId, instanceId, x, y, z);

					effects.add(effect);
					dashStatus = effect.getDashStatus().getId();
				  // Block AOE propagation if firstTarget resists the spell
					if ((!blockAOESpread) && (effect.getAttackStatus() == AttackStatus.RESIST) && (isTargetAOE()))
						blockAOESpread = true;

					if (effect.getAttackStatus() == AttackStatus.RESIST || effect.getAttackStatus() == AttackStatus.DODGE) {
						resistCount++;
					}
					for (Effect eventEffect : effector.getEffectController().getAbnormalEffectsToShow()) {
						if (eventEffect.getDuration() >= 86400000 && eventEffect.getSkillId() == 322) {
							dashStatus = 0;
						}
					}
				}
			}
			
			if (resistCount == effectedList.size()) {
				blockedChain = true;
				blockedPenaltySkill = true;
			}

			// exception for point point skills(example Ice Sheet)
			if (effectedList.isEmpty() && this.isPointPointSkill()) {
				Effect effect = new Effect(this, null, 0, itemTemplate);
				effect.initialize();
				final int worldId = effector.getWorldId();
				final int instanceId = effector.getInstanceId();
				effect.setWorldPosition(worldId, instanceId, x, y, z);
				effects.add(effect);
				//spellStatus = effect.getSpellStatus().getId();
			}
		}

		if (effector instanceof Player && skillMethod == SkillMethod.CAST) {
			Player playerEffector = (Player) effector;
			if (skillTemplate.isStance() && !blockedStance) {
				playerEffector.getController().startStance(skillTemplate.getSkillId());
			}
		}
		
		boolean setCooldowns = true;
		if (effector instanceof Player) {
			if (this.isMulticast()
				&& ((Player) effector).getChainSkills().getChainCount((Player) effector, this.getSkillTemplate(), this.chainCategory) != 0) {
				setCooldowns = false;
			}
		}

		// Check Chain Skill Trigger Rate, only for chain skills and only for player
		if (effector instanceof Player && this.chainCategory != null) {
			if (blockedChain)
				this.chainSuccess = false;
			else {
				int chainProb = skillTemplate.getChainSkillProb();
				if (!CustomConfig.SKILL_CHAIN_TRIGGERRATE)
					chainProb = 100;
				
				if (chainProb < 100)
					this.chainSuccess = Rnd.get(90) < chainProb;
			}
		}
	
		/**
		 * set variables for chaincondition check
		 */
		if (effector instanceof Player && this.chainSuccess && this.chainCategory != null) {
			((Player) effector).getChainSkills().addChainSkill(this.chainCategory, this.isMulticast());
		}

		if (effector instanceof Player) {
			((Player) effector).setNextSkillUse(System.currentTimeMillis() + finalTime);
			QuestEnv env = new QuestEnv(effector.getTarget(), (Player) effector, 0, 0);
			QuestEngine.getInstance().onUseSkill(env, skillTemplate.getSkillId());
			AchievementEngine.getInstance().onUseSkill(new AchievementEnv(effector.getTarget(), (Player) effector, 0), skillTemplate.getSkillId());
		}
		
			
		if (instantSkill) {
			applyEffect(effects);
		}
		else {
			ThreadPoolManager.getInstance().schedule(() -> {
				applyEffect(effects);
			}, hitTime);
		}
				
		if (skillMethod == SkillMethod.CAST || skillMethod == SkillMethod.ITEM || skillMethod == SkillMethod.CHARGE) {
			sendCastspellEnd(dashStatus, effects);
		}
		
		if (this.isSkillConflict()) {
			((PlayerController) effector.getController()).startStance(0);
			return;
		}
			
			
		if (setCooldowns)
			this.setCooldowns();
		
		endCondCheck();
		
		if (this.getSkillTemplate().isDeityAvatar() && effector instanceof Player) {
			World.getInstance().doOnAllPlayers((Player) -> {
				Player player = (Player) effector;
				if (Player != player && player.getWorldType() == Player.getWorldType() && !Player.isInInstance()) {
					PacketSendUtility.sendPacket(Player, SM_SYSTEM_MESSAGE.STR_SKILL_ABYSS_SKILL_IS_FIRED(player, new DescriptionId(this.getSkillTemplate().getNameId())));
				}
			});
		}
		
		if (effector instanceof Npc)
		 SkillAttackManager.afterUseSkill((NpcAI2) ((Npc) effector).getAi2());
		
		if (skillMethod == SkillMethod.CAST || skillMethod == SkillMethod.CHARGE) {
			if (effector instanceof Player)
			effector.getObserveController().notifyEndSkillCastObservers(this);
		}
	}

	public void applyEffect(List<Effect> effects) {
		/**
		 * Apply effects to effected objects
		 */
		for (Effect effect : effects) {
			effect.applyEffect();
		}

		/**
		 * Use penalty skill (now 100% success)
		 */
		if (!blockedPenaltySkill)
			startPenaltySkill();
	}

	/**
	 * @param spellStatus
	 * @param effects
	 */
	private void sendCastspellEnd(int dashStatus, List<Effect> effects) {
		boolean needsCast = itemTemplate != null && itemTemplate.isCombatActivated();
		AIEventType et = null;
		if (skillMethod == SkillMethod.CAST || skillMethod == SkillMethod.CHARGE || needsCast) {
			if (this.getSkillTemplate().getSubType() == SkillSubType.ATTACK) {
				et = AIEventType.CREATURE_NEEDS_HELP;
			}
			switch (targetType) {
				case 0: // PlayerObjectId as Target
					PacketSendUtility.broadcastPacketAndReceive(effector, new SM_CASTSPELL_RESULT(this, effects, serverTime, chainSuccess, dashStatus), et);
					break;

				case 3: // Target not in sight?
					PacketSendUtility.broadcastPacketAndReceive(effector, new SM_CASTSPELL_RESULT(this, effects, serverTime, chainSuccess, dashStatus), et);
					break;

				case 1: // XYZ as Target
					PacketSendUtility.broadcastPacketAndReceive(effector, new SM_CASTSPELL_RESULT(this, effects, serverTime, chainSuccess, dashStatus, targetType), et);
					break;
			}
			if (skillMethod == SkillMethod.ITEM && effector instanceof Player) {
				PacketSendUtility.sendPacket((Player) effector, SM_SYSTEM_MESSAGE.STR_USE_ITEM(new DescriptionId(getItemTemplate().getNameId())));
			}
		}
		else if (skillMethod == SkillMethod.ITEM) {
			
			// TODO: Find out when SM_CASTSPELL_RESULT should be sent with dashStatus = 2, and no SM_ITEM_USAGE_ANIMATION
			PacketSendUtility.broadcastPacketAndReceive(effector, new SM_ITEM_USAGE_ANIMATION(effector.getObjectId(), firstTarget.getObjectId(),
				(this.itemObjectId == 0 ? 0 : this.itemObjectId), itemTemplate.getTemplateId(), 0, 1, 0));
			if (effector instanceof Player)
				PacketSendUtility.sendPacket((Player) effector, SM_SYSTEM_MESSAGE.STR_USE_ITEM(new DescriptionId(getItemTemplate().getNameId())));
		}
	}

	/**
	 * Schedule actions/effects of skill (channeled skills)
	 */
	private void schedule(int delay) {
		startSkillTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (skillMethod == SkillMethod.CHARGE) {
				effector.getController().cancelCurrentSkill();
				return;
			}
			endCast();
		}, delay);
	}

	/**
	 * Check all conditions before starting cast
	 */
	protected boolean preCastCheck() {
		Conditions skillConditions = skillTemplate.getStartconditions();
		return skillConditions != null ? skillConditions.validate(this) : true;
	}

	/**
	 * Check all conditions before using skill
	 */
	private boolean preUsageCheck() {
		Conditions skillConditions = skillTemplate.getUseconditions();
		return skillConditions != null ? skillConditions.validate(this) : true;
	}
	
	/**
	 * Check all conditions after using skill
	 */
	protected boolean endCondCheck() {
		Conditions skillConditions = skillTemplate.getEndConditions();
		return skillConditions != null ? skillConditions.validate(this) : true;
	}


	/**
	 * @param value
	 *          is the changeMpConsumptionValue to set
	 */
	public void setBoostSkillCost(int value) {
		boostSkillCost = value;
	}

	/**
	 * @return the changeMpConsumptionValue
	 */
	public int getBoostSkillCost() {
		return boostSkillCost;
	}

	/**
	 * @return the effectedList
	 */
	public List<Creature> getEffectedList() {
		return effectedList;
	}

	/**
	 * @return the effector
	 */
	public Creature getEffector() {
		return effector;
	}

	/**
	 * @return the skillLevel
	 */
	public int getSkillLevel() {
		return skillLevel;
	}

	/**
	 * @return the skillId
	 */
	public int getSkillId() {
		return skillTemplate.getSkillId();
	}

	/**
	 * @return the skillStackLvl
	 */
	public int getSkillStackLvl() {
		return skillStackLvl;
	}

	/**
	 * @return the conditionChangeListener
	 */
	public StartMovingListener getConditionChangeListener() {
		return conditionChangeListener;
	}

	/**
	 * @return the skillTemplate
	 */
	public SkillTemplate getSkillTemplate() {
		return skillTemplate;
	}

	/**
	 * @return the firstTarget
	 */
	public Creature getFirstTarget() {
		return firstTarget;
	}

	/**
	 * @param firstTarget
	 *          the firstTarget to set
	 */
	public void setFirstTarget(Creature firstTarget) {
		this.firstTarget = firstTarget;
	}

	/**
	 * @return true or false
	 */
	public boolean isPassive() {
		return skillTemplate.getActivationAttribute() == ActivationAttribute.PASSIVE;
	}

	/**
	 * @return the firstTargetRangeCheck
	 */
	public boolean isFirstTargetRangeCheck() {
		return firstTargetRangeCheck;
	}

	/**
	 * @param FirstTargetAttribute
	 *          the firstTargetAttribute to set
	 */
	public void setFirstTargetAttribute(FirstTargetAttribute firstTargetAttribute) {
		this.firstTargetAttribute = firstTargetAttribute;
	}

	/**
	 * @return true if the present skill is a non-targeted, non-point AOE skill
	 */
	public boolean checkNonTargetAOE() {
		return (firstTargetAttribute == FirstTargetAttribute.ME && targetRangeAttribute == TargetRangeAttribute.AREA);
	}

	/**
	 * @return true if the present skill is a targeted AOE skill
	 */
	public boolean isTargetAOE() {
		return (firstTargetAttribute == FirstTargetAttribute.TARGET && targetRangeAttribute == TargetRangeAttribute.AREA);
	}

	/**
	 * @return true if the present skill is a self buff includes items (such as scroll buffs)
	 */
	public boolean isSelfBuff() {
		return (firstTargetAttribute == FirstTargetAttribute.ME && targetRangeAttribute == TargetRangeAttribute.ONLYONE
			&& skillTemplate.getSubType() == SkillSubType.BUFF && !skillTemplate.isDeityAvatar());
	}

	/**
	 * @return true if the present skill has self as first target
	 */
	public boolean isFirstTargetSelf() {
		return (firstTargetAttribute == FirstTargetAttribute.ME);
	}

	/**
	 * @return true if the present skill is a Point skill
	 */
	public boolean isPointSkill() {
		return (this.firstTargetAttribute == FirstTargetAttribute.POINT);
	}

	/**
	 * @param firstTargetRangeCheck
	 *          the firstTargetRangeCheck to set
	 */
	public void setFirstTargetRangeCheck(boolean firstTargetRangeCheck) {
		this.firstTargetRangeCheck = firstTargetRangeCheck;
	}

	/**
	 * @param itemTemplate
	 *          the itemTemplate to set
	 */
	public void setItemTemplate(ItemTemplate itemTemplate) {
		this.itemTemplate = itemTemplate;
	}

	public ItemTemplate getItemTemplate() {
		return this.itemTemplate;
	}

	public void setItemObjectId(int id) {
		this.itemObjectId = id;
	}

	public int getItemObjectId() {
		return this.itemObjectId;
	}

	/**
	 * @param targetRangeAttribute
	 *          the targetRangeAttribute to set
	 */
	public void setTargetRangeAttribute(TargetRangeAttribute targetRangeAttribute) {
		this.targetRangeAttribute = targetRangeAttribute;
	}

	/**
	 * @param targetType
	 * @param x
	 * @param y
	 * @param z
	 */
	public void setTargetType(int targetType, float x, float y, float z) {
		this.targetType = targetType;
		this.x = x;
		this.y = y;
		this.z = z;
	}

	/**
	 * Calculated position after skill
	 * 
	 * @param x
	 * @param y
	 * @param z
	 * @param h
	 */
	public void setTargetPosition(float x, float y, float z, byte h) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.h = h;
	}

	public void setDuration(int t) {
		this.duration = t;
	}

	public float getX() {
		return x;
	}

	public float getY() {
		return y;
	}

	public float getZ() {
		return z;
	}

	public final byte getH() {
		return h;
	}

	/**
	 * @return Returns the time.
	 */
	public int getHitTime() {
		return hitTime;
	}

	/**
	 * @param time
	 *          The time to set.
	 */
	public void setHitTime(int time) {
		this.hitTime = time;
	}

	/**
	 * @return true if skill must not be affected by boost casting time this comes from old 1.5.0.5 patch notes and still
	 *         applies on 2.5 (confirmed) TODO: maybe another implementation? At the moment this doesnt seem to be handled
	 *         on client infos, so it's hard coded
	 */
	public boolean isCastTimeFixed() {
		if (skillMethod != SkillMethod.CAST && skillMethod != SkillMethod.CHARGE) // only casted skills are affected
			return true;
		
		if (skillTemplate.getSkillId() == 4521)
			return false;
		
		for (EffectTemplate et : skillTemplate.getEffects().getEffects()) {
			if (et.getEffectType() == EffectType.SLEEP) {
				return true;
			}
		}

		switch (this.getSkillId()) {
			case 3775:// Fear I
			case 19:
			case 20:
			case 3589:// Fear Shriek I
			//case 2006:// Hand of Torpor removed on 4.8??
			case 8707:// Spirit Hypnosis
			case 1337:// Sleep I
			case 17:
			case 18:
			case 1339:// Sleeping Storm
			case 1417:// Curse of Roots
			case 1416:// Curse of Old Roots
			case 1338:// Tranquilizing Cloud I
			case 11885:// abyss transformation elyos
			case 11886:
			case 11887:
			case 11888:
			case 11889:
			case 11890:// abyss transformation asmo
			case 11891:
			case 11892:
			case 11893:
			case 11894:
			case 243:// return skill
			case 245:// herb treatment
			case 246:
			case 247:
			case 251:
			case 253:
			case 297:
			case 249:// mana treatment
			case 250:
			case 252:
			case 254:
			case 298:
			case 315:
				return true;
		}

		return false;
	}

	public boolean isGroundSkill() {
		return skillTemplate.isGroundSkill();
	}

	public boolean shouldAffectTarget(VisibleObject object) {
		// If creature is at least 2 meters above the terrain, ground skill cannot be applied
		if (GeoDataConfig.GEO_ENABLE) {
			if (isGroundSkill()) {
				if ((object.getZ() - GeoEngine.getInstance().getZ(object) > 1.0f)
					|| (object.getZ() - GeoEngine.getInstance().getZ(object) < -2.0f))
					return false;
			}
			return GeoEngine.getInstance().canSee(getFirstTarget(), object);
		}
		return true;
	}

	public void setChainCategory(String chainCategory) {
		this.chainCategory = chainCategory;
	}

	public SkillMethod getSkillMethod() {
		return this.skillMethod;
	}

	public boolean isPointPointSkill() {
		if (this.getSkillTemplate().getProperties().getFirstTarget() == FirstTargetAttribute.POINT
			&& this.getSkillTemplate().getProperties().getTargetType() == TargetRangeAttribute.POINT)
			return true;

		return false;
	}

	public boolean isMulticast() {
		return this.isMultiCast;
	}

	public void setIsMultiCast(boolean isMultiCast) {
		this.isMultiCast = isMultiCast;
	}

	public long getCastStartTime() {
		return castStartTime;
	}
	
	public List<ChargedSkill> getChargeSkillList() {
		return chargeSkillList;
	}

	/**
	 * @return the instantSkill
	 */
	public boolean isInstantSkill() {
		return instantSkill;
	}

	public boolean isSkillConflict() {
		return skillConflict;
	}

	public void setSkillConflict(boolean skillConflict) {
		this.skillConflict = skillConflict;
	}

	public Map<ChargedSkill, Integer> getChargeSkillMap() {
		return chargeSkillMap;
	}

	public void setChargeSkillMap(Map<ChargedSkill, Integer> chargeSkillMap) {
		this.chargeSkillMap = chargeSkillMap;
	}

	/**
	 * 
	 */
	public void cancellStartSkillTask() {
		if (startSkillTask != null && !startSkillTask.isCancelled()) {
			startSkillTask.cancel(true);
		}
	}

}
