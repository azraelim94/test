/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.events.rukibikiCircusTroupe;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.services.NpcShoutsService;

/**
 *
 * @author Ritsu
 */
@AIName("harlequinlordreshka")
public class HarlequinLordReshkaAI2 extends AggressiveNpcAI2 {

	private Future<?> openBoxesTask;
	private Future<?> spawnBoxesTask;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		spawnTerrorsBox();
		spawnNightmaresBox();
		openBoxes();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		cancelTasks();
	}

	private void cancelTasks() {
		if (openBoxesTask != null && !openBoxesTask.isDone()) {
			openBoxesTask.cancel(true);
		}
		if (spawnBoxesTask != null && !spawnBoxesTask.isDone()) {
			spawnBoxesTask.cancel(true);
		}
	}

	private void spawnTerrorsBox() {
		spawn(831348, 507.42712f, 570.53394f, 199.50775f, (byte) 30);
		spawn(831348, 507.6568f, 560.18787f, 199.50775f, (byte) 30);
		spawn(831348, 512.9201f, 552.13983f, 199.50775f, (byte) 30);
		spawn(831348, 513.1767f, 577.7641f, 199.50775f, (byte) 30);
		spawn(831348, 521.76257f, 548.68469f, 199.50775f, (byte) 30);
		spawn(831348, 521.97913f, 583.61383f, 199.50775f, (byte) 30);
		spawn(831348, 529.46533f, 582.23792f, 199.50775f, (byte) 30);
		spawn(831348, 530.72772f, 549.67969f, 199.50775f, (byte) 30);
		spawn(831348, 536.98706f, 578.31433f, 199.50775f, (byte) 30);
		spawn(831348, 539.05304f, 552.27924f, 199.50775f, (byte) 30);
		spawn(831348, 542.64111f, 560.79907f, 200.3221f, (byte) 30);
		spawn(831348, 543.323f, 572.56665f, 199.50775f, (byte) 30);
	}

	private void spawnNightmaresBox() {
		spawnBoxesTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				spawn(831349, 507.42712f, 570.53394f, 199.50775f, (byte) 30);
				spawn(831349, 507.6568f, 560.18787f, 199.50775f, (byte) 30);
				spawn(831349, 512.9201f, 552.13983f, 199.50775f, (byte) 30);
				spawn(831349, 513.1767f, 577.7641f, 199.50775f, (byte) 30);
				spawn(831349, 521.76257f, 548.68469f, 199.50775f, (byte) 30);
				spawn(831349, 521.97913f, 583.61383f, 199.50775f, (byte) 30);
				spawn(831349, 529.46533f, 582.23792f, 199.50775f, (byte) 30);
				spawn(831349, 530.72772f, 549.67969f, 199.50775f, (byte) 30);
				spawn(831349, 536.98706f, 578.31433f, 199.50775f, (byte) 30);
				spawn(831349, 539.05304f, 552.27924f, 199.50775f, (byte) 30);
				spawn(831349, 542.64111f, 560.79907f, 200.3221f, (byte) 30);
				spawn(831349, 543.323f, 572.56665f, 199.50775f, (byte) 30);
			}
		}, 36000);
	}

	private void openBoxes() {
		openBoxesTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				AI2Actions.useSkill(HarlequinLordReshkaAI2.this, 21477);
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1501146, getObjectId(), 0, 0);
			}
		}, 30000);
		openBoxesTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				AI2Actions.useSkill(HarlequinLordReshkaAI2.this, 21477);
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1501147, getObjectId(), 0, 0);
			}
		}, 60000);
	}
}