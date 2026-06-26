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
package org.lightning.digital.game.skillengine;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.skillengine.model.ActivationAttribute;
import org.lightning.digital.game.skillengine.model.ChargeSkill;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.PenaltySkill;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.skillengine.properties.TargetRangeAttribute;
import org.lightning.digital.game.skillengine.properties.TargetRelationAttribute;
import org.lightning.digital.game.utils.MathUtil;

/**
 * @author ATracer
 */
public class SkillEngine {

	public static final SkillEngine skillEngine = new SkillEngine();

	/**
	 * should not be instantiated directly
	 */
	private SkillEngine() {

	}

	/**
	 * This method is used for skills that were learned by player
	 * 
	 * @param player
	 * @param skillId
	 * @return Skill
	 */
	public Skill getSkillFor(Player player, int skillId, VisibleObject firstTarget) {
		SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(skillId);

		if (template == null)
			return null;

		return getSkillFor(player, template, firstTarget);
	}
	
	/**
	 * This method is used for skills that were learned by player
	 * 
	 * @param player
	 * @param template
	 * @param firstTarget
	 * @return
	 */
	public Skill getSkillFor(Player player, SkillTemplate template, VisibleObject firstTarget) {
		// player doesn't have such skill and ist not provoked
		if (template.getActivationAttribute() != ActivationAttribute.PROVOKED) {
			if (!player.getSkillList().isSkillPresent(template.getSkillId()))
				return null;
		}

		Creature target = null;
		if (firstTarget instanceof Creature)
			target = (Creature) firstTarget;
		
		return new Skill(template, player, target);
	}

	public Skill getSkillFor(Player player, SkillTemplate template, VisibleObject firstTarget, int skillLevel) {
		Creature target = null;
		if (firstTarget instanceof Creature)
			target = (Creature) firstTarget;
		
		return new Skill(template, player, target, skillLevel);
	}

	/**
	 * This method is used for not learned skills (item skills etc)
	 * 
	 * @param creature
	 * @param skillId
	 * @param skillLevel
	 * @return Skill
	 */
	public Skill getSkill(Creature creature, int skillId, int skillLevel, VisibleObject firstTarget) {
		return getSkill(creature, skillId, skillLevel, firstTarget, null, false);
	}
	

	public Skill getSkill(Creature creature, int skillId, int skillLevel, VisibleObject firstTarget,
		ItemTemplate itemTemplate, boolean isPenalty) {
		SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(skillId);

		if (template == null)
			return null;

		Creature target = null;
		if (firstTarget instanceof Creature)
			target = (Creature) firstTarget;
		return new Skill(template, creature, skillLevel, target, itemTemplate);
	}
	
	
	public ChargeSkill getChargeSkill(Player creature, int skillId, int skillLevel, VisibleObject firstTarget) {
		return getChargeSkill(creature, skillId, skillLevel, firstTarget, null);
	}

	public ChargeSkill getChargeSkill(Player creature, int skillId, int skillLevel, VisibleObject firstTarget,
		ItemTemplate itemTemplate) {
		SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(skillId);

		if (template == null)
			return null;

		Creature target = null;
		if (firstTarget instanceof Creature)
			target = (Creature) firstTarget;
		return new ChargeSkill(template, creature, skillLevel, target, itemTemplate);
	}
	
	public PenaltySkill getPenaltySkill(Creature creature, int skillId, int skillLevel, VisibleObject firstTarget) {
		return getPenaltySkill(creature, skillId, skillLevel, firstTarget, null);
	}
	
	public PenaltySkill getPenaltySkill(Creature creature, int skillId, int skillLevel, VisibleObject firstTarget,
			ItemTemplate itemTemplate) {
			SkillTemplate template = DataManager.SKILL_DATA.getSkillTemplate(skillId);

			if (template == null)
				return null;

			Creature target = null;
			if (firstTarget instanceof Creature)
				target = (Creature) firstTarget;
			return new PenaltySkill(template, creature, skillLevel, target, itemTemplate);
		}

	public static SkillEngine getInstance() {
		return skillEngine;
	}
	/**
	 * This method is used to apply directly effect of given skill without checking properties, sending packets, etc
	 * Should be only used from quest scripts, or when you are sure about it
	 * 
	 * @param skillId
	 * @param effector
	 * @param effected
	 * @param duration => 0 takes duration from skill_templates, >0 forced duration
	 */
	public void applyEffectDirectly(int skillId, Creature effector, Creature effected, int duration) {
		SkillTemplate st = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (st == null)
			return;

		final Effect ef = new Effect(effector, effected, st, st.getLvl(), duration);
		ef.setIsForcedEffect(true);
		ef.initialize();
		if(duration > 0)
			ef.setForcedDuration(true);
		ef.applyEffect();
	}
	
	public void applyEffectDirectly(int skillId, int lvl, Creature effector, Creature effected, int duration) {
		SkillTemplate st = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (st == null)
			return;

		final Effect ef = new Effect(effector, effected, st, lvl, duration);
		ef.setIsForcedEffect(true);
		ef.initialize();
		if(duration > 0)
			ef.setForcedDuration(true);
		ef.applyEffect();
	}

	/**
	 * similar function to applyeffectdirectly, but effect is not forced
	 * that means it checks for resists etc
	 * @param skillId
	 * @param effector
	 * @param effected
	 */
	public void applyEffect(int skillId, Creature effector, Creature effected) {
		SkillTemplate st = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (st == null)
			return;

		final Effect ef = new Effect(effector, effected, st, st.getLvl(), 0);
		ef.initialize();
		ef.applyEffect();
	}
	
	/**
	 * similar function to applyeffectdirectly, but effect is not forced
	 * that means it checks for resists etc
	 * @param skillId
	 * @param effector
	 * @param effected
	 */
	public void applyEffect(int skillId, Creature effector, Creature effected, boolean ignoreShield) {
		SkillTemplate st = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (st == null)
			return;

		final Effect ef = new Effect(effector, effected, st, st.getLvl(), 0);
		ef.setIgnoreShield(ignoreShield);
		ef.initialize();
		ef.applyEffect();
	}
	
	public void applyEffectDirectlyForAll(int skillId, int skillLvl, Creature effector, Creature effected, int duration) {
		SkillTemplate st = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (st == null)
			return;

		int lvl = skillLvl == 0 ? st.getLvl() : skillLvl;
		Effect ef = new Effect(effector, effected, st, lvl, duration);
		ef.setProvoker(true);
		ef.initialize();
		if(duration > 0)
			ef.setForcedDuration(true);
		ef.applyEffect();
		int targetMaxCount = st.getProperties().getTargetMaxCount();
		targetMaxCount --;
		if (st.getProperties().getTargetType() == TargetRangeAttribute.AREA) {
			for (VisibleObject nextCreature : effector.getKnownList().getKnownObjects().values()) {
				if (targetMaxCount <= 0) {
					continue;
				}
				if (nextCreature == effector || nextCreature ==effected) {
					continue;
				}
				if (!(nextCreature instanceof Creature))
					continue;

				if (((Creature) nextCreature).getLifeStats() == null)
					continue;
				if (((Creature) nextCreature).getLifeStats().isAlreadyDead())
					continue;
				if (!effector.isEnemy((Creature) nextCreature)) {
					continue;
				}
				// Players in blinking state must not be counted
				if (st.getProperties().getTargetRelation() == TargetRelationAttribute.ENEMY && (nextCreature instanceof Player) && (((Player) nextCreature).isProtectionActive()))
					continue;
				if (MathUtil.isIn3dRange(effected, nextCreature, st.getProperties().getEffectiveRange() + effected.getObjectTemplate().getBoundRadius().getCollision())) {
					  ef = new Effect(effector,(Creature) nextCreature, st, lvl, duration);
					 ef.setProvoker(true);
					 ef.initialize();
					 if(duration > 0)
						 ef.setForcedDuration(true);
					 ef.applyEffect();
					targetMaxCount--;
				}
			}
		}
	}

	public void applyEffectDirectly(int skillId, int lvl, Creature effector, Creature effected, int duration, int noRemoveType) {
		SkillTemplate st = DataManager.SKILL_DATA.getSkillTemplate(skillId);
		if (st == null)
			return;

		final Effect ef = new Effect(effector, effected, st, lvl, duration);
		ef.setNoRemoveType(noRemoveType);
		ef.setIsForcedEffect(true);
		ef.initialize();
		if(duration > 0)
			ef.setForcedDuration(true);
		ef.applyEffect();
	}
}
