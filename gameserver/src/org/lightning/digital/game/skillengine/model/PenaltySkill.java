/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.skillengine.model;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.skillengine.properties.Properties;

/**
 * @author cheatkiller
 *
 */
public class PenaltySkill extends Skill {
	
	public PenaltySkill(SkillTemplate skillTemplate, Creature effector, int skillLevel, Creature firstTarget, ItemTemplate itemTemplate) {
		super(skillTemplate, effector, skillLevel, firstTarget, null);
	}
	
	@Override
	
	public boolean useSkill() {
		endCast();
		return true;
	}
	
	@Override
	protected void endCast() {
		// if target out of range
		if (skillTemplate == null) 
			return;
		
		// Check if target is out of skill range
		Properties properties = skillTemplate.getProperties();
		if (properties != null && !properties.endCastValidate(this)) {
			effector.getController().cancelCurrentSkill();
			return;
		}
			
		final List<Effect> effects = new ArrayList<Effect>();
		if (skillTemplate.getEffects() != null) {
			for (Creature effected : effectedList) {
				Effect effect = new Effect(this, effected, 0, itemTemplate);
				effect.initialize();
				final int worldId = effector.getWorldId();
				final int instanceId = effector.getInstanceId();
				effect.setWorldPosition(worldId, instanceId, x, y, z);
				effects.add(effect);
			  
			}
		}
		applyEffect(effects);
		endCondCheck();
	}
}
	
	
