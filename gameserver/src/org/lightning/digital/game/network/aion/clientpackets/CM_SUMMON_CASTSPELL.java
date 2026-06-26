/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.summons.SkillOrder;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.services.WorldActionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer, KID
 */
public class CM_SUMMON_CASTSPELL extends AionClientPacket {

	private static final Logger log = LoggerFactory.getLogger(CM_SUMMON_CASTSPELL.class);
	private int summonObjId;
	private int targetObjId;
	private int skillId;
	private int skillLvl;
	@SuppressWarnings("unused")
	private int unk; // probably related to release

	public CM_SUMMON_CASTSPELL(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		summonObjId = readD();
		skillId = readH();
		skillLvl = readC();
		targetObjId = readD();
		unk = readD();
	}

	@Override
	protected void runImpl() {
		Player player = getConnection().getActivePlayer();

		final Summon summon = player.getSummon();
		if (summon == null) {
			log.warn("summon castspell without active summon on {}.", player.getName());
			return;
		}
		if (summon.getObjectId() != summonObjId) {
			log.warn("summon castspell from a different summon instance on {}.", player.getName());
			return;
		}
		
		if(!WorldActionService.getInstance().canSummonCastspell(player, summon))
			return;

		Creature target = null;
		if (targetObjId != summon.getObjectId()) {
			VisibleObject obj = summon.getKnownList().getObject(targetObjId);
			if (obj instanceof Creature) {
				target = (Creature) obj;
			}
		}
		else {
			target = summon;
		}

		if (target != null) {
			final SkillOrder order = summon.retrieveNextSkillOrder();
			if (order != null && order.getTarget() == target) {
				if (order.getSkillId() != skillId || order.getSkillLevel() != skillLvl)
					log.warn("Player {} used summon order with a different skill: skillId {}->{}; skillLvl {}->{}.", player.getName(), skillId,
						order.getSkillId(), skillLvl, order.getSkillLevel());

				ThreadPoolManager.getInstance().execute(() -> {
					summon.getController().useSkill(order);
				});
			}
		}
		else
			log.warn("summon castspell on a wrong target on {}.", player.getName());
	}
}
