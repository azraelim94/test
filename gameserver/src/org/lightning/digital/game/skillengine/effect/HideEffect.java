/*
 * This file is part of aion-unique <aion-unique.org>.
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
package org.lightning.digital.game.skillengine.effect;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.configs.main.SecurityConfig;
import org.lightning.digital.game.controllers.attack.AttackUtil;
import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.controllers.observer.ObserverType;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureVisualState;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_STATE;
import org.lightning.digital.game.services.player.PlayerVisualStateService;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.Skill.SkillMethod;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Sweetkr
 * @author Cura
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "HideEffect")
public class HideEffect extends BufEffect {

	@XmlAttribute
	protected CreatureVisualState state;
	@XmlAttribute(name = "bufcount")
	protected int buffCount;
	@XmlAttribute
	protected int type = 0;

	@Override
	public void applyEffect(Effect effect) {
		effect.addToEffectedController();
	}

	@Override
	public void endEffect(Effect effect) {
		super.endEffect(effect);

		final Creature effected = effect.getEffected();
		effected.getEffectController().unsetAbnormal(AbnormalState.HIDE.getId());

		effected.unsetVisualState(state);
		
		if (effected instanceof Player) {
			ActionObserver observer = effect.getActionObserver(position);
			effect.getEffected().getObserveController().removeObserver(observer);
		}

		PacketSendUtility.broadcastPacketAndReceive(effected, new SM_PLAYER_STATE(effected));

		// anti-cheat
		if (SecurityConfig.INVIS && effected instanceof Player)
			PlayerVisualStateService.hideValidate((Player) effected);
	}

	@Override
	public void startEffect(final Effect effect) {
		super.startEffect(effect);

		final Creature effected = effect.getEffected();
		effected.getEffectController().setAbnormal(AbnormalState.HIDE.getId());
		effect.setAbnormal(AbnormalState.HIDE.getId());

		effected.setVisualState(state);

		// Cancel targeted enemy cast
		AttackUtil.cancelCastOn(effected);

		// send all to set new 'effected' visual state (remove all visual targetting from 'effected')
		PacketSendUtility.broadcastPacketAndReceive(effected, new SM_PLAYER_STATE(effected));

		ThreadPoolManager.getInstance().schedule(() -> {
			// do on all who targetting on 'effected' (set target null, cancel attack skill, cancel npc pursuit)
			AttackUtil.removeTargetFrom(effected, true);
		}, 500);

		/**
		 * for player adding:
		 * Remove Hide when using any item action
		 * . when requesting dialog to any npc
		 * . when being attacked
		 * . when attacking
		 */
		if (effected instanceof Player) {

			if (SecurityConfig.INVIS)
				PlayerVisualStateService.hideValidate((Player) effected);

			// Remove Hide when use skill / item skill
			ActionObserver observer = new ActionObserver(ObserverType.STARTSKILLCAST) {
				int bufNumber = 1;

				@Override
				public void startSkillCast(Skill skill) {
					
					//TODO find better way
					if (skill.getSkillMethod() == SkillMethod.ITEM) {
						if (skill.getItemTemplate().isPotion() || skill.getSkillTemplate().getDuration() > 0) {
							effect.endEffect();
						}
						else
							return;
					}
					
					if (skill.getSkillTemplate().getName().contains("Slayer Form"))
						effect.endEffect();

					if (skill.isSelfBuff() && bufNumber++ < buffCount)
						return;
					
					

					effect.endEffect();
				}

			};
			effected.getObserveController().addObserver(observer);
			effect.setActionObserver(observer, position);

			// Set attacked and dotattacked observers
			// type >= 1, hide is maintained even after damage
			if (type == 0)
				effect.setCancelOnDmg(true);

			// Remove Hide when attacking
			effected.getObserveController().attach(new ActionObserver(ObserverType.ATTACK) {

				@Override
				public void attack(Creature creature) {
						effect.endEffect();
				}
			});

			
			effected.getObserveController().attach(new ActionObserver(ObserverType.ITEMUSE) {

				@Override
				public void itemused(Item item) {
				   // [4.5] Buff items do not affect Hide II. Hide I is cancelled.
					ItemActions actions = item.getItemTemplate().getActions();
					if (actions != null) {
						if (buffCount == 0 || actions.getSkillUseAction() == null)
							effect.endEffect();
					}
				}
			});
		
			effected.getObserveController().attach(new ActionObserver(ObserverType.NPCDIALOGREQUEST) {

				@Override
				public void npcdialogrequested(Npc npc) {
					effect.endEffect();
				}

			});
		}
		else { // effected is npc
			if (type == 0) { // type >= 1, hide is maintained even after damage
				effect.setCancelOnDmg(true);

				// Remove Hide when attacking
				effected.getObserveController().attach(new ActionObserver(ObserverType.ATTACK) {

					@Override
					public void attack(Creature creature) {
						effect.endEffect();
					}

				});

				// Remove Hide when use skill
				effected.getObserveController().attach(new ActionObserver(ObserverType.STARTSKILLCAST) {

					@Override
					public void startSkillCast(Skill skill) {
						effect.endEffect();
					}

				});
			}
		}
	}

}