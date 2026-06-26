/*
 * This file is part of aion-lightning <aion-lightning.org>.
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
package org.lightning.digital.game.skillengine.effect;

import java.util.concurrent.Future;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.NpcObjectType;
import org.lightning.digital.game.model.gameobjects.Servant;
import org.lightning.digital.game.skillengine.model.Effect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SummonSkillAreaEffect")
public class SummonSkillAreaEffect extends SummonServantEffect {
	
	private static final Logger log = LoggerFactory.getLogger(SummonSkillAreaEffect.class);

	@Override
	public void applyEffect(Effect effect) {
		// should only be set if player has no target to avoid errors
		if (effect.getEffector().getTarget() == null)
			effect.getEffector().setTarget(effect.getEffector());
		float x = effect.getX();
		float y = effect.getY();
		float z = effect.getZ();
		if(x == 0 && y == 0){
			Creature effected = effect.getEffected();
			x = effected.getX();
			y = effected.getY();
			z = effected.getZ();
		}
		// fix for summon whirlwind
		// TODO revisit later and find better fix - kecimis
		String group = effect.getSkillTemplate().getGroup();
		int useTime = time;
		
		final Servant servant = spawnServant(effect, useTime, NpcObjectType.SKILLAREA, x, y, z);
		
		int delay = 3000;
		if (group != null) {
			switch (effect.getSkillTemplate().getGroup()) {
			case "WI_DELAYEDSTRIKE":
				useTime = 8;
				break;
			case "KN_THREATENINGWAVE":
        	case "WI_SUMMONTORNADO":
        		delay = 2000;
        		break;
			}
		}
		
		
		if(group != null && effect.getSkillTemplate().getGroup().equalsIgnoreCase("WI_DELAYEDSTRIKE")) {
			Future<?> task = ThreadPoolManager.getInstance().schedule(new Runnable() {
		    	int position = 1;
		    	@Override
				public void run() {
					try {
						servant.getController().useSkill(servant.getSkillList().getSkillOnPosition(position).getSkillId());
						position++;
					} catch (NullPointerException e) {
						e.printStackTrace();
						log.error("servantId: " + servant.getNpcId() + " not found skill");
						return;
					}
				}
		    }, 100);
			task = ThreadPoolManager.getInstance().schedule(new Runnable() {
		    	int position = 0;
		    	@Override
				public void run() {
					try {
						servant.getController().useSkill(servant.getSkillList().getSkillOnPosition(position).getSkillId());
						position++;
					} catch (NullPointerException e) {
						e.printStackTrace();
						log.error("servantId: " + servant.getNpcId() + " not found skill");
						return;
					}
				}
		    }, 5000);
			servant.getController().addTask(TaskId.SKILL_USE, task);
		}
		else {
			 Future<?> task = ThreadPoolManager.getInstance().scheduleAtFixedRate(new Runnable() {
			    	int position = 1;
			    	@Override
					public void run() {
						try {
							servant.getController().useSkill(servant.getSkillList().getSkillOnPosition(position).getSkillId());
							position++;
						} catch (NullPointerException e) {
							e.printStackTrace();
							log.error("servantId: " + servant.getNpcId() + " not found skill");
							return;
						}
					}
			    }, 0, delay);
			 servant.getController().addTask(TaskId.SKILL_USE, task);
		}		
	}
}
  