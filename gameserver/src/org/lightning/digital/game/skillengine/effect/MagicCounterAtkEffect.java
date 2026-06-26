/*
 Aion-core by vegar
 */
package org.lightning.digital.game.skillengine.effect;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.controllers.observer.ObserverType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.container.CreatureGameStats;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillType;
import org.lightning.digital.game.skillengine.model.Skill.SkillMethod;

/**
 * @author ViAl
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MagicCounterAtkEffect")
public class MagicCounterAtkEffect extends EffectTemplate {

	@XmlAttribute
	protected int maxdmg;

	//TODO bosses are resistent to this?
	@Override
	public void applyEffect(Effect effect) {
		effect.addToEffectedController();
	}

	@Override
	public void startEffect(final Effect effect) {
		final Creature effector = effect.getEffector();
		final Creature effected = effect.getEffected();
		final CreatureGameStats<? extends Creature> cls = effect.getEffected().getGameStats();
		if (effected instanceof Player) {
			ActionObserver observer = new ActionObserver(ObserverType.ENDSKILLCAST) {

				@Override
				public void endSkillCast(final Skill skill) {
					if (skill.getSkillMethod() == SkillMethod.ITEM)
						return;
					if (skill.getSkillTemplate().getType() == SkillType.MAGICAL) {
						int damage = ((int) (cls.getMaxHp().getBase() / 100f * value) > maxdmg ? maxdmg : (int) (cls.getMaxHp().getBase() / 100f * value));
						effected.getController().onAttack(effector, effect.getSkillId(), TYPE.MAGICCOUNTERATK,
									damage, false, LOG.MAGICCOUNTERATK, effect.getAttackStatus());
					}
				}
			};
			effect.setActionObserver(observer, position);
			effected.getObserveController().addObserver(observer);
		}
		else {
			ActionObserver observer = new ActionObserver(ObserverType.STARTSKILLCAST) {

				@Override
				public void endSkillCast(final Skill skill) {
					if (skill.getSkillMethod() == SkillMethod.ITEM)
						return;
					if (skill.getSkillTemplate().getType() == SkillType.MAGICAL) {
						int damage = ((int) (cls.getMaxHp().getBase() / 100f * value) > maxdmg ? maxdmg : (int) (cls.getMaxHp().getBase() / 100f * value));
						effected.getController().onAttack(effector, effect.getSkillId(), TYPE.MAGICCOUNTERATK,
									damage, false, LOG.MAGICCOUNTERATK, effect.getAttackStatus());
					}
				}
			};
			effect.setActionObserver(observer, position);
			effected.getObserveController().addObserver(observer);
		}
		}
		

	@Override
	public void endEffect(Effect effect) {
		ActionObserver observer = effect.getActionObserver(position);
		if (observer != null)
			effect.getEffected().getObserveController().removeObserver(observer);
	}

}