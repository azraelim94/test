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
package org.lightning.digital.game.handlers.instances;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAY_MOVIE;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.knownlist.Visitor;

/**
 * @author Ritsu, Luzien
 * @see http://gameguide.na.aiononline.com/aion/Padmarashka%27s+Cave+Walkthrough
 */
@InstanceID(320150000)
public class PadmarashkasCaveInstance extends GeneralInstanceHandler {

	private AtomicBoolean moviePlayed = new AtomicBoolean();
	private AtomicInteger killedPadmarashkaProtector = new AtomicInteger();
	private AtomicInteger killedEggs = new AtomicInteger();

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		final int npcId = npc.getNpcId();
		switch (npcId) {
		case 218670:
		case 218671:
		case 218673:
		case 218674:
			if (killedPadmarashkaProtector.incrementAndGet() == 4) {
				killedPadmarashkaProtector.set(0);
				final Npc padmarashka = getNpc(218756);
				if (padmarashka != null && !padmarashka.getLifeStats().isAlreadyDead()) {
					padmarashka.getEffectController().unsetAbnormal(AbnormalState.SLEEP.getId());
					// padmarashka.getEffectController().broadCastEffects(0);
					SkillEngine.getInstance().getSkill(padmarashka, 19187, 55, padmarashka).useNoAnimationSkill();
					padmarashka.getEffectController().removeEffect(19186); // skill should handle this TODO: fix
					ThreadPoolManager.getInstance().schedule(() -> {
						padmarashka.getAi2().onCreatureEvent(AIEventType.CREATURE_AGGRO,
								instance.getPlayersInside().get(0));
					}, 1000);
				}
			}
			break;
		case 282613:
		case 282614:
			if (killedEggs.incrementAndGet() == 20) { // TODO: find value
				final Npc padmarashka = getNpc(218756);
				if (padmarashka != null && !padmarashka.getLifeStats().isAlreadyDead()) {
					SkillEngine.getInstance().applyEffectDirectly(20101, padmarashka, padmarashka, 0);
				}
			}
			break;
		}
	}

	@Override
	public void onEnterZone(Player player, ZoneInstance zone) {
		if (zone.getAreaTemplate().getZoneName() == ZoneName.get("PADMARASHKAS_NEST_320150000")) {
			if (moviePlayed.compareAndSet(false, true))
				sendMovie();
		}
	}

	@Override
	public boolean onDie(final Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
				player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);

		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
		return true;
	}

	private void sendMovie() {
		instance.doOnAllPlayers(new Visitor<Player>() {

			@Override
			public void visit(Player player) {
				PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(0, 488));
			}
		});
	}

	@Override
	public void onInstanceDestroy() {
		moviePlayed.set(false);
		killedPadmarashkaProtector.set(0);
	}
}
