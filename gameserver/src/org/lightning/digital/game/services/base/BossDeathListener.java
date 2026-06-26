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
package org.lightning.digital.game.services.base;

import org.lightning.digital.game.engines.ai.GeneralAIEvent;
import org.lightning.digital.game.engines.ai.callbacks.OnDieEventListener;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.AionObject;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.services.BaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Source
 * @modified Rolandas
 */
public class BossDeathListener extends OnDieEventListener {

	private final Base<?> base;
	
	private static final Logger log = LoggerFactory.getLogger(BossDeathListener.class);

	public BossDeathListener(Base<?> base) {
		this.base = base;
	}

	@Override
	public void onBeforeEvent(GeneralAIEvent event) {
		super.onBeforeEvent(event);
		if (!event.isHandled())
			return;

		AionObject winner = event.getSource().getOwner().getAggroList().getMostDamage();

		if (winner instanceof Creature) {
			Creature kill = (Creature) winner;
			if (kill.getRace().isPlayerRace())
				base.setRace(kill.getRace());
		}
		else if (winner instanceof TemporaryPlayerTeam) {
			TemporaryPlayerTeam<?> team = (TemporaryPlayerTeam<?>) winner;
			if (team.getRace().isPlayerRace())
				base.setRace(team.getRace());
		}
		else
			base.setRace(Race.NPC);

		log.info("Base " + base.getId() + " is captured from race " + base.getRace());
		BaseService.getInstance().capture(base.getId(), base.getRace());
	}

	@Override
	public void onAfterEvent(GeneralAIEvent event) {
	}

}
