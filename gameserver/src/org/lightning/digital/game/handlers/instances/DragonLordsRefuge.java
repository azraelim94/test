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

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.actions.NpcActions;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author Bobobear
 * @modified Luzien
 */
@InstanceID(300520000)
public class DragonLordsRefuge extends GeneralInstanceHandler {

	private final AtomicInteger specNpcKilled = new AtomicInteger();
	private boolean isInstanceDestroyed;
	private Race instanceRace;
	private Future<?> failTask;

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		if (isInstanceDestroyed) {
			return;
		}

		int npcId = npc.getNpcId();

		switch (npcId) {
                        case 701542:
                                despawnNpc(800431);
                                spawn(800430, 502.426f, 510.462f, 417.405f, (byte) 0);
                                break;
			case 219365: // fissurefang
				despawnNpc(219365); // despawn fissurefang corpse
				performSkillToTarget(219361, 219361, 20979); // remove Fissure Buff
				sendMsg(1401533);
				checkIncarnationKills();
				break;
			case 219366: // graviwing
				despawnNpc(219366); // despawn graviwing corpse
				performSkillToTarget(219361, 219361, 20981); // remove Gravity Buff
				sendMsg(1401535);
				checkIncarnationKills();
				break;
			case 219367: // wrathclaw
				despawnNpc(219367); // despawn wrathclaw corpse
				performSkillToTarget(219361, 219361, 20980); // remove Wrath Buff
				sendMsg(1401534);
				checkIncarnationKills();
				break;
			case 219368: // petriscale
				despawnNpc(219368); // despawn petriscale corpse
				performSkillToTarget(219361, 219361, 20982); // remove Petrification Buff
				sendMsg(1401536);
				checkIncarnationKills();
				break;
			case 730695:
				instance.getNpc(219359).getEffectController().removeEffect(20590);
				break;
			case 730696:
				instance.getNpc(219359).getEffectController().removeEffect(20591);
				break;
			case 219359: // Calindi Flamelord
				despawnNpc(730694); // despawn tiamat aetheric field
				despawnNpc(730695); // despawn Surkanas if spawned
				despawnNpc(730696); // despawn Surkanas if spawned
				performSkillToTarget(219360, 219360, 20919); // Transformation
				ThreadPoolManager.getInstance().schedule(() -> {
					despawnNpc(219360); // despawn tiamat woman (1st spawn)
					spawn(219361, 466.7468f, 514.5500f, 417.4044f, (byte) 0);// tiamat dragon 2nd Spawn
					performSkillToTarget(219361, 219361, 20975); // Fissure Buff
					performSkillToTarget(219361, 219361, 20976); // Wrath Buff
					performSkillToTarget(219361, 219361, 20977); // Gravity Buff
					performSkillToTarget(219361, 219361, 20978); // Petrification Buff
					performSkillToTarget(219361, 219361, 20984); // Unbreakable Wing (reflect)
				}, 5000);

				// schedule dragon lords roar skill to block all players before spawn empyrean lords
				ThreadPoolManager.getInstance().schedule(() -> {
					performSkillToTarget(219361, 219361, 20920);
				}, 8000);

				// spawn Kaisinel or Marchutan Gods (depends of group race)
				ThreadPoolManager.getInstance().schedule(() -> {
					spawn((instanceRace == Race.ELYOS ? 219488 : 219491), 504f, 515f, 417.405f, (byte) 60);
				}, 15000);

				// schedule spawn of balaur spiritualists and broadcast messages
				ThreadPoolManager.getInstance().schedule(() -> {
					sendMsg(instanceRace == Race.ELYOS ? 1401531 : 1401532);
					// spawn balaur spritualists (will defend Internal Passages)
					spawn(283163, 463f, 568f, 417.405f, (byte) 105);
					spawn(283164, 545f, 568f, 417.405f, (byte) 78);
					spawn(283165, 545f, 461f, 417.405f, (byte) 46);
					spawn(283166, 463f, 461f, 417.405f, (byte) 17);
				}, 40000);
				break;
			case 219362: // Tiamat Dragon (3rd spawn)
				if (failTask != null && !failTask.isDone())
					failTask.cancel(true);
				spawn(701542, 480f, 514f, 417.405f, (byte) 0);// tiamat treasure chest reward
				spawn(730630, 548.18683f, 514.54523f, 420f, (byte) 0, 23);
				spawn(800431, 487.1744f, 513.9695f, 417.405f, (byte) 0);
				spawn(800464, 544.964f, 517.898f, 417.405f, (byte) 113);
				spawn(800465, 545.605f, 510.325f, 417.405f, (byte) 17);
				break;
			case 283163: // balaur spiritualist (spawn Portal after die)
				healEmpyreanLord(0); // heal Empyrean Lord
				spawn(730675, 460.082f, 571.978f, 417.405f, (byte) 43); // spawn portal to tiamat incarnation
				break;
			case 283164:
				healEmpyreanLord(1);
				spawn(730676, 547.822f, 571.876f, 417.405f, (byte) 18);
				break;
			case 283165:
				healEmpyreanLord(2);
				spawn(730674, 547.909f, 456.568f, 417.405f, (byte) 103);
				break;
			case 283166:
				healEmpyreanLord(3);
				spawn(730673, 459.548f, 456.849f, 417.405f, (byte) 78);
				break;
			case 219361: // Tiamat Dragon (1st spawn) - Players cannot kill tiamat, they must kill 4 incanation before
				// TODO: what to do?
				break;
			case 219488: // Kaisinel Gods (1st Spawn)
			case 219491: // Marchutan Gods (1st Spawn)
				sendMsg(1401542);
				Npc tiamat = getNpc(219361);
				tiamat.getController().useSkill(20983);
				ThreadPoolManager.getInstance().schedule(() -> {
					despawnNpc(219361);// despawn tiamat dragon
					spawn(730694, 436.7526f, 513.8103f, 420.6662f, (byte) 0, 14); // re-spawn tiamat aetheric field
					spawn(219360, 451.9700f, 514.5500f, 417.4044f, (byte) 0); // re-spawn tiamat woman to initial position
					sendMsg(1401563);// broadcast message of instance failed
					spawn(730630, 548.18683f, 514.54523f, 420f, (byte) 0, 23); // spawn exit
				}, 5000);
				// TODO: check on retail
				break;
		}
	}

	private void performSkillToTarget(int npcId, int targetId, int skillId) {
		if (isSpawned(npcId) && isSpawned(targetId)) {
			final Npc npc = getNpc(npcId);
			final Npc target = getNpc(targetId);
			SkillEngine.getInstance().getSkill(npc, skillId, 100, target).useSkill();
		}
	}

	private void despawnNpc(int npcId) {
		Npc npc = getNpc(npcId);
		if (npc != null) {
			npc.getController().onDelete();
		}
	}

	private boolean isSpawned(int npcId) {
		Npc npc = getNpc(npcId);
		if (!isInstanceDestroyed && npc != null && !NpcActions.isAlreadyDead(npc))
			return true;
		return false;
	}

	private void startFinalTimer() {
		sendMsg(1401547);// broadcast message for start time
		failTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (isSpawned(219362)) {
				despawnNpc(219362); // despawn tiamat dragon
				spawn(730694, 436.7526f, 513.8103f, 420.6662f, (byte) 0, 14); // re-spawn tiamat aetheric field
				spawn(219360, 451.9700f, 514.5500f, 417.4044f, (byte) 0); // re-spawn tiamat woman to initial position
				sendMsg(1401563); // broadcast message of instance failed
				spawn(730630, 548.18683f, 514.54523f, 420f, (byte) 0, 23); // spawn exit
			}
		}, 1800000);
	}

	private void healEmpyreanLord(int id) {
		int npcId = instanceRace == Race.ELYOS ? 219488 : 219491;
		int skill = 20993 + id;
		Npc npc = instance.getNpc(npcId);
		if (npc != null && !NpcActions.isAlreadyDead(npc)) {
			SkillEngine.getInstance().getSkill(npc, skill, 60, npc).useNoAnimationSkill(); // heal 7% + def buff
			sendMsg(1401551);
		}
	}

	private void checkIncarnationKills() {
		int killedCount = specNpcKilled.incrementAndGet();
		if (killedCount == 4) {
			if (!isSpawned(219361)) {
				return;
			}
			Npc npc = getNpc(219361);
			final int npcId = instanceRace == Race.ELYOS ? 219488 : 219491;
			final int msg = instanceRace == Race.ELYOS ? 1401540 : 1401541;
			npc.getEffectController().removeEffect(20984);// dispel Unbreakable Wing (reflect)
			sendMsg(1401537);
			// schedule spawn of empyrean lords for final attack to tiamat before became exausted
			ThreadPoolManager.getInstance().schedule(() -> {
				if (isSpawned(npcId)) {
					despawnNpc(npcId);
					spawn(npcId + 1, 528f, 514f, 417.405f, (byte) 60);
				}
			}, 30000);
			// schedule spawn of Tiamat 3rd Spawn
			ThreadPoolManager.getInstance().schedule(() -> {
					if (isSpawned(npcId + 1)) {
						spawn(283137, 461f, 514f, 417.405f, (byte) 0);
						spawn(283134, 461f, 514f, 417.405f, (byte) 0);
						spawn(219362, 461f, 514f, 417.405f, (byte) 0);
						ThreadPoolManager.getInstance().schedule(() -> {
								despawnNpc(283134);
								despawnNpc(283137);
								despawnNpc(219361);
								sendMsg(msg);
								ThreadPoolManager.getInstance().schedule(() -> {
										startFinalTimer();
								}, 10000);
						}, 2000);
					}
			}, 40000);
		}
	}

        @Override
        public void handleUseItemFinish(Player player, Npc npc) {
            super.handleUseItemFinish(player, npc);
            switch(npc.getNpcId()) {
                case 730673:
                    TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 217.144f, 195.616f, 246.0712f, (byte) 0);
                    break;
                case 730674:
                    TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 785.866f, 197.713f, 246.0712f, (byte) 0);
                    break;
                case 730675:
                    TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 217.947f, 832.552f, 246.0712f, (byte) 0);
                    break;
                case 730676:
                    TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 779.178f, 833.055f, 246.0712f, (byte) 0);
                    break;
                case 730633:
                    TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 461.493f, 459.308f, 417.405f, (byte) 0);
                    break;
                case 730634:
                    TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 546.01f, 458.934f, 417.405f, (byte) 0);
                    break;
                case 730635:
                    TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 462.188f, 568.913f, 417.405f, (byte) 0);
                    break;
                case 730636:
                    TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 545.773f, 569.225f, 417.405f, (byte) 0);
                    break;
            }
        }
        
	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
	}

	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
	}

	@Override
	public boolean onDie(final Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player,
			new SM_EMOTION(player, EmotionType.DIE, 0, player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);

		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
		return true;
	}

	@Override
	public void onEnterInstance(Player player) {
		if (instanceRace == null) {
			instanceRace = player.getRace();
		}
	}

	@Override
	public void onExitInstance(Player player) {
		TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
	}
}
