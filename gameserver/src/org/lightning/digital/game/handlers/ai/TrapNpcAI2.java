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
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai;

import java.util.concurrent.Future;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.state.CreatureVisualState;
import org.lightning.digital.game.model.skill.NpcSkillEntry;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_STATE;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ATracer
 */
@AIName("trap")
public class TrapNpcAI2 extends NpcAI2 {

	private Future<?> despawnTask;

	@Override
	protected void handleCreatureSee(Creature creature) {
		super.handleCreatureSee(creature);
		tryActivateTrap(creature, false);
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		super.handleCreatureMoved(creature);
		tryActivateTrap(creature, true);
	}

	private void tryActivateTrap(Creature creature, boolean isInMove) {
		if (despawnTask != null) {
			return;
		}

		int range = getOwner().getGameStats().getAttackRange().getCurrent();
		if (!creature.getLifeStats().isAlreadyDead() && !creature.isInVisualState(CreatureVisualState.BLINKING) && isInRange(creature, range - 2)) {

			Creature creator = (Creature) getCreator();
			if (!creator.isEnemy(creature)) {
				return;
			}
			explode(creature);
		}
	}

	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		if (getObjectTemplate().getName().toLowerCase().equals("shock trap")
				|| getObjectTemplate().getName().toLowerCase().equals("collision trap")
				|| getObjectTemplate().getName().toLowerCase().equals("scrapped mechanisms")) {
			explode(getOwner());
		}
	}

	private void explode(final Creature creature) {
		NpcSkillEntry npcSkill = getSkillList().getRandomSkill();
		if (npcSkill == null) {
			return;
		}
		SkillTemplate skillTemplate = DataManager.SKILL_DATA.getSkillTemplate(npcSkill.getSkillId());
		despawnTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (getOwner() == null || getOwner().getLifeStats().isAlreadyDead()) {
				return;
			}
			getOwner().getController().onDelete();
		}, skillTemplate.getDuration() + 1000);
		getOwner().unsetVisualState(CreatureVisualState.HIDE1);
		PacketSendUtility.broadcastPacket(getOwner(), new SM_PLAYER_STATE(getOwner()));
		AI2Actions.targetCreature(TrapNpcAI2.this, creature);
		getOwner().getKnownList().doUpdate();
		AI2Actions.useSkill(TrapNpcAI2.this, npcSkill.getSkillId());
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	@Override
	protected AIAnswer pollInstance(AIQuestion question) {
		switch (question) {
			case SHOULD_DECAY:
				return AIAnswers.NEGATIVE;
			case SHOULD_RESPAWN:
				return AIAnswers.NEGATIVE;
			case SHOULD_REWARD:
				return AIAnswers.NEGATIVE;
			default:
				return null;
		}
	}
}