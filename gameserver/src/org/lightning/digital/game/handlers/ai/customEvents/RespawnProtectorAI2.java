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
package org.lightning.digital.game.handlers.ai.customEvents;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;


/**
 * @author ViAl
 *
 */
@AIName("rvr_respawn_protector")
public class RespawnProtectorAI2 extends GeneralNpcAI2 {

	private static final long CHECK_DELAY = 3000;
	private Future<?> checkTask;
	
	@Override
	protected void handleCreatureSee(Creature c) {
		super.handleCreatureSee(c);
		if(c instanceof Player) {
			Player p = (Player) c;
			if(p.getRace() != getOwner().getRace())
				TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, "Вы вошли на вражескую территорию, ваши хп отнимаются",
					"You've entered enemy race respawn, your hitpoints decreasing");
		}
	}
	
	@Override
	protected void handleCreatureNotSee(Creature c) {
		super.handleCreatureSee(c);
		if(c instanceof Player) {
			Player p = (Player) c;
			if(p.getRace() != getOwner().getRace())
				TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, "Вы покинули вражескую территорию",
					"You leaved enemy race respawn");
		}
	}
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		this.checkTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			for(Player p : getOwner().getKnownList().getKnownPlayers().values()) {
				if(p.getLifeStats().isAlreadyDead())
					continue;
				if(p.getRace() != getOwner().getRace()) {
					TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, "Вы находитесь на вражеском респавне, ваши хп отнимаются");
					p.getLifeStats().reduceHp((int) (p.getLifeStats().getMaxHp() * 0.3), getOwner());
				}
			}
		}, 0, CHECK_DELAY);
	}
	
	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		if(this.checkTask != null) {
			this.checkTask.cancel(true);
			this.checkTask = null;
		}
	}
}
