/*
T * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.events.instance;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.lightning.digital.game.controllers.effect.PlayerEffectController;
import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.instancereward.EternalBastionReward;
import org.lightning.digital.game.model.instance.instancereward.InstanceReward;
import org.lightning.digital.game.model.instance.playerreward.EternalBastionPlayerReward;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_FORCED_MOVE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
@EventID(8005)
public class EternalBastionEventHandler_8005 extends GeneralEventHandler {

	private List<Future<?>> tasks = new ArrayList<>();
	private List<Npc> npcObjects = new ArrayList<>();
	private EternalBastionReward instanceReward;
	private final AtomicInteger specNpcKilled = new AtomicInteger();
	private Race spawnRace;
	private int CannonDestroy;
	private int Wave01Begin;
	private int Wave02Begin;
	private int Wave03Begin;
	private int Wave04Begin;
	private int waveFazeGround = 1;
	private int waveFazeTop = 1;
	private int rank;

	protected EternalBastionPlayerReward getPlayerReward(Player player) {
		instanceReward.regPlayerReward(player);
		return (EternalBastionPlayerReward) instanceReward.getPlayerReward(player.getObjectId());
	}

	private boolean containPlayer(Integer object) {
		return instanceReward.containPlayer(object);
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		Creature master = npc.getMaster();
		if (master instanceof Player)
			return;
		int npcId = npc.getNpcId();
		Player player = npc.getAggroList().getMostPlayerDamage();
		switch (npcId) {
			case 230782: // Eternal Bastion Barricade.
				despawnNpc(npc);
				break;
			case 233313:
				despawnNpc(npc);
				addPoints(npc, player, 20);
				break;
			case 233309:
				despawnNpc(npc);
				addPoints(npc, player, 33);
				break;
			case 233312:
			case 233314:
			case 233315:
			case 231110:
			case 231111:
			case 231112:
			case 231113:
			case 231114:
			case 231115:
			case 231116:
			case 231117:
				despawnNpc(npc);
				addPoints(npc, player, 36);
				break;
			case 231118:
			case 231119:
			case 231120:
			case 231123:
			case 231124:
			case 231125:
			case 231126:
			case 231127:
			case 231128:
			case 233310:
			case 233311:
				despawnNpc(npc);
				addPoints(npc, player, 42);
				break;
			case 231149:
			case 231181:
				despawnNpc(npc);
				addPoints(npc, player, 266);
				break;
			case 230784:
			case 230785:
			case 231144:
			case 231151:
			case 231179:
				despawnNpc(npc);
				addPoints(npc, player, 334);
				break;
			case 230744:
			case 230745:
			case 230746: // Pashid Assault Tribuni Sentry.
			case 230749:
			case 230753:
			case 230754:
			case 230756:
			case 230757:
			case 231131:
			case 231132:
			case 231177: // Deathbringer Tariksha.
				addPoints(npc, player, 1002);
				break;
			case 231178:
				addPoints(npc, player, 1880);
				sendMsg(1401940); // MSG TD Notice 06.
				break;
			case 231133:
				addPoints(npc, player, 13424);
				break;
			// Died Guards
			case 209554:
			case 209555:
			case 209556:
			case 209557:
				instanceReward.addPoints((int) -1000);
				npc.getController().onDelete();
				sendMsg(1401939); // MSG TD Main Wave 06.
				break;
			// Destroy Gate
			case 831335:
			case 831333:
				instanceReward.addPoints((int) -1500);
				npc.getController().onDelete();
				break;
			case 231141: // Assault Drill
			case 231163: // Assault Drill
			case 231164: // Assault Drill
			case 231165: // Assault Drill
			case 231166: // Assault Drill
			case 231167: // Assault Drill
			case 231140: // Assault Pod
			case 231156: // Assault Pod
			case 231157: // Assault Pod
			case 231158: // Assault Pod
			case 231159: // Assault Pod
			case 231160: // Assault Pod
			case 231161: // Assault Pod
			case 231162: // Assault Pod
			case 231136: // Danuar Turret
			case 231137: // Danuar Turret
			case 231138: // Danuar Turret
			case 231139: // Danuar Turret
				CannonDestroy++;
				if (CannonDestroy == 1) {
					sendMsg(1401820); // First Destroy msg.
				} else if (CannonDestroy >= 2) {
					sendMsg(1401821);
				}
				despawnNpc(npc);
				addPoints(npc, player, 334);
				break;
			// 1 Wave Begin
			case 231169: // Commander.
			case 231168: // Commander.
			case 231170: // Commander.
				Wave01Begin++;
				if (Wave01Begin == 3) {
					sendMsg(1401816); // MSG Main Wave 02
					startAssaultBombTimer();
					// Uderground
					super.spawnEventObject(231171, 656.05f, 212.84f, 223.95f, (byte) 74); // Commander Matuk
					// Left Flang
					super.spawnEventObject(231172, 607.57f, 405.07f, 224.09f, (byte) 92); // Commander Badut
					super.spawnEventObject(233313, 609.18f, 407.78f, 224.12f, (byte) 92); // Guard
					super.spawnEventObject(233313, 605.69f, 407.75f, 224.01f, (byte) 92); // Guard
					// Right FLang
					super.spawnEventObject(231173, 652.82f, 461.09f, 225.62f, (byte) 98); // Commander Kastu
					super.spawnEventObject(233313, 659.12f, 457.89f, 225.76f, (byte) 98); // Guard
					super.spawnEventObject(233313, 650.74f, 454.19f, 225.86f, (byte) 98); // Guard
					super.spawnEventObject(233315, 652.53f, 470.91f, 225.70f, (byte) 98); // Guard
					super.spawnEventObject(233315, 645.05f, 467.01f, 225.68f, (byte) 98); // Guard
				}
				addPoints(npc, player, 1880);
				sendMsg(1401940); // MSG TD Notice 06.
				despawnNpc(npc);
				break;
			// 2 Wave Begin
			case 231171: // Commander.
			case 231172: // Commander.
			case 231173: // Commander.
				Wave02Begin++;
				if (Wave02Begin == 3) {
					sendMsg(1401817); // MSG Main Wave 03
					// Top
					super.spawnEventObject(231176, 758.98f, 393.70f, 243.35f, (byte) 47); // Commander Nitra
					// Left Flang
					super.spawnEventObject(231175, 584.28f, 371.35f, 225.35f, (byte) 113); // Commander Kaimdu
					super.spawnEventObject(233313, 588.92f, 364.62f, 224.98f, (byte) 113); // Guard
					super.spawnEventObject(233313, 592.30f, 373.44f, 224.06f, (byte) 113); // Guard
					super.spawnEventObject(233315, 577.68f, 377.08f, 225.97f, (byte) 113); // Guard
					super.spawnEventObject(233315, 575.73f, 368.95f, 226.28f, (byte) 113); // Guard
					// Right FLang
					super.spawnEventObject(231174, 652.82f, 461.09f, 225.62f, (byte) 98); // Commander Murat
					super.spawnEventObject(233313, 659.12f, 457.89f, 225.76f, (byte) 98); // Guard
					super.spawnEventObject(233313, 650.74f, 454.19f, 225.86f, (byte) 98); // Guard
					super.spawnEventObject(233315, 652.53f, 470.91f, 225.70f, (byte) 98); // Guard
					super.spawnEventObject(233315, 645.05f, 467.01f, 225.68f, (byte) 98); // Guard
				}
				addPoints(npc, player, 1880);
				sendMsg(1401940); // MSG TD Notice 06.
				despawnNpc(npc);
				break;
			// 3 Wave Begin
			case 231175: // Commander.
			case 231174: // Commander.
			case 231176: // Commander.
				Wave03Begin++;
				if (Wave03Begin == 3) {
					sendMsg(1401818); // MSG Main Wave 04
					super.spawnEventObject(231143, 613.27f, 262.20f, 228.26f, (byte) 3); // Pashid Siege Tower.
					super.spawnEventObject(231152, 608.41f, 303.55f, 228.29f, (byte) 113); // Pashid Siege Tower.
					super.spawnEventObject(231153, 626.25f, 351.28f, 226.01f, (byte) 113); // Pashid Siege Tower.
					super.spawnEventObject(231154, 672.08f, 416.16f, 228.01f, (byte) 75); // Pashid Siege Tower.
					super.spawnEventObject(231155, 633.40f, 395.50f, 226.62f, (byte) 13); // Pashid Siege Tower.
					FazeAttackTopGeneral();
				}
				addPoints(npc, player, 1880);
				sendMsg(1401940); // MSG TD Notice 06.
				despawnNpc(npc);
				break;
			// 4 Wave Begin
			case 231143: // Pashid Siege Tower.
			case 231152: // Pashid Siege Tower.
			case 231153: // Pashid Siege Tower.
			case 231154: // Pashid Siege Tower.
			case 231155: // Pashid Siege Tower.
				Wave04Begin++;
				if (Wave04Begin >= 1 && Wave04Begin <= 4) {
					sendMsg(1401821); // Destroy msg.
				}
				if (Wave04Begin == 5) { // 5 Wave Begin
//					sendMsg(1401819); // MSG Main Wave 05
//					super.spawnEventObject(231130, 744.22f, 293.07f, 233.69f, (byte) 42); // General Fly Fashid.
//					super.spawnEventObject(npcObjects, tasks, 231131, 712.75f, 289.28f, 249.28f, (byte) 0, 1000, "wave_top_right_300540000",
//							false); // Guard Fly Fashid.
//					super.spawnEventObject(npcObjects, tasks, 231131, 747.78f, 323.02f, 249.28f, (byte) 0, 1000, "wave_top_left_300540000",
//							false); // Guard Fly Fashid.
//					super.spawnEventObject(npcObjects, tasks, 231131, 652.98f, 354.29f, 241.59f, (byte) 0, 1000, "wave_top_right_300540000",
//							false); // Guard Fly Fashid.
//					super.spawnEventObject(npcObjects, tasks, 231131, 730.46f, 367.78f, 230.94f, (byte) 0, 1000, "wave_top_right_300540000",
//							false); // Guard Fly Fashid.
//					super.spawnEventObject(npcObjects, tasks, 231131, 686.74f, 357.67f, 243.48f, (byte) 0, 1000, "wave_top_right_300540000",
//							false); // Guard Fly Fashid.
					//TODO CUSTOM SPAWNS
					sendMsg(1401819); // MSG Main Wave 05
					super.spawnEventObject(231130, 744.22f, 293.07f, 233.69f, (byte) 42); // General Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 712.75f, 289.28f, 249.28f, (byte) 0, 1000, "wave_top_right_300540000",
							false); // Guard Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 747.78f, 323.02f, 249.28f, (byte) 0, 1000, "wave_top_left_300540000",
							false); // Guard Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 652.98f, 354.29f, 241.59f, (byte) 0, 1000, "wave_top_right_300540000",
							false); // Guard Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 730.46f, 367.78f, 230.94f, (byte) 0, 1000, "wave_top_right_300540000",
							false); // Guard Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 686.74f, 357.67f, 243.48f, (byte) 0, 1000, "wave_top_right_300540000",
							false); // Guard Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 583.33f, 338.67f, 225.48f, (byte) 0, 1000, "wave_top_right_300540000",
							false); // Guard Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 582.34f, 365.67f, 225.48f, (byte) 0, 1000, "wave_top_right_300540000",
							false); // Guard Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 601.44f, 447.67f, 222.48f, (byte) 0, 1000, "wave_top_right_300540000",
							false); // Guard Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 652.44f, 476.67f, 226.48f, (byte) 0, 1000, "wave_top_right_300540000",
							false); // Guard Fly Fashid.
					super.spawnEventObject(npcObjects, tasks, 231131, 645.44f, 463.67f, 225.48f, (byte) 0, 1000, "wave_top_right_300540000",
							false); // Guard Fly Fashid.
				}
				sendMsg(1401821);
				addPoints(npc, player, 334);
				despawnNpc(npc);
				break;
			case 284321: // Signal Tower 1.
			case 231148: // Signal Tower 2.
				sendMsg(1401821);
				despawnNpc(npc);
				addPoints(npc, player, 500);
				break;
			case 231130: // Boss Rank S.
				addPoints(npc, player, 24000);
				stopInstance();
				removeEffects(player);
//				super.spawnEventObject(701913, 744.22f, 293.07f, 233.69f, (byte) 42); // Chest Rank S.
				final int bastion_exit = spawnRace == Race.ASMODIANS ? 730872 : 730871;
				super.spawnEventObject(bastion_exit, 767.10693f, 264.60303f, 233.49748f, (byte) 43); // The Eternal Bastion Exit.
//				if (alliance != null) {
//					GloryPointsService.getInstance().increase(player, 100);
//				}
				despawnNpc(npc);
				break;
			case 209516: // Kill Commander Elyos
			case 209517: // Kill Commander Asmodians
				stopInstance(); // Fail Bastion
				instanceReward.addPoints((int) -100000);
				instanceReward.sendPacket();
				removeEffects(player);
				npc.getController().onDelete();
				super.spawnEventObject(this.spawnRace == Race.ASMODIANS ? 730872 : 730871, 767.10693f, 264.60303f, 233.49748f, (byte) 43); // The Eternal Bastion Exit.
				break;
			default:
				addPoints(npc, player, 5);
		}
		if (!isInstanceDestroyed && instanceReward.getInstanceScoreType().isStartProgress()) {
			instanceReward.addNpcKill();
		}
	}
	
    private void addPoints(Npc npc, Player player, int points) {
        if (!isInstanceDestroyed && instanceReward.getInstanceScoreType().isStartProgress()) {
            instanceReward.addPoints(points);
			sendSystemMsg(player, npc, points);
            instanceReward.sendPacket();
        }
    }
    
	protected void sendSystemMsg(Player player, Creature creature, int rewardPoints) {
		int nameId = creature.getObjectTemplate().getNameId();
		DescriptionId name = new DescriptionId(nameId * 2 + 1);
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400237, nameId == 0 ? creature.getName() : name, rewardPoints));
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch (npc.getNpcId()) {
		case 701625: // Eternal Bastion Turet Elyos.
		case 701620:
		case 701621:
			if (player.getInventory().decreaseByItemId(185000136, 1)) {
				SkillEngine.getInstance().getSkill(npc, 21065, 60, player).useNoAnimationSkill();
				despawnNpc(npc);
				// Spawn Pashid Assault Left
				int killedCount = specNpcKilled.incrementAndGet();
				if (killedCount == 1) {
					super.spawnEventObject(231160, 707.61f, 260.72f, 253.43f, (byte) 38); // Pashid Assault Pod.
					super.spawnEventObject(230744, 703.81f, 264.90f, 253.43f, (byte) 43); // Pashid Assault Commander.
					super.spawnEventObject(230745, 705.61f, 257.62f, 253.43f, (byte) 43); // Pashid Assault Commander 2.
					super.spawnEventObject(230746, 713.04f, 261.83f, 253.43f, (byte) 43); // Pashid Assault Commander 3.
				}
			}
			Npc bastionTuretL = getNpc(701625);
			World.getInstance().updatePosition(player, bastionTuretL.getX(), bastionTuretL.getY(), bastionTuretL.getZ(),
					(byte) bastionTuretL.getHeading());
			PacketSendUtility.broadcastPacketAndReceive(player, new SM_FORCED_MOVE(player, player));
			break;
		case 701922: // Eternal Bastion Turet Asmodians.

			if (player.getInventory().decreaseByItemId(185000136, 1)) {
				SkillEngine.getInstance().getSkill(npc, 21066, 60, player).useNoAnimationSkill();
				despawnNpc(npc);
				// Spawn Pashid Assault Left
				int killedCount = specNpcKilled.incrementAndGet();
				if (killedCount == 1) {
					super.spawnEventObject(231160, 707.61f, 260.72f, 253.43f, (byte) 38); // Pashid Assault Pod.
					super.spawnEventObject(230744, 703.81f, 264.90f, 253.43f, (byte) 43); // Pashid Assault Commander.
					super.spawnEventObject(230745, 705.61f, 257.62f, 253.43f, (byte) 43); // Pashid Assault Commander 2.
					super.spawnEventObject(230746, 713.04f, 261.83f, 253.43f, (byte) 43); // Pashid Assault Commander 3.
				}
			}
			Npc bastionTuretD = getNpc(701625);
			World.getInstance().updatePosition(player, bastionTuretD.getX(), bastionTuretD.getY(), bastionTuretD.getZ(),
					(byte) bastionTuretD.getHeading());
			PacketSendUtility.broadcastPacketAndReceive(player, new SM_FORCED_MOVE(player, player));
			break;
		case 831330: // Eternal Bastion Bomb.
			SkillEngine.getInstance().getSkill(npc, 21272, 60, player).useNoAnimationSkill();
			despawnNpc(npc);
			break;
		}
	}

	private void SpawnRace() {
		// Commander.
		final int comander = spawnRace == Race.ASMODIANS ? 209517 : 209516;
		super.spawnEventObject(comander, 751.4769f, 284.416f, 233.75148f, (byte) 44);
		// Guard.
		final int guard1 = spawnRace == Race.ASMODIANS ? 209556 : 209554;
		final int guard2 = spawnRace == Race.ASMODIANS ? 209556 : 209554;
		final int guard3 = spawnRace == Race.ASMODIANS ? 209556 : 209554;
		final int guard4 = spawnRace == Race.ASMODIANS ? 209556 : 209554;
		final int guard5 = spawnRace == Race.ASMODIANS ? 209557 : 209555;
		final int guard6 = spawnRace == Race.ASMODIANS ? 209557 : 209555;
		final int guard7 = spawnRace == Race.ASMODIANS ? 209557 : 209555;
		final int guard8 = spawnRace == Race.ASMODIANS ? 209557 : 209555;
		final int guard9 = spawnRace == Race.ASMODIANS ? 209557 : 209555;
		final int guard10 = spawnRace == Race.ASMODIANS ? 209557 : 209555;
		super.spawnEventObject(guard1, 719.28f, 417.82f, 231.04f, (byte) 41);
		super.spawnEventObject(guard2, 725.68f, 420.94f, 231.00f, (byte) 40);
		super.spawnEventObject(guard3, 598.93f, 331.60f, 226.14f, (byte) 85);
		super.spawnEventObject(guard4, 607.60f, 327.75f, 225.84f, (byte) 84);
		super.spawnEventObject(guard5, 714.31f, 425.46f, 230.23f, (byte) 40);
		super.spawnEventObject(guard6, 720.82f, 428.14f, 230.10f, (byte) 38);
		super.spawnEventObject(guard7, 608.80f, 351.30f, 225.08f, (byte) 35);
		super.spawnEventObject(guard8, 601.31f, 349.28f, 225.33f, (byte) 34);
		super.spawnEventObject(guard9, 689.28f, 342.57f, 228.67f, (byte) 103);
		super.spawnEventObject(guard10, 694.25f, 336.73f, 228.67f, (byte) 43);
		// Defence Weapon.
		final int defenceWeapon1 = spawnRace == Race.ASMODIANS ? 701610 : 701596;
		final int defenceWeapon2 = spawnRace == Race.ASMODIANS ? 701611 : 701597;
		final int defenceWeapon3 = spawnRace == Race.ASMODIANS ? 701612 : 701598;
		final int defenceWeapon4 = spawnRace == Race.ASMODIANS ? 701613 : 701599;
		final int defenceWeapon5 = spawnRace == Race.ASMODIANS ? 701614 : 701600;
		final int defenceWeapon6 = spawnRace == Race.ASMODIANS ? 701615 : 701601;
		final int defenceWeapon7 = spawnRace == Race.ASMODIANS ? 701616 : 701602;
		final int defenceWeapon8 = spawnRace == Race.ASMODIANS ? 701617 : 701603;
		final int defenceWeapon9 = spawnRace == Race.ASMODIANS ? 701618 : 701604;
		final int defenceWeapon10 = spawnRace == Race.ASMODIANS ? 701619 : 701605;
		final int defenceWeapon11 = spawnRace == Race.ASMODIANS ? 701620 : 701606;
		final int defenceWeapon12 = spawnRace == Race.ASMODIANS ? 701621 : 701607;
		final int defenceWeapon13 = spawnRace == Race.ASMODIANS ? 701922 : 701625;
		super.spawnEventObject(defenceWeapon1, 617.95416f, 248.32031f, 235.74449f, (byte) 63);
		super.spawnEventObject(defenceWeapon2, 613.11914f, 275.30057f, 235.74294f, (byte) 64);
		super.spawnEventObject(defenceWeapon3, 616.4774f, 313.85846f, 235.74289f, (byte) 52);
		super.spawnEventObject(defenceWeapon4, 625.97675f, 339.55414f, 235.7432f, (byte) 54);
		super.spawnEventObject(defenceWeapon5, 651.3247f, 373.3068f, 238.60867f, (byte) 44);
		super.spawnEventObject(defenceWeapon6, 678.08124f, 396.04736f, 238.63474f, (byte) 43);
		super.spawnEventObject(defenceWeapon7, 710.27765f, 409.9322f, 241.02042f, (byte) 31);
		super.spawnEventObject(defenceWeapon8, 737.3579f, 413.3636f, 241.02278f, (byte) 33);
		super.spawnEventObject(defenceWeapon9, 772.7887f, 410.0723f, 241.02089f, (byte) 6);
		super.spawnEventObject(defenceWeapon10, 798.2277f, 400.5876f, 241.02304f, (byte) 38);
		super.spawnEventObject(defenceWeapon11, 709.54443f, 313.67133f, 254.21622f, (byte) 103);
		super.spawnEventObject(defenceWeapon12, 726.6982f, 328.01038f, 254.21628f, (byte) 103);
		super.spawnEventObject(defenceWeapon13, 640.8445f, 412.9476f, 243.93938f, (byte) 103);
	}

	private void spawnBox() {
		int box = 831328; // Склад припасов балауров
		super.spawnEventObject(box, 455.71304f, 271.08563f, 246.5442f, (byte) 0, 317);
		super.spawnEventObject(box, 389.22247f, 265.75354f, 253.39273f, (byte) 0, 320);
		super.spawnEventObject(box, 588.04663f, 523.84888f, 217.875f, (byte) 0, 314);
		super.spawnEventObject(box, 571.14288f, 517.66675f, 217.81728f, (byte) 0, 313);
		super.spawnEventObject(box, 453.35376f, 255.72504f, 246.5153f, (byte) 0, 318);
		super.spawnEventObject(box, 745.52191f, 329.8374f, 233.81584f, (byte) 0, 330);
		super.spawnEventObject(box, 567.14142f, 500.12311f, 218f, (byte) 0, 315);
		super.spawnEventObject(box, 405.97604f, 278.76361f, 253.55457f, (byte) 0, 322);
		super.spawnEventObject(box, 595.56219f, 505.34341f, 217.76253f, (byte) 0, 312);
		super.spawnEventObject(box, 748.98627f, 331.62048f, 233.79378f, (byte) 0, 331);
		super.spawnEventObject(box, 533.66534f, 693.07813f, 205.95287f, (byte) 0, 340);
		super.spawnEventObject(box, 390.32428f, 281.3739f, 253.40335f, (byte) 0, 321);
		super.spawnEventObject(box, 430.66324f, 269.84143f, 246.41978f, (byte) 0, 319);
		super.spawnEventObject(box, 242.12572f, 758.31036f, 201.50157f, (byte) 0, 324);
		super.spawnEventObject(box, 577.11255f, 486.39487f, 217.70107f, (byte) 0, 316);
		super.spawnEventObject(box, 606.84326f, 490.78638f, 217.82655f, (byte) 0, 168);
		super.spawnEventObject(box, 243.69191f, 761.59729f, 201.33101f, (byte) 0, 323);
		super.spawnEventObject(box, 540.8808f, 683.80621f, 205.51071f, (byte) 0, 335);
		super.spawnEventObject(box, 555.2854f, 692.96661f, 205.7341f, (byte) 0, 338);
		super.spawnEventObject(box, 272.9263f, 732.62634f, 205.47568f, (byte) 0, 325);
		// Ящик с ядрами для пушки балауров
		super.spawnEventObject(831329, 680.60107f, 736.97571f, 179.61253f, (byte) 0, 337);
		super.spawnEventObject(831329, 402.74118f, 561.36957f, 215.70866f, (byte) 0, 336);
		// Взрывчатка для осадного орудия
		super.spawnEventObject(831330, 680.12537f, 291.8118f, 225.66817f, (byte) 0, 366);
		super.spawnEventObject(831330, 787.6167f, 362.5517f, 230.88277f, (byte) 0, 363);
		super.spawnEventObject(831330, 688.16638f, 348.48398f, 228.6636f, (byte) 0, 364);
		super.spawnEventObject(831330, 747.26013f, 352.09f, 230.88277f, (byte) 0, 365);
	}

	private void cancelTimerDespawn() {
		// Wawe 1
		despawnNpc(getNpc(231169));
		despawnNpc(getNpc(231168));
		despawnNpc(getNpc(231170));
		// Wawe 2
		despawnNpc(getNpc(231171));
		despawnNpc(getNpc(231172));
		despawnNpc(getNpc(231173));
		// Wawe 3
		despawnNpc(getNpc(231175));
		despawnNpc(getNpc(231174));
		despawnNpc(getNpc(231176));
		// Wawe 4
		despawnNpc(getNpc(231143));
		despawnNpc(getNpc(231152));
		despawnNpc(getNpc(231153));
		despawnNpc(getNpc(231154));
		despawnNpc(getNpc(231155));
		// Wawe 5
		despawnNpc(getNpc(231130));
	}

	private void startAssaultPodTimer() {

		tasks.add(ThreadPoolManager.getInstance().schedule(() -> {
			sendMsg(1401815); // MSG Main Wave 01
			FazeAttackGroundGeneral();
			super.spawnEventObject(231140, 745.09f, 302.52f, 233.75f, (byte) 88); // Pashid Assault Pod.
			super.spawnEventObject(231141, 735.23f, 293.94f, 233.75f, (byte) 118); // Pashid Assault Drill.
		}, 5000));

		tasks.add(ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			int rnd = Rnd.get(1, 5);
			switch (rnd) {
			case 1:
				super.spawnEventObject(231156, 771.80f, 358.20f, 230.96f, (byte) 27); // Pashid Assault Pod.
				super.spawnEventObject(231163, 755.40f, 363.19f, 230.96f, (byte) 43); // Pashid Assault Drill.
				TimerDespawn(98000);
				break;
			case 2:
				super.spawnEventObject(231157, 729.01f, 358.72f, 230.94f, (byte) 31); // Pashid Assault Pod.
				super.spawnEventObject(231164, 735.94f, 372.56f, 230.94f, (byte) 73); // Pashid Assault Drill.
				TimerDespawn(98000);
				break;
			case 3:
				super.spawnEventObject(231158, 677.17f, 313.80f, 225.69f, (byte) 56); // Pashid Assault Pod.
				super.spawnEventObject(231165, 673.63f, 302.47f, 225.69f, (byte) 57); // Pashid Assault Drill.
				TimerDespawn(98000);
				break;
			case 4:
				super.spawnEventObject(231159, 659.70f, 257.36f, 225.69f, (byte) 3); // Pashid Assault Pod.
				super.spawnEventObject(231166, 653.85f, 266.61f, 225.69f, (byte) 118); // Pashid Assault Drill.
				TimerDespawn(98000);
				break;
			case 5:
				super.spawnEventObject(231160, 764.36f, 392.54f, 243.35f, (byte) 22); // Pashid Assault Pod.
				super.spawnEventObject(231167, 630.05f, 305.34f, 238.07f, (byte) 22); // Pashid Assault Drill.
				TimerDespawn(98000);
				break;
			}
		}, 30000, 100000));
	}

	private void startAssaultBombTimer() {
		tasks.add(ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			super.spawnEventObject(npcObjects, tasks, 231142, 603.76f, 169.68f, 216.06f, (byte) 77, 1000, "bomber1_300540000", false);
			super.spawnEventObject(npcObjects, tasks, 231142, 798.99f, 473.36f, 225.47f, (byte) 77, 1200, "bomber2_300540000", false);
			super.spawnEventObject(npcObjects, tasks, 231142, 603.76f, 169.68f, 216.06f, (byte) 77, 1300, "bomber1_300540000", false);
			super.spawnEventObject(npcObjects, tasks, 231142, 798.99f, 473.36f, 225.47f, (byte) 77, 1400, "bomber2_300540000", false);
			super.spawnEventObject(npcObjects, tasks, 231142, 603.76f, 169.68f, 216.06f, (byte) 77, 1500, "bomber1_300540000", false);
		}, 50000, 200000));
	}

	private void FazeAttackGroundGeneral() {
		tasks.add(ThreadPoolManager.getInstance().scheduleAtFixedRate(new Runnable() {

			@Override
			public void run() {
				if (waveFazeGround == 1) {
					FazeAttackGround();
					waveFazeGround++;
				} else if (waveFazeGround == 2) {
					FazeAttackGround();
					waveFazeGround++;
				} else if (waveFazeGround == 3) {
					FazeAttackGround();
					waveFazeGround++;
				} else if (waveFazeGround == 4) {
					FazeAttackGround();
					waveFazeGround++;
				} else if (waveFazeGround == 5) {
					FazeAttackGround();
					waveFazeGround++;
				}
			}
		}, 1000, 400000));
	}

	private void FazeAttackGround() {
		int rnd = Rnd.get(3);
		switch (rnd) {
		case 0:
			// Right
			super.spawnEventObject(npcObjects, tasks, 231110, 607.2183f, 388.86932f, 223.42934f, (byte) 0, 1000,
					"wave_right_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231111, 610.22815f, 388.78226f, 223.50f, (byte) 0, 1000,
					"wave_right_1_left_1_300540000", true);
			// Left
			super.spawnEventObject(npcObjects, tasks, 231114, 681.314f, 446.41806f, 226.63812f, (byte) 0, 1000,
					"wave_left_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231115, 683.77936f, 449.38123f, 226.6361f, (byte) 0, 1000,
					"wave_left_1_left_1_300540000", true);
			// Right
			super.spawnEventObject(npcObjects, tasks, 231113, 607.2183f, 388.86932f, 223.42934f, (byte) 0, 30000,
					"wave_right_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231112, 610.22815f, 388.78226f, 223.50f, (byte) 0, 30000,
					"wave_right_1_left_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231111, 606.91425f, 392.42828f, 223.59464f, (byte) 0, 30000,
					"wave_right_1_right_2_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231110, 610.32385f, 392.4692f, 223.50f, (byte) 0, 30000,
					"wave_right_1_left_2_300540000", true);
			// Left
			super.spawnEventObject(npcObjects, tasks, 231117, 681.314f, 446.41806f, 226.63812f, (byte) 0, 30000,
					"wave_left_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231115, 683.77936f, 449.38123f, 226.6361f, (byte) 0, 30000,
					"wave_left_1_left_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231116, 677.8169f, 448.2713f, 226.08516f, (byte) 0, 30000,
					"wave_left_1_right_2_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231114, 679.56647f, 451.64465f, 225.96802f, (byte) 0, 30000,
					"wave_left_1_left_2_300540000", true);
			// Right
			super.spawnEventObject(npcObjects, tasks, 231110, 607.2183f, 388.86932f, 223.42934f, (byte) 0, 60000,
					"wave_right_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231111, 610.22815f, 388.78226f, 223.50f, (byte) 0, 60000,
					"wave_right_1_left_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231112, 606.91425f, 392.42828f, 223.59464f, (byte) 0, 60000,
					"wave_right_1_right_2_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231113, 610.32385f, 392.4692f, 223.50f, (byte) 0, 60000,
					"wave_right_1_left_2_300540000", true);
			// Left
			super.spawnEventObject(npcObjects, tasks, 231114, 681.314f, 446.41806f, 226.63812f, (byte) 0, 60000,
					"wave_left_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231115, 683.77936f, 449.38123f, 226.6361f, (byte) 0, 60000,
					"wave_left_1_left_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231116, 677.8169f, 448.2713f, 226.08516f, (byte) 0, 60000,
					"wave_left_1_right_2_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231117, 679.56647f, 451.64465f, 225.96802f, (byte) 0, 60000,
					"wave_left_1_left_2_300540000", true);
			break;
		case 1:
			// Right
			super.spawnEventObject(npcObjects, tasks, 231110, 607.2183f, 388.86932f, 223.42934f, (byte) 0, 1000,
					"wave_right_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231111, 610.22815f, 388.78226f, 223.50f, (byte) 0, 1000,
					"wave_right_1_left_1_300540000", true);
			// Left
			super.spawnEventObject(npcObjects, tasks, 231114, 681.314f, 446.41806f, 226.63812f, (byte) 0, 1000,
					"wave_left_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231115, 683.77936f, 449.38123f, 226.6361f, (byte) 0, 1000,
					"wave_left_1_left_1_300540000", true);
			// Right
			super.spawnEventObject(npcObjects, tasks, 231113, 607.2183f, 388.86932f, 223.42934f, (byte) 0, 30000,
					"wave_right_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231112, 610.22815f, 388.78226f, 223.50f, (byte) 0, 30000,
					"wave_right_1_left_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231111, 606.91425f, 392.42828f, 223.59464f, (byte) 0, 30000,
					"wave_right_1_right_2_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231110, 610.32385f, 392.4692f, 223.50f, (byte) 0, 30000,
					"wave_right_1_left_2_300540000", true);
			// Left
			super.spawnEventObject(npcObjects, tasks, 231117, 681.314f, 446.41806f, 226.63812f, (byte) 0, 30000,
					"wave_left_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231115, 683.77936f, 449.38123f, 226.6361f, (byte) 0, 30000,
					"wave_left_1_left_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231116, 677.8169f, 448.2713f, 226.08516f, (byte) 0, 30000,
					"wave_left_1_right_2_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231114, 679.56647f, 451.64465f, 225.96802f, (byte) 0, 30000,
					"wave_left_1_left_2_300540000", true);
			// Right
			super.spawnEventObject(npcObjects, tasks, 231110, 607.2183f, 388.86932f, 223.42934f, (byte) 0, 60000,
					"wave_right_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231111, 610.22815f, 388.78226f, 223.50f, (byte) 0, 60000,
					"wave_right_1_left_1_300540000", true);
			// Left
			super.spawnEventObject(npcObjects, tasks, 231114, 681.314f, 446.41806f, 226.63812f, (byte) 0, 60000,
					"wave_left_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231115, 683.77936f, 449.38123f, 226.6361f, (byte) 0, 60000,
					"wave_left_1_left_1_300540000", true);
			break;
		case 2:
			// Right
			super.spawnEventObject(npcObjects, tasks, 231110, 607.2183f, 388.86932f, 223.42934f, (byte) 0, 1000,
					"wave_right_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231111, 610.22815f, 388.78226f, 223.50f, (byte) 0, 1000,
					"wave_right_1_left_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231112, 606.91425f, 392.42828f, 223.59464f, (byte) 0, 1000,
					"wave_right_1_right_2_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231113, 610.32385f, 392.4692f, 223.50f, (byte) 0, 1000,
					"wave_right_1_left_2_300540000", true);
			// Left
			super.spawnEventObject(npcObjects, tasks, 231114, 681.314f, 446.41806f, 226.63812f, (byte) 0, 1000,
					"wave_left_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231115, 683.77936f, 449.38123f, 226.6361f, (byte) 0, 1000,
					"wave_left_1_left_1_300540000", true);
			// Right
			super.spawnEventObject(npcObjects, tasks, 231113, 607.2183f, 388.86932f, 223.42934f, (byte) 0, 30000,
					"wave_right_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231112, 610.22815f, 388.78226f, 223.50f, (byte) 0, 30000,
					"wave_right_1_left_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231111, 606.91425f, 392.42828f, 223.59464f, (byte) 0, 30000,
					"wave_right_1_right_2_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231110, 610.32385f, 392.4692f, 223.50f, (byte) 0, 30000,
					"wave_right_1_left_2_300540000", true);
			// Left
			super.spawnEventObject(npcObjects, tasks, 231117, 681.314f, 446.41806f, 226.63812f, (byte) 0, 30000,
					"wave_left_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231115, 683.77936f, 449.38123f, 226.6361f, (byte) 0, 30000,
					"wave_left_1_left_1_300540000", true);
			// Right
			super.spawnEventObject(npcObjects, tasks, 231110, 607.2183f, 388.86932f, 223.42934f, (byte) 0, 60000,
					"wave_right_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231111, 610.22815f, 388.78226f, 223.50f, (byte) 0, 60000,
					"wave_right_1_left_1_300540000", true);
			// Left
			super.spawnEventObject(npcObjects, tasks, 231114, 681.314f, 446.41806f, 226.63812f, (byte) 0, 60000,
					"wave_left_1_right_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231115, 683.77936f, 449.38123f, 226.6361f, (byte) 0, 60000,
					"wave_left_1_left_1_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231116, 677.8169f, 448.2713f, 226.08516f, (byte) 0, 60000,
					"wave_left_1_right_2_300540000", true);
			super.spawnEventObject(npcObjects, tasks, 231117, 679.56647f, 451.64465f, 225.96802f, (byte) 0, 60000,
					"wave_left_1_left_2_300540000", true);
			break;
		}
	}

	private void FazeAttackTopGeneral() {
		tasks.add(ThreadPoolManager.getInstance().scheduleAtFixedRate(new Runnable() {

			@Override
			public void run() {
				if (waveFazeTop == 1) {
					FazeAttackTop();
					waveFazeTop++;
				} else if (waveFazeTop == 2) {
					FazeAttackTop();
					waveFazeTop++;
				} else if (waveFazeTop == 3) {
					FazeAttackTop();
					waveFazeTop++;
				} else if (waveFazeTop == 4) {
					FazeAttackTop();
					waveFazeTop++;
				} else if (waveFazeTop == 5) {
					FazeAttackTop();
					waveFazeTop++;
				}
			}
		}, 1000, 600000));
	}

	private void FazeAttackTop() {
		// Top
		super.spawnEventObject(npcObjects, tasks, 231110, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 1000, "wave_top_center_300540000",
				true);
		super.spawnEventObject(npcObjects, tasks, 231110, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 5000, "wave_top_center_300540000",
				true);
		super.spawnEventObject(npcObjects, tasks, 231111, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 30000, "wave_top_center_300540000",
				true);
		super.spawnEventObject(npcObjects, tasks, 231111, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 60000, "wave_top_center_300540000",
				true);
		super.spawnEventObject(npcObjects, tasks, 231112, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 85000, "wave_top_center_300540000",
				true);
		super.spawnEventObject(npcObjects, tasks, 231112, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 90000, "wave_top_center_300540000",
				true);
		super.spawnEventObject(npcObjects, tasks, 231113, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 120000, "wave_top_center_300540000",
				true);
		super.spawnEventObject(npcObjects, tasks, 231113, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 165000, "wave_top_center_300540000",
				true);
		super.spawnEventObject(npcObjects, tasks, 231114, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 190000, "wave_top_center_300540000",
				true);
		super.spawnEventObject(npcObjects, tasks, 231114, 648.67865f, 451.64465f, 225.96802f, (byte) 0, 230000, "wave_top_center_300540000",
				true);
	}

	private void TimerDespawn(final int time) {
		ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				if (time == 98000) {
					// Pashid Pod and Drill
					despawnNpc(getNpc(231156));
					despawnNpc(getNpc(231163));
					despawnNpc(getNpc(231157));
					despawnNpc(getNpc(231164));
					despawnNpc(getNpc(231158));
					despawnNpc(getNpc(231165));
					despawnNpc(getNpc(231159));
					despawnNpc(getNpc(231166));
					despawnNpc(getNpc(231160));
					despawnNpc(getNpc(231167));
					// Pashid Guards
					despawnNpcs(instance.getNpcs(231105));
					despawnNpcs(instance.getNpcs(231106));
					despawnNpcs(instance.getNpcs(231107));
					despawnNpcs(instance.getNpcs(231108));
				}
			}
		}, time);
	}



	private int checkRank(int totalPoints) {
		if (totalPoints > 90000) { // Rank S.
			rank = 1;
		} else if (totalPoints > 82000) { // Rank A.
			rank = 2;
//			super.spawnEventObject(701914, 748.9873f, 287.39468f, 233.7552f, (byte) 103); // Chest Rank A.
			super.spawnEventObject(730871, 767.10693f, 264.60303f, 233.49748f, (byte) 43); // The Eternal Bastion Exit.
			cancelTimerDespawn();
		} else if (totalPoints > 60000) { // Rank B.
			rank = 3;
//			super.spawnEventObject(701915, 748.9873f, 287.39468f, 233.7552f, (byte) 103); // Chest Rank B.
			super.spawnEventObject(730871, 767.10693f, 264.60303f, 233.49748f, (byte) 43); // The Eternal Bastion Exit.
			cancelTimerDespawn();
		} else if (totalPoints > 30000) { // Rank C.
			rank = 4;
//			super.spawnEventObject(701916, 748.9873f, 287.39468f, 233.7552f, (byte) 103); // Chest Rank C.
			super.spawnEventObject(730871, 767.10693f, 264.60303f, 233.49748f, (byte) 43); // The Eternal Bastion Exit.
			cancelTimerDespawn();
		} else if (totalPoints > 5000) { // Rank D.
			rank = 5;
//			super.spawnEventObject(701917, 748.9873f, 287.39468f, 233.7552f, (byte) 103); // Chest Rank D.
			super.spawnEventObject(730871, 767.10693f, 264.60303f, 233.49748f, (byte) 43); // The Eternal Bastion Exit.
			cancelTimerDespawn();
		} else { // Rank F.
			super.spawnEventObject(730871, 767.10693f, 264.60303f, 233.49748f, (byte) 43); // The Eternal Bastion Exit.
			cancelTimerDespawn();
			rank = 6;
		}
		return rank;
	}

	protected void stopInstance() {
		stopTask(tasks);
		cancelTimerDespawn();
		instanceReward.setRank(checkRank(instanceReward.getPoints()));
		instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		doReward();
		instanceReward.sendPacket();
		despawnNpcsFinish();
		for (Player player : instance.getPlayersInside()) {
			TeleportService2.teleportFromEvent(player);
		}
		EventService.getInstance().destroyInstance(instance);
	}

	public void doReward() {
		for (Player player : instance.getPlayersInside()) {
			switch (rank) {
				case 1: // S
//					instanceReward.setBasicAP((int) 35000);
//					instanceReward.setFirstReward((int) 4);
//					instanceReward.setSecondReward((int) 1);
//					instanceReward.setThirdReward((int) 1);
					ItemService.addItem(player, 186000190, 700);
					ItemService.addItem(player, 186000175, 70);
					ItemService.addItem(player, 186000325, 700);
					break;
				case 2: // A
//					instanceReward.setBasicAP((int) 25000);
//					instanceReward.setFirstReward((int) 2);
//					instanceReward.setSecondReward((int) 1);
//					instanceReward.setThirdReward((int) 1);
					ItemService.addItem(player, 186000190, 350);
					ItemService.addItem(player, 186000175, 35);
					ItemService.addItem(player, 186000325, 350);
					break;
				case 3: // B
//					instanceReward.setBasicAP((int) 15000);
//					instanceReward.setFirstReward((int) 1);
//					instanceReward.setSecondReward((int) 1);
//					instanceReward.setThirdReward((int) 1);
					ItemService.addItem(player, 186000190, 175);
					ItemService.addItem(player, 186000175, 17);
					ItemService.addItem(player, 186000325, 175);
					break;
				case 4: // C
//					instanceReward.setBasicAP((int) 11000);
//					instanceReward.setThirdReward((int) 1);
					ItemService.addItem(player, 186000190, 100);
					ItemService.addItem(player, 186000175, 10);
					ItemService.addItem(player, 186000325, 100);
					break;
				case 5: // D
//					instanceReward.setBasicAP((int) 7000);
					ItemService.addItem(player, 186000190, 50);
					ItemService.addItem(player, 186000175, 5);
					ItemService.addItem(player, 186000325, 50);
					break;
				case 6: // F
					ItemService.addItem(player, 186000190, 1);
					ItemService.addItem(player, 186000175, 1);
					ItemService.addItem(player, 186000325, 1);
					break;
			}
			AbyssPointsService.getInstance().increase(player, instanceReward.getBasicAP());
			if (instanceReward.getFirstReward() != 0)
				ItemService.addItem(player, 186000242, instanceReward.getFirstReward());
			if (instanceReward.getSecondReward() != 0)
				ItemService.addItem(player, rank == 1 ? 188052596 : (rank == 2 ? 188052594 : 188052595),
						instanceReward.getSecondReward());
			if (instanceReward.getThirdReward() != 0)
				ItemService.addItem(player, rank == 1 ? 188052594 : (rank == 2 ? 188052597 : 188052598),
						instanceReward.getThirdReward());
		}
	}

	public InstanceReward<?> getInstanceReward() {
		return instanceReward;
	}

	@Override
	public void onEnterEvent(final Player player) {
		super.onEnterEvent(player);
		if (!containPlayer(player.getObjectId())) {
			instanceReward.regPlayerReward(player);
		}
		instanceReward.sendPacket();
		super.applyRoot(player);
		if (this.spawnRace == null) {
			this.spawnRace = player.getRace();
		}
	}

	protected void startInstanceTask() {
		instanceReward.setInstanceStartTime();
		ThreadPoolManager.getInstance().schedule(() -> {
			instanceReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
			instanceReward.sendPacket();
			super.openAllDoors();
			for (Player player : instance.getPlayersInside()) {
				super.cancelRoot(player);
			}
			SpawnRace();
			spawnBox();
			startAssaultPodTimer();
			tasks.add(ThreadPoolManager.getInstance().schedule(() -> {
				stopInstance();
			}, 30 * 60 * 1000));
		}, 3 * 60 * 1000);
	}

	@Override
	public void onEventCreate(WorldMapInstance instance) {
		super.onEventCreate(instance);
		instanceReward = new EternalBastionReward(mapId, instanceId, instance);
		instanceReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		startInstanceTask();
		int rnd = Rnd.get(1, 2);
		switch (rnd) {
		case 1:
			super.spawnEventObject(230746, 552.5082f, 414.074f, 222.75688f, (byte) 17); // Pashid Assault Tribuni Sentry.
			super.spawnEventObject(231177, 820.55133f, 606.02814f, 239.70607f, (byte) 20); // Deathbringer Tariksha.
			break;
		case 2:
			super.spawnEventObject(231177, 552.5082f, 414.074f, 222.75688f, (byte) 17); // Deathbringer Tariksha.
			super.spawnEventObject(230746, 820.55133f, 606.02814f, 239.70607f, (byte) 20); // Pashid Assault Tribuni Sentry.
			break;
		}
	}
	
	@Override
	public void onLeaveEvent(Player player) {
		super.onLeaveEvent(player);
		super.cancelRoot(player);
		removeEffects(player);
	}

	@Override
	public void onEventDestroy() {
		instanceReward.clear();
		stopTask(tasks);
		despawnList(npcObjects);
		super.onEventDestroy();
	}
	
	public void despawnNpcsFinish() {
		// Eternal Bastion Pod's and Drill's
		despawnNpcs(instance.getNpcs(231156));
		despawnNpcs(instance.getNpcs(231157));
		despawnNpcs(instance.getNpcs(231158));
		despawnNpcs(instance.getNpcs(231159));
		despawnNpcs(instance.getNpcs(231160));
		despawnNpcs(instance.getNpcs(231164));
		despawnNpcs(instance.getNpcs(231165));
		despawnNpcs(instance.getNpcs(231166));
		despawnNpcs(instance.getNpcs(231167));
		// Eternal Bastion Faze attack
		despawnNpcs(instance.getNpcs(231110));
		despawnNpcs(instance.getNpcs(231111));
		despawnNpcs(instance.getNpcs(231112));
		despawnNpcs(instance.getNpcs(231113));
		despawnNpcs(instance.getNpcs(231114));
		despawnNpcs(instance.getNpcs(231115));
		despawnNpcs(instance.getNpcs(231116));
		despawnNpcs(instance.getNpcs(231117));
		despawnNpcs(instance.getNpcs(231142));
	}
	
	public void removeEffects(Player player) {
		PlayerEffectController effectController = player.getEffectController();
		// Eternal Bastion
		effectController.removeEffect(21065);
		effectController.removeEffect(21066);
		effectController.removeEffect(21138);
		effectController.removeEffect(21139);
		effectController.removeEffect(21141);
	}

	@Override
	public boolean onDie(final Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0, player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
		return true;
	}
	
	@Override
	public boolean onRevive(Player player, int skillId) {
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
 		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
 		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
 		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		TeleportService2.teleportTo(player, eventTemplate.getWorldId(), instance.getInstanceId(), 449.48654f, 448.7496f, 270.74738f, player.getHeading());
		player.getKnownList().doUpdate();
		return true;
	}
	
	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		if(skill.getSkillTemplate().hasReturnEffect() || skill.getSkillTemplate().hasSummonGroupGate()
			||	skill.getSkillTemplate().hasEscape()) {
			return false;
		}
		return true;
	}
}
