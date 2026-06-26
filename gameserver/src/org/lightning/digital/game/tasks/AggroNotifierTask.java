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
package org.lightning.digital.game.tasks;

import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.world.knownlist.Visitor;

/**
 * @author WeRn
 *
 */
public class AggroNotifierTask implements Runnable {

	private Npc aggressive;
	private Creature target;
	private boolean broadcast;

	public AggroNotifierTask(Npc aggressive, Creature target, boolean broadcast) {
		this.aggressive = aggressive;
		this.target = target;
		this.broadcast = broadcast;
	}

	@Override
	public void run() {
		aggressive.getAggroList().addHate(target, 1);
		if (broadcast) {
			aggressive.getKnownList().doOnAllNpcs(new Visitor<Npc>() {

				@Override
				public void visit(Npc object) {
					object.getAi2().onCreatureEvent(AIEventType.CREATURE_NEEDS_SUPPORT, aggressive);
				}
			});
		}
		aggressive = null;
		target = null;
	}
}
