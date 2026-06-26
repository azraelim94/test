package org.lightning.digital.game.skillengine.effect;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.controllers.observer.AttackCalcObserver;
import org.lightning.digital.game.controllers.observer.ObserverType;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillType;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "OneTimeBoostSkillAttackEffect")
public class OneTimeBoostSkillAttackEffect extends BufEffect {

	@XmlAttribute
	private int count;

	@XmlAttribute
	private SkillType type;

	@Override
	public void startEffect(final Effect effect) {
		super.startEffect(effect);

		final int stopCount = count;
		final float percent = 1.0f + value / 100.0f;
		AttackCalcObserver observer = null;

		switch (type) {
			case MAGICAL:
				observer = new AttackCalcObserver() {

					private int count = 0;

					@Override
					public float getBaseMagicalDamageMultiplier() {
						if (count++ < stopCount) {
							if (count == stopCount) {
								ActionObserver aObserver = new ActionObserver(ObserverType.ENDSKILLCAST) {

									@Override
									public void endSkillCast(final Skill skill) {
										effect.getEffected().getEffectController().removeEffect(effect.getSkillId());	
									}
								};
								effect.setActionObserver(aObserver, position);
								effect.getEffected().getObserveController().addObserver(aObserver);
							}
							return percent;
						}
						return 1.0f;
					}
				};
				break;
			case PHYSICAL:
				observer = new AttackCalcObserver() {

					private int count = 0;

					@Override
					public float getBasePhysicalDamageMultiplier(boolean isSkill) {
						if (!isSkill)
							return 1f;

						if (count++ < stopCount) {
							if (count == stopCount) {
								ActionObserver aObserver = new ActionObserver(ObserverType.ENDSKILLCAST) {

									@Override
									public void endSkillCast(final Skill skill) {
										effect.getEffected().getEffectController().removeEffect(effect.getSkillId());	
									}
								};
								effect.setActionObserver(aObserver, position);
								effect.getEffected().getObserveController().addObserver(aObserver);
							}
							return percent;
						}
						return 1.0f;
					}
				};
				break;
			case ALL:
				observer = new AttackCalcObserver() {

					private int count = 0;

					@Override
					public float getBasePhysicalDamageMultiplier(boolean isSkill) {
						if (!isSkill)
							return 1f;

						if (count++ < stopCount) {
							if (count == stopCount) {
								ActionObserver aObserver = new ActionObserver(ObserverType.ENDSKILLCAST) {

									@Override
									public void endSkillCast(final Skill skill) {
										effect.getEffected().getEffectController().removeEffect(effect.getSkillId());	
									}
								};
								effect.setActionObserver(aObserver, position);
								effect.getEffected().getObserveController().addObserver(aObserver);
							}
							return percent;
						}
						return 1.0f;
					}
					@Override
					public float getBaseMagicalDamageMultiplier() {
						if (count++ < stopCount)
							return percent;
						else {
							ActionObserver aObserver = new ActionObserver(ObserverType.ENDSKILLCAST) {

								@Override
								public void endSkillCast(final Skill skill) {
									effect.getEffected().getEffectController().removeEffect(effect.getSkillId());	
								}
							};
							effect.setActionObserver(aObserver, position);
							effect.getEffected().getObserveController().addObserver(aObserver);
						}
						return 1.0f;
					}
				};
				break;
		default:
			break;
		}

		effect.getEffected().getObserveController().addAttackCalcObserver(observer);
		effect.setAttackStatusObserver(observer, position);
	}

	@Override
	public void endEffect(Effect effect) {
		super.endEffect(effect);
		AttackCalcObserver observer = effect.getAttackStatusObserver(position);
		effect.getEffected().getObserveController().removeAttackCalcObserver(observer);
		ActionObserver aObsearver = effect.getActionObserver(position);
		if (observer != null)
			effect.getEffected().getObserveController().removeObserver(aObsearver);
	}
}