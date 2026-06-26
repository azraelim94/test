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
package org.lightning.digital.game.handlers.ai.instances.drakenSphile;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.skillengine.SkillEngine;

import com.aionemu.commons.utils.Rnd;

@AIName("beritra")
public class BeritraAI2 extends AggressiveNpcAI2 {
	private Future<?> rebuff;
	private Future<?> buffCheck;

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	@Override
	protected void handleDied() {
		if (rebuff != null) {
			rebuff.cancel(true);
		}
		if (buffCheck != null) {
			buffCheck.cancel(true);
		}
		super.handleDied();
	}

	@Override
	protected void handleDespawned() {
		if (rebuff != null) {
			rebuff.cancel(true);
		}
		if (buffCheck != null) {
			buffCheck.cancel(true);
		}
		super.handleDespawned();
	}

	private void checkPercentage(int hpPercentage) {
		if (getOwner().getNpcId() == 236245 || getOwner().getNpcId() == 236246 || getOwner().getNpcId() == 236247) {
			if (hpPercentage == 100) {
				if (rebuff != null) {
					rebuff.cancel(true);
				}
			}
			if (hpPercentage < 100 && hpPercentage > 40) {
				if (rebuff == null) {
					rebuff = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
						switch (Rnd.get(1, 3)) {
						case 1:
							if (!getOwner().getEffectController().isAbnormalPresentBySkillId(21610)) {
								SkillEngine.getInstance()
										.getSkill(getOwner(), (getNpcId() == 236245 ? 21610 : 21610), 60, getOwner())
										.useSkill();
							}
							break;
						case 2:
							if (!getOwner().getEffectController().isAbnormalPresentBySkillId(21611)) {
								SkillEngine.getInstance()
										.getSkill(getOwner(), (getNpcId() == 236245 ? 21611 : 21611), 60, getOwner())
										.useSkill();
							}
							break;
						case 3:
							if (!getOwner().getEffectController().isAbnormalPresentBySkillId(21612)) {
								SkillEngine.getInstance()
										.getSkill(getOwner(), (getNpcId() == 236245 ? 21612 : 21612), 60, getOwner())
										.useSkill();
							}
							break;
						}
					}, 90000, 90000);
				}
			}
			if (hpPercentage <= 40) {
				rebuff.cancel(true);
				if (rebuff == null) {
					rebuff = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
						switch (Rnd.get(1, 2)) {
						case 1:
							if (!getOwner().getEffectController().isAbnormalPresentBySkillId(21610)) {
								SkillEngine.getInstance()
										.getSkill(getOwner(), (getNpcId() == 236245 ? 21610 : 21610), 60, getOwner())
										.useSkill();
							}
							break;
						case 2:
							if (!getOwner().getEffectController().isAbnormalPresentBySkillId(21611)) {
								SkillEngine.getInstance()
										.getSkill(getOwner(), (getNpcId() == 236245 ? 21611 : 21611), 60, getOwner())
										.useSkill();
							}
							break;
						}
					}, 90000, 90000);
				}
			}
			if (hpPercentage <= 25) {
				if (buffCheck == null) {
					buffCheck = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
						if (getOwner().getEffectController().isAbnormalPresentBySkillId(21612)) {
							SkillEngine.getInstance()
									.getSkill(getOwner(), (getNpcId() == 236245 ? 21611 : 21611), 60, getOwner())
									.useSkill();
						} else {
							buffCheck.cancel(true);
						}
					}, 30000, 30000);

				}
			}

		}
	}
}
