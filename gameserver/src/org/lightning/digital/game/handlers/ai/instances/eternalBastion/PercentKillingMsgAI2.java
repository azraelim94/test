/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.instances.eternalBastion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.gameobjects.Creature;

/**
 * @author WeRn
 *
 */
@AIName("percent_killing_msg")
public class PercentKillingMsgAI2 extends AggressiveNpcAI2 {

	private List<Integer> percents = new ArrayList<Integer>();

	@Override
	protected void handleSpawned() {
		addPercent();
		super.handleSpawned();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		for (Integer percent : percents) {
			if (hpPercentage <= percent) {
				switch (percent) {
					case 98:
					case 80:
					case 70:
					case 60:
					case 50:
					case 40:
					case 30:
					case 20:
						shout_attack();
						break;
					case 0:
						shout_destroy();
						break;
				}
				percents.remove(percent);
				break;
			}
		}
	}

	private void shout_attack() { // MSG Notice 05
		switch (getNpcId()) {
			case 209516: // Eternal Bastion Commander L
			case 209517: // Eternal Bastion Commander D
				sendMsgSystem(1401827);
				break;
			case 831334: // Eternal Bastion Under Castle
			case 831335: // Eternal Bastion Under Castle
				sendMsgSystem(1401823);
				break;
			case 831333: // Eternal Bastion Wall Castle
				sendMsgSystem(1401825);
				break;
		}
	}
	
	private void shout_destroy() { // MSG Notice 04
		switch (getNpcId()) {
			case 831334: // Eternal Bastion Under Castle
			case 831335: // Eternal Bastion Under Castle
				sendMsgSystem(1401824);
				break;
			case 831333: // Eternal Bastion Wall Castle
				sendMsgSystem(1401826);
				break;
		}
	}

	private void addPercent() {
		percents.clear();
		Collections.addAll(percents, new Integer[] { 98, 80, 70, 60, 50, 40, 30, 20, 0 });
	}

	@Override
	protected void handleDespawned() {
		percents.clear();
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		percents.clear();
		super.handleDied();
	}

	@Override
	protected void handleBackHome() {
		addPercent();
		super.handleBackHome();
	}

}
