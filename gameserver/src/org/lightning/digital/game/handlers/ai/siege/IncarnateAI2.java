/*
 * This file is part of archeage-emu <aion-lightning.org>.
 * 
 * archeage-emu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * archeage-emu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with archeage-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.siege;

import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.SiegeConfig;
import org.lightning.digital.game.controllers.effect.EffectController;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.ChatType;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.network.aion.serverpackets.SM_MESSAGE;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;

/**
 *
 * @author Source
 */
@AIName("incarnate")
public class IncarnateAI2 extends SiegeNpcAI2 {

	Future<?> avatar_scan;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		avatar_scan = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (SiegeConfig.SIEGE_IDA_ENABLED) {
				getOwner().getKnownList().doOnAllPlayers((Player) -> {
					if (Player.getAbyssRank().getRank().getId() > AbyssRankEnum.STAR4_OFFICER.getId()) {
						boolean inform = false;
						EffectController controller = Player.getEffectController();
						for (Effect eff : controller.getAbnormalEffects()) {
							if (eff.isDeityAvatar()) {
								eff.endEffect();
								getOwner().getEffectController().clearEffect(eff);
								inform = true;
							}
						}

						if (inform) {
							String message = "The power of incarnation removes " + Player.getName() + " morph state.";
							PacketSendUtility.broadcastPacket(getOwner(), new SM_MESSAGE(getObjectId(),
									getOwner().getName(), message, ChatType.BRIGHT_YELLOW_CENTER));
						}
					}
				});
			}
		}, 10000, 10000);
	}

	// spawn for quest
	@Override
	protected void handleDied() {
		super.handleDied();
		int npc = getOwner().getNpcId();
		switch (npc) {
		case 259614:
			spawn(701237, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
			despawnClaw();
			break;
		}
	}

	private void despawnClaw() {
		final Npc claw = getPosition().getWorldMapInstance().getNpc(701237);
		ThreadPoolManager.getInstance().schedule(() -> {
			claw.getController().onDelete();
		}, 60000 * 5);
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		avatar_scan.cancel(true);
	}

}