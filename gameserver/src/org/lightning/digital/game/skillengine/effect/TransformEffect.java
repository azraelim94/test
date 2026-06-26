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

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_TRANSFORM;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.skillengine.condition.Conditions;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.TransformType;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Sweetkr, kecimis
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "TransformEffect")
public abstract class TransformEffect extends EffectTemplate {

	@XmlAttribute
	protected int model;

	@XmlAttribute
	protected TransformType type = TransformType.NONE;

	@XmlAttribute
	protected int panelid;
	
	@XmlAttribute
	protected int banUseSkills;
	@XmlAttribute
	protected int banMovement;
	@XmlAttribute
	protected int res1;
	@XmlAttribute
	protected int res2;
	@XmlAttribute
	protected int res3;
	@XmlAttribute
	protected int res5;
	@XmlAttribute
	protected int res6;
	
	
	@Override
	public void applyEffect(Effect effect) {
		final Creature effected = effect.getEffected();
		/**
		 * TODO need more info
		 * fix for cases like use itemId: 160010206(Dignified Wyvern Form Candy)
		 * after that use cannon skill(ex. 20365)
		 * -> candy should be removed
		 */
		if (type == TransformType.FORM1 && panelid > 0) {
			if (effect.getEffected().getTransformModel().isActive()) {
				effect.getEffected().getEffectController().removeTransformEffects();
			}
		}
		
		
		effected.getTransformModel().apply(this.getTransformId(), this.getTransformType(), 
			this.getPanelId(), this.getBanUseSkills(), this.getBanMovement(), this.getRes1(), 
			this.getRes2(), this.getRes3(), this.getRes5(), this.getRes6());
		
		effect.addToEffectedController();
	}

	@Override
	public void endEffect(Effect effect) {
		final Creature effected = effect.getEffected();

		TransformEffect temp = null;
		for (Effect tmp : effected.getEffectController().getAbnormalEffects()) {
			for (EffectTemplate template : tmp.getEffectTemplates()) {
				if (template instanceof TransformEffect) {
					if (((TransformEffect) template).getTransformId() == model)
						continue;
					temp = (TransformEffect)template;
					break;
				}
			}
		}
		if (temp != null) 
			effected.getTransformModel().apply(temp.getTransformId(), temp.getTransformType(), 
				temp.getPanelId(), temp.getBanUseSkills(), temp.getBanMovement(), temp.getRes1(), 
				temp.getRes2(), temp.getRes3(), temp.getRes5(), temp.getRes6());
		else
			effected.setTransformed(false);
		
		if (effected instanceof Player) {
			Player player = (Player) effect.getEffected();
			if (WorldActionService.getInstance().getMorphId(player) != 0) {
				PacketSendUtility.broadcastPacket(player, new SM_TRANSFORM(player, WorldActionService.getInstance().getMorphId(player) , 1, TransformType.PC, 0, 0, 0, 0, 0, 0, 0));
			}
			for (Effect ef : player.getEffectController().getMapForAllEffect().values()) {
				Conditions skillConditions = ef.getSkillTemplate().getStartconditions();
				if (skillConditions != null && skillConditions.getFormCondition() != null) {
					if (skillConditions.getFormCondition().getTransformType() == type) {
						ef.endEffect();
					}
				}
			}
		}
	}

	public TransformType getTransformType() {
		return type;
	}
	
	public int getTransformId()	{
		return model;
	}

	public int getPanelId()	{
		return panelid;
	}

	
	/**
	 * @return the banUseSkills
	 */
	public int getBanUseSkills() {
		return banUseSkills;
	}

	
	/**
	 * @return the banMovement
	 */
	public int getBanMovement() {
		return banMovement;
	}

	
	/**
	 * @return the res1
	 */
	public int getRes1() {
		return res1;
	}

	
	/**
	 * @return the res2
	 */
	public int getRes2() {
		return res2;
	}

	
	/**
	 * @return the res3
	 */
	public int getRes3() {
		return res3;
	}

	
	/**
	 * @return the res5
	 */
	public int getRes5() {
		return res5;
	}

	
	/**
	 * @return the res6
	 */
	public int getRes6() {
		return res6;
	}
	
}
