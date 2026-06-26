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
package org.lightning.digital.game.engines.achievements.task;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.MathUtil;

/**
 * @author ATracer
 */
public class FollowingNpcCheckTask implements Runnable {

	private final AchievementEnv env;
	private final DestinationChecker destinationChecker;

	/**
	 * @param player
	 * @param npc
	 * @param destinationChecker
	 */
	FollowingNpcCheckTask(AchievementEnv env, DestinationChecker destinationChecker) {
		this.env = env;
		this.destinationChecker = destinationChecker;
	}

	@Override
	public void run() {
		final Player player = env.getPlayer();
		Npc npc = (Npc) destinationChecker.follower;
		if (player.getLifeStats().isAlreadyDead() || npc.getLifeStats().isAlreadyDead()) {
			onFail(env);
		}
		if (!MathUtil.isIn3dRange(player, npc, 50)) {
			onFail(env);
		}
		
		if (destinationChecker.check()) {
			onSuccess(env);
		}
	}

	/**
	 * Following task succeeded, proceed with achievement
	 */
	private final void onSuccess(AchievementEnv env) {
		stopFollowing(env);
		AchievementEngine.getInstance().onNpcReachTarget(env);
	}

	/**
	 * Following task failed, abort further progress
	 */
	protected void onFail(AchievementEnv env) {
		stopFollowing(env);
		AchievementEngine.getInstance().onNpcLostTarget(env);
	}

	private final void stopFollowing(AchievementEnv env) {
		Player player = env.getPlayer();
		Npc npc = (Npc) destinationChecker.follower;
		player.getController().cancelTask(TaskId.QUEST_FOLLOW);
		npc.getAi2().onCreatureEvent(AIEventType.STOP_FOLLOW_ME, player);
		if(!npc.getAi2().getName().equals("following"))
			npc.getController().onDelete();
	}
}

abstract class DestinationChecker {
	protected Creature follower;
	abstract boolean check();
}

final class TargetDestinationChecker extends DestinationChecker {

	private final Creature target;

	/**
	 * @param follower
	 * @param target
	 */
	TargetDestinationChecker(Creature follower, Creature target) {
		this.follower = follower;
		this.target = target;
	}

	@Override
	boolean check() {
		return MathUtil.isIn3dRange(target, follower, 20);
	}

}

final class CoordinateDestinationChecker extends DestinationChecker {

	private final float x;
	private final float y;
	private final float z;

	/**
	 * @param follower
	 * @param x
	 * @param y
	 * @param z
	 */
	CoordinateDestinationChecker(Creature follower, float x, float y, float z) {
		this.follower = follower;
		this.x = x;
		this.y = y;
		this.z = z;
	}

	@Override
	boolean check() {
		return MathUtil.isNearCoordinates(follower, x, y, z, 20);
	}
}

final class ZoneChecker extends DestinationChecker {
	
	private final ZoneName zoneName;

	ZoneChecker(Creature follower, ZoneName zoneName) {
		this.follower = follower;
		this.zoneName = zoneName;
	}

	@Override
	boolean check() {
		return follower.isInsideZone(zoneName);
	}
}

	
	