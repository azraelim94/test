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
 * @modified Tibald
 */
@InstanceID(300630000)
public class AnguishedDragonLordsRefuge extends GeneralInstanceHandler {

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
		case 702729:
			despawnNpc(800431);
			spawn(800430, 502.426f, 510.462f, 417.405f, (byte) 0);
			break;
		case 236278: // fissurefang - NEW
			despawnNpc(236278); // despawn fissurefang corpse - NEW
			performSkillToTarget(236276, 236276, 20979); // remove Fissure Buff - NEW
			sendMsg(1401533);
			checkIncarnationKills();
			break;
		case 236279: // graviwing -NEW
			despawnNpc(236279); // despawn graviwing corpse - NEW
			performSkillToTarget(236276, 236276, 20981); // remove Gravity Buff - NEW
			sendMsg(1401535);
			checkIncarnationKills();
			break;
		case 236280: // wrathclaw - NEW
			despawnNpc(236280); // despawn wrathclaw corpse - NEW
			performSkillToTarget(236276, 236276, 20980); // remove Wrath Buff - NEW
			sendMsg(1401534);
			checkIncarnationKills();
			break;
		case 236281: // petriscale - NEW
			despawnNpc(236281); // despawn petriscale corpse - NEW
			performSkillToTarget(236276, 236276, 20982); // remove Petrification Buff - NEW
			sendMsg(1401536);
			checkIncarnationKills();
			break;
		case 731629:
			instance.getNpc(236274).getEffectController().removeEffect(20590); // changed
			break;
		case 731630:
			instance.getNpc(236274).getEffectController().removeEffect(20591); // changed
			break;
		case 236274: // Calindi Flamelord //changed
			despawnNpc(730694); // despawn tiamat aetheric field
			despawnNpc(731629); // despawn Surkanas if spawned
			despawnNpc(731630); // despawn Surkanas if spawned
			performSkillToTarget(236275, 236275, 20919); // Transformation - NEW
			ThreadPoolManager.getInstance().schedule(() -> {
				despawnNpc(236275); // despawn tiamat woman (1st spawn) - NEW
				spawn(236276, 466.7468f, 514.5500f, 417.4044f, (byte) 0);// tiamat dragon 2nd Spawn - NEW
				performSkillToTarget(236276, 236276, 20975); // Fissure Buff - NEW
				performSkillToTarget(236276, 236276, 20976); // Wrath Buff - NEW
				performSkillToTarget(236276, 236276, 20977); // Gravity Buff - NEW
				performSkillToTarget(236276, 236276, 20978); // Petrification Buff - NEW
				performSkillToTarget(236276, 236276, 20984); // Unbreakable Wing (reflect) - NEW
			}, 5000);

			// schedule dragon lords roar skill to block all players before spawn empyrean
			// lords
			ThreadPoolManager.getInstance().schedule(() -> {
				performSkillToTarget(236276, 236276, 20920); // - NEW
			}, 8000);

			// spawn Kaisinel or Marchutan Gods (depends of group race)
			ThreadPoolManager.getInstance().schedule(() -> {
				spawn((instanceRace == Race.ELYOS ? 856020 : 856023), 504f, 515f, 417.405f, (byte) 60); // -NEW
			}, 15000);

			// schedule spawn of balaur spiritualists and broadcast messages
			ThreadPoolManager.getInstance().schedule(() -> {
				sendMsg(instanceRace == Race.ELYOS ? 1401531 : 1401532);
				// spawn balaur spritualists (will defend Internal Passages)
				spawn(856483, 463f, 568f, 417.405f, (byte) 105); // changed 283163
				spawn(856484, 545f, 568f, 417.405f, (byte) 78); // changed 283164
				spawn(856485, 545f, 461f, 417.405f, (byte) 46); // changed 283165
				spawn(856486, 463f, 461f, 417.405f, (byte) 17); // changed 283166
			}, 40000);
			break;
		case 236277: // Tiamat Dragon (3rd spawn) - NEW
			if (failTask != null && !failTask.isDone())
				failTask.cancel(true);
			spawn(702729, 480f, 514f, 417.405f, (byte) 0);// tiamat treasure chest reward - NEW
			spawn(833482, 548.18683f, 514.54523f, 420f, (byte) 0, 23);
			spawn(800431, 487.1744f, 513.9695f, 417.405f, (byte) 0);
			spawn(800464, 544.964f, 517.898f, 417.405f, (byte) 113);
			spawn(800465, 545.605f, 510.325f, 417.405f, (byte) 17);
			break;
		case 856483: // balaur spiritualist (spawn Portal after die) changed 283163 - NEW
			healEmpyreanLord(0); // heal Empyrean Lord
			spawn(730675, 460.082f, 571.978f, 417.405f, (byte) 43); // spawn portal to tiamat incarnation - NEW
			break;
		case 856484: // changed 283164 - NEW
			healEmpyreanLord(1);
			spawn(730676, 547.822f, 571.876f, 417.405f, (byte) 18);// - NEW
			break;
		case 856485: // changed 283165//- NEW
			healEmpyreanLord(2);
			spawn(730674, 547.909f, 456.568f, 417.405f, (byte) 103);// - NEW
			break;
		case 856486: // changed 283166//- NEW
			healEmpyreanLord(3);
			spawn(730673, 459.548f, 456.849f, 417.405f, (byte) 78);// - NEW
			break;
		case 236276: // Tiamat Dragon (1st spawn) - Players cannot kill tiamat, they must kill 4
						// incanation before - NEW
			// TODO: what to do?
			break;
		case 856020: // Kaisinel Gods (1st Spawn) // - NEW
		case 856023: // Marchutan Gods (1st Spawn) // -NEW
			sendMsg(1401542);
			Npc tiamat = getNpc(236276); // - NEW
			tiamat.getController().useSkill(20983);
			ThreadPoolManager.getInstance().schedule(() -> {
				despawnNpc(236276);// despawn tiamat dragon - NEW
				spawn(730694, 436.7526f, 513.8103f, 420.6662f, (byte) 0, 14); // re-spawn tiamat aetheric field
				spawn(236275, 451.9700f, 514.5500f, 417.4044f, (byte) 0); // re-spawn tiamat woman to initial
																			// position - NEW
				sendMsg(1401563);// broadcast message of instance failed
				spawn(833482, 548.18683f, 514.54523f, 420f, (byte) 0, 23); // spawn exit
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
			if (isSpawned(236277)) { // -NEW
				despawnNpc(236277); // despawn tiamat dragon - NEW
				spawn(730694, 436.7526f, 513.8103f, 420.6662f, (byte) 0, 14); // re-spawn tiamat aetheric field
				spawn(236275, 451.9700f, 514.5500f, 417.4044f, (byte) 0); // re-spawn tiamat woman to initial
																			// position - NEW
				sendMsg(1401563); // broadcast message of instance failed
				spawn(833482, 548.18683f, 514.54523f, 420f, (byte) 0, 23); // spawn exit
			}
		}, 1800000);
	}

	private void healEmpyreanLord(int id) {
		int npcId = instanceRace == Race.ELYOS ? 856020 : 856023; // -NEW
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
			if (!isSpawned(236276)) { // - NEW
				return;
			}
			Npc npc = getNpc(236276); // -NEW
			final int npcId = instanceRace == Race.ELYOS ? 856020 : 856023; // -NEW
			final int msg = instanceRace == Race.ELYOS ? 1401540 : 1401541;
			npc.getEffectController().removeEffect(20984);// dispel Unbreakable Wing (reflect)
			sendMsg(1401537);
			// schedule spawn of empyrean lords for final attack to tiamat before became
			// exausted
			ThreadPoolManager.getInstance().schedule(() -> {
				if (isSpawned(npcId)) {
					despawnNpc(npcId);
					spawn(npcId + 1, 528f, 514f, 417.405f, (byte) 60);
				}
			}, 30000);
			// schedule spawn of Tiamat 3rd Spawn
			ThreadPoolManager.getInstance().schedule(() -> {
				if (isSpawned(npcId + 1)) {
					spawn(856043, 461f, 514f, 417.405f, (byte) 0);
					spawn(282362, 461f, 514f, 417.405f, (byte) 0);
					spawn(236277, 461f, 514f, 417.405f, (byte) 0); // - NEW
					ThreadPoolManager.getInstance().schedule(() -> {
						despawnNpc(282362);
						despawnNpc(856043);
						despawnNpc(236276); // - NEW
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
		switch (npc.getNpcId()) {
		case 730673:
			TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 217.144f, 195.616f,
					246.0712f, (byte) 0);
			break;
		case 730674:
			TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 785.866f, 197.713f,
					246.0712f, (byte) 0);
			break;
		case 730675:
			TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 217.947f, 832.552f,
					246.0712f, (byte) 0);
			break;
		case 730676:
			TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 779.178f, 833.055f,
					246.0712f, (byte) 0);
			break;
		case 730633:
			TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 461.493f, 459.308f,
					417.405f, (byte) 0);
			break;
		case 730634:
			TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 546.01f, 458.934f,
					417.405f, (byte) 0);
			break;
		case 730635:
			TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 462.188f, 568.913f,
					417.405f, (byte) 0);
			break;
		case 730636:
			TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 545.773f, 569.225f,
					417.405f, (byte) 0);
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
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
				player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);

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
