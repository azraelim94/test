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
package org.lightning.digital.game.controllers.observer;

import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.zone.ZoneTemplate;

import com.aionemu.commons.geo.math.Vector3f;

/**
 * @author Rolandas
 */
public abstract class AbstractQuestZoneObserver extends ActionObserver {

	protected final Player player;
	protected final Vector3f startPos;
	protected final long startTime;
	protected final ZoneTemplate observedZone;
	protected Vector3f oldPos;
	protected int stepCount;
	private AtomicBoolean isRunning = new AtomicBoolean();
	

	public AbstractQuestZoneObserver(Player player, ZoneTemplate zoneTemplate) {
		super(ObserverType.ALL);
		this.player = player;
		this.startPos = new Vector3f(player.getX(), player.getY(), player.getZ());
		this.oldPos = startPos.clone();
		this.startTime = System.currentTimeMillis();
		this.observedZone = zoneTemplate;
	}

	@Override
	public void moved() {
		if (!isRunning.getAndSet(true)) {
			ThreadPoolManager.getInstance().execute(() -> {
				try {
					Vector3f currentPos = new Vector3f(player.getX(), player.getY(), player.getZ());
					Vector3f center = new Vector3f(observedZone.getSphere().getX(), observedZone.getSphere().getY(),
							observedZone.getSphere().getZ());
					float distance = startPos.distance(currentPos);
					float distanceFromCenter = center.distance(currentPos);
					if (oldPos.distance(currentPos) > 1) {
						stepCount++;
						oldPos = currentPos;
					}
					onMoved(distance, distanceFromCenter, stepCount, System.currentTimeMillis() - startTime);
				} finally {
					isRunning.set(false);
				}
			});
		}
	}

	public abstract void onMoved(float distanceScouted, float distanceToCenter, int steps, long timeSpent);
}
