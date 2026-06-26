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
package org.lightning.digital.game.skillengine.effect;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.world.models.InstanceType;

/**
 * @author Rolandas
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "EscapeEffect")
public class EscapeEffect extends EffectTemplate {

	@Override
	public void applyEffect(Effect effect) {
		if (InstanceType.isInEventInstance((Player) effect.getEffector())) {
			TeleportService2.teleportFromEvent((Player) effect.getEffector());
		}
		else {
			TeleportService2.moveToBindLocation((Player) effect.getEffector(), true);
		}
	}

	@Override
	public void calculate(Effect effect) {
		if (effect.getEffected().isSpawned())
			effect.addSucessEffect(this);
	}

}
