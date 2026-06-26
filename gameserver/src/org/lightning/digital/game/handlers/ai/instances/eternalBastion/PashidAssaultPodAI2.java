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

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.world.WorldPosition;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
@AIName("pashid_assault_pod")
public class PashidAssaultPodAI2 extends NpcAI2 {

	@Override
	protected void handleSpawned() {
		TimerPodSpawn(10000);
		super.handleSpawned();
	}

	private void TimerPodSpawn(final int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (time == 10000) {
				float direction = Rnd.get(0, 199) / 100f;
				int distance = Rnd.get(0, 10);
				float x1 = (float) (Math.cos(Math.PI * direction) * distance);
				float y1 = (float) (Math.sin(Math.PI * direction) * distance);
				WorldPosition p = getPosition();
				int rnd = Rnd.get(1, 2);
				switch (rnd) {
					case 1:
						spawn(231105, p.getX() + x1, p.getY() + y1, p.getZ(), p.getHeading());
						spawn(231108, p.getX() + x1, p.getY() + y1, p.getZ(), p.getHeading());
						spawn(231106, p.getX() + x1, p.getY() + y1, p.getZ(), p.getHeading());
						break;
					case 2:
						spawn(231105, p.getX() + x1, p.getY() + y1, p.getZ(), p.getHeading());
						spawn(231108, p.getX() + x1, p.getY() + y1, p.getZ(), p.getHeading());
						spawn(231107, p.getX() + x1, p.getY() + y1, p.getZ(), p.getHeading());
						break;
				}
			}
		}, time);
	}
}
