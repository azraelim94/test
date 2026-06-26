/*
 * Wind box
 */
package org.lightning.digital.game.handlers.ai;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Dision
 */
@AIName("wind_box")
public class WindBoxAI2 extends GeneralNpcAI2 {

	private boolean isDie = false;
	private boolean isTry = false;

	@Override
	protected void handleCreatureSee(Creature creature) {
		checkDistance(creature);
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		checkDistance(creature);
	}

	private void checkDistance(Creature creature) {
		if (creature instanceof Player) {
			Player player = (Player) creature;
			if (MathUtil.getDistance(getOwner(), player) < distance(getOwner().getNpcId()) && !isTry)
				boxRange(player);
		}
	}

	@SuppressWarnings("unused")
	private void boxRange(Player player) {
		int skillId = 0;
		Race race = Race.PC_ALL;
		int delayDie = 2000;
		int delayTry = 9000;
		int msgType = 0;
		Creature useObject = getOwner();
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		
		switch (getOwner().getNpcId()) {
			case 206442: // Fly ring all 
				isTry = true;
				skillId = 260;
				delayTry = 2000;
				break;
			case 206443: // Fly ring q L
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "ELTNEN_FORTRESS_210020000_1");
				onPassFlyRing(player, "ERACUS_TEMPLE_210020000_1");
				break;
			case 206444: // Fly ring q L
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "ELTNEN_FORTRESS_210020000_2");
				onPassFlyRing(player, "ERACUS_TEMPLE_210020000_2");
				break;
			case 206445: // Fly ring q L
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "ELTNEN_FORTRESS_210020000_3");
				onPassFlyRing(player, "ERACUS_TEMPLE_210020000_3");
				break;
			case 206446: // Fly ring q L
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "ELTNEN_FORTRESS_210020000_4");
				onPassFlyRing(player, "ERACUS_TEMPLE_210020000_4");
				break;
			case 206447: // Fly ring q L
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "ELTNEN_FORTRESS_210020000_5");
				onPassFlyRing(player, "ERACUS_TEMPLE_210020000_5");
				break;
			case 206448: // Fly ring q L
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "ELTNEN_FORTRESS_210020000_6");
				onPassFlyRing(player, "ERACUS_TEMPLE_210020000_6");
				break;
			case 206449: // Fly ring q D
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "MORHEIM_ICE_FORTRESS_220020000_1");
				break;
			case 206450: // Fly ring q D
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "MORHEIM_ICE_FORTRESS_220020000_2");
				break;
			case 206451: // Fly ring q D
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "MORHEIM_ICE_FORTRESS_220020000_3");
				break;
			case 206452: // Fly ring q D
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "MORHEIM_ICE_FORTRESS_220020000_4");
				break;
			case 206453: // Fly ring q D
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "MORHEIM_ICE_FORTRESS_220020000_5");
				break;
			case 206454: // Fly ring q D
				isTry = true;
				skillId = 1856;
				delayTry = 1000;
				onPassFlyRing(player, "MORHEIM_ICE_FORTRESS_220020000_6");
				break;
//			case 206455: // Fly ring pvp arena
//				isTry = true;
//				isDie = true;
//				skillId = 260;
//				delayTry = 2000;
//				ChaosTrainingGroundsInstance chaos = (ChaosTrainingGroundsInstance) instance.getInstanceHandler();
//				if (chaos != null)
//					chaos.checkRing(getOwner(), player);			
//				break;				
//			case 206456: // Fly ring harmony arena
//				isTry = true;
//				isDie = true;
//				skillId = 260;
//				delayTry = 2000;
//				HaramoniousTrainingCenterInstance harmony = (HaramoniousTrainingCenterInstance) instance.getInstanceHandler();
//				if (harmony != null)
//					harmony.checkRing(getOwner(), player);
//				
//				CohesionTrainingCenterInstance cohesion = (CohesionTrainingCenterInstance) instance.getInstanceHandler();
//				if (cohesion != null)
//					cohesion.checkRing(getOwner(), player);
//				break;
				// Curing object 8751
			case 205345: // Siege buff
				skillId = 240;
				break;
			case 205354: // Siege Shield new
				skillId = 21306;
				break;
			case 205346: // Instance buff
				skillId = 241;
				break;
			case 205353: // Instance buff new
				skillId = 389;
				break;
			case 205352: // Material_IDArena_pvp_ProcMustDie
			case 243952: // idf6_lf1_anuhart_fireattack_noshow_before
				skillId = 8758;
				break;
			case 283082: // IDTiamat Earth quake
				skillId = 20718;
				isTry = true;
				isDie = true;
				delayDie = 9000;
				break;
			case 283051: // IDTiamat Electrocute
				skillId = 20757;
				isTry = true;
				isDie = true;
				delayDie = 10000;
				break;
			case 283218: // IDTiamat Sinking sand
			case 283219:
			case 283083:
			case 283084:
				skillId = 20721;
				isTry = true;
				isDie = true;
				delayDie = 3000;
				break;
			case 283085: // IDTiamat_Kumbanda_Avatar
				skillId = 20725;
				isTry = true;
				break;
			case 283223: // IDTiamat Slowed time
			case 283088:
				skillId = 20728;
				isTry = true;
				isDie = true;
				delayDie = 20000;
				break;
			case 283086: // IDTiamat Time accelerator
				skillId = 20727;
				isTry = true;
				isDie = true;
				delayDie = 20000;
				break;
			case 283045: // IDTiamat Fire storm
				skillId = 20759;
				isTry = true;
				isDie = true;
				delayDie = 10000;
				break;
			case 283102: // IDTiamat Fire crown
				skillId = 20753;
				isTry = true;
				break;
			case 283117: // IDTiamat altar 1
				skillId = 20970;
				isTry = true;
				break;
			case 283119: // IDTiamat altar 2
				skillId = 20971;
				isTry = true;
				break;
			case 283121: // IDTiamat altar 3
				skillId = 20972;
				isTry = true;
				break;
			case 205347: // Ide debuff L 1
				skillId = 8812;
				race = Race.ASMODIANS;
				break;
			case 205348: // Ide debuff L 2
				skillId = 8813;
				race = Race.ASMODIANS;
				break;
			case 205349: // Ide debuff D 1
				skillId = 8812;
				race = Race.ELYOS;
				break;
			case 205350: // Ide debuff D 2
				skillId = 8813;
				race = Race.ELYOS;
				break;
			case 284859: // IDF5_U3_Boss_Sum_01
			case 284860: // IDF5_U3_Boss_Sum_02
				isTry = true;
				isDie = true;
				skillId = 21275;
				break;
			case 284861: // IDF5_U3_Boss_Sum_03
				isTry = true;
				skillId = 21535;
				break; 
			case 205351: // Ide debuff Dr
			case 207128: // IDSeal kill 1
			case 207129: // IDSeal kill 2
				skillId = 8814;
				break;
			case 297534: // L LDF5_Fortress_Healer_Heal_1
				skillId = 21769;
				race = Race.ELYOS;
				break;
			case 297535: // L LDF5_Fortress_Healer_Heal_2
				skillId = 21770;
				race = Race.ELYOS;
				break;
			case 297536: // L LDF5_Fortress_Healer_Heal_3
				skillId = 21771;
				race = Race.ELYOS;
				break;
			case 297537: // D LDF5_Fortress_Healer_Heal_1
				skillId = 21769;
				race = Race.ASMODIANS;
				break;
			case 297538: // D LDF5_Fortress_Healer_Heal_2
				skillId = 21770;
				race = Race.ASMODIANS;
				break;
			case 297539: // D LDF5_Fortress_Healer_Heal_3
				skillId = 21771;
				race = Race.ASMODIANS;
				break;
			case 231104: // ID Runewep Ide pool
				skillId = 18579;
				isTry = true;
				break;
			case 205355: // Ide water Runatorium
				skillId = 8853;
				isTry = true;
				break;
			case 281794: // WindRoot
				skillId = 18619;
				isTry = true;
				break;
			case 281796: // WindBleed
				skillId = 18620;
				isTry = true;
				break;
			case 281798: // Lightning
				skillId = 18618;
				isTry = true;
				break;
			case 856535: // Zadra blaze
				skillId = 22720;
				break;
			case 205361: // Citadel Shield L
				skillId = 22776;
				race = Race.ELYOS;
				break;
			case 205362: // Citadel Shield D
				skillId = 22891;
				race = Race.ASMODIANS;
				break;
			case 832918: // IDSweep NPC Heal
				skillId = 21837;
				break;
			case 207127: // IDSeal random room bomb
				skillId = 20767;
				break;
			case 220554: // ideternity_02_snake_area
				skillId = 23038;
				break;
			case 220542: // ideternity_02_snaker_boss_summon
				skillId = 23037;
				isDie = true;
				break;
			case 220531: // ideternity_02_tower_boss_area_fx
				skillId = 20673;
				isDie = true;
				break;
			case 220537: // ideternity_02_nepilim_boss_area
				skillId = 21327;
				delayTry = 2000;
				isTry = true;
				break;
			case 220591: // ideternity_02_nepilim_boss_area_nodespawn
			case 246419: // ideternity_03_def_boss_sum_01
				skillId = 21326;
				delayTry = 2000;
				isTry = true;
				break;
			case 220551: // ideternity_02_snake_fly_fx_high
				skillId = 16801;
				delayTry = 5000;
				isTry = true;
				break;
			case 220552: // ideternity_02_snake_fly_fx_mid
			case 220553: // ideternity_02_snake_fly_fx_low
				skillId = 16801;
				delayTry = 5000;
				isDie = true;
				isTry = true;
				break;
			case 806117: // df6_fobj_fxmon
			case 806118:
			case 806119:
				skillId = 22992;
				break;
			case 219227: // Pernon Cyclon
				skillId = 20528;
				break;
			case 230409: // Mine Storage
				skillId = 21275;
				isDie = true;
				break;
			case 230410: // Mine No Move
				skillId = 21408;
				isDie = true;
				break;
			case 272820: // The Katalam Mine Siege
			case 272821: // The Katalam Mine Siege
			case 272822: // The Katalam Mine Siege
				skillId = 20829;
				isDie = true;
				break;
			case 857727: // f6_environment_cloud_npc
				skillId = 22894;
				isTry = true;
				isDie = true;
				break;
			case 857728: // f6_environment_windbox_npc01
				skillId = Rnd.get(22882, 22886);
				isTry = true;
				isDie = true;
				break;			
			case 246499: // idab1_ere_boss_final_hailstorm_npc
				skillId = 17648;
				isTry = true;
				break;
			case 246452: // ideternity_03_fallingrock
			case 246428: // ideternity_03_guard_boss_li_wi_sum_02
			case 246434: // ideternity_03_guard_boss_da_wi_sum_02
				skillId = 17762;
				isDie = true;
				break;
			case 206643: // ideternity_03_danger_zone
				skillId = 17761;
				isTry = true;
				break;
			case 830207: // Housing L
			case 830210:
			case 830698:
			case 830699:
			case 830294:
				msgType = 1;
				break;
			case 235181: // Gerha guards L
			case 235182:
			case 235183:
			case 235184:
				msgType = 2;
				break;
			case 830444: // Housing D
			case 830749:
			case 830758:
			case 830430:
				msgType = 3;
				break;
			case 235177: // Gerha guards D
			case 235178:
			case 235179:
			case 235180:
				msgType = 4;
				break;
			case 834491: // idluna_def_doctor_02a
				skillId = 11171;
				isTry = true;
				isDie = true;
				break;
			case 247131: // idab1_ere_smigol_areaskill_npc
				skillId = 17655;
				isDie = true;
				break;
			case 248472: // idabre_core_03_boss_hailstorm_npc
				skillId = 8758;
				isTry = true;
				break;
			case 248014: // idabre_core_03_witch_boss_skill_npc
				delayTry = 10000;
				delayDie = 9000;				
				skillId = 8758;
				isTry = true;
				isDie = true;
				break;
			case 247554: // idrun_trap_01
				skillId = Rnd.get(11349, 11350);
				isDie = true;
				isTry = true;
				break;
			case 835801: // idrun_buff_01
				skillId = Rnd.get(11347, 11348);
				isTry = true;
				break;
			case 835803: // idrun_cloud_01
				switch (Rnd.get(2)) {
					case 0:
						skillId = Rnd.get(11351, 11352);
						break;
					case 1:
						skillId = 11413;
						break;
				}				
				isTry = true;
				break;
			case 835808: // idrun_gasfloor_01
				skillId = 9227;
				isTry = true;
				break;
			case 836204: // idrun_trap_coffin_01
				skillId = 11384;
				isTry = true;
				spawn(248966, getOwner().getX() + 1f, getOwner().getY() + 1f, getOwner().getZ(), getOwner().getHeading());
				break;
			case 835810: // idrun_spideregg_01
				skillId = 11376;
				isTry = true;
				spawn(835812, getOwner().getX() + 1f, getOwner().getY() + 1f, getOwner().getZ(), getOwner().getHeading());
				break;
//			case 835800: // idrun_coin_01
//				isDie = true;
//				isTry = true;
//				
//				IslandOfEnrichmentInstance island = (IslandOfEnrichmentInstance) instance.getInstanceHandler();
//				if (island != null)
//					island.addPointsByRace(player, 50);
//				
//				AccountBalanceService.addGold(player, 500);
//				break;
//			case 835952: // ab1_sim_flag_l_01
//				race = Race.ELYOS;
//				if (race.equals(player.getRace())) {
//					delayTry = 15000;
//					isTry = true;
//					requestDialog(player, 1, 1457.13f, 1651.45f, 2934.29f, (byte) 75, "Хотите переместиться на базу Крыльев свободы");
//				}
//				break;
//			case 835953: // ab1_sim_flag_d_01
//				race = Race.ASMODIANS;
//				if (race.equals(player.getRace())) {
//					delayTry = 15000;
//					isTry = true;
//					requestDialog(player, 1, 1626.23f, 1492.18f, 2925.01f, (byte) 17, "Хотите переместиться на базу Прелюдии разрушения");
//				}
//				break;
//			case 835954: // ab1_sim_flag_l_02
//				race = Race.ELYOS;
//				if (race.equals(player.getRace())) {
//					delayTry = 15000;
//					isTry = true;
//					requestDialog(player, 1, 1521.57f, 1147.57f, 2362.73f, (byte) 32, "Хотите переместиться на стоянку кораблей Крыльев свободы");
//				}
//				break;
//			case 835955: // ab1_sim_flag_d_02
//				race = Race.ASMODIANS;
//				if (race.equals(player.getRace())) {
//					delayTry = 15000;
//					isTry = true;
//					requestDialog(player, 1, 1551.22f, 1943.28f, 2367.25f, (byte) 90, "Хотите переместиться на стоянку кораблей Прелюдии разрушения");
//				}
//				break;
			case 220771: // dreadgion_ship_summon_bomb
				skillId = 18282;
				delayDie = 13000;
				delayTry = 15000;
				isDie = true;
				isTry = true;				
				break;
			case 243871: // idlf1_t_noshownpc_anu_skill
				delayDie = 1000;
				delayTry = 15000;
				isTry = true;
				isDie = true;
				spawn(243682, 284.0875f, 1001.528f, 114.66f, (byte) 90); // idlf1_t_drakanfinamed_73_ah
				break;	
		}

//		if (skillId != 0) {
//			if (!PlayerController.isAbnormalCheck(player, skillId)) {
//				if (race.equals(player.getRace()) || race == Race.PC_ALL) {
//					SkillEngine.getInstance().getSkill(useObject, skillId, 75, player).useNoAnimationSkill();
//				}
//			}
//		}

//		if (msgType != 0) {
//			switch (msgType) {
//				case 1:
//					msgSystemRandom(1);
//					break;
//				case 2:
//					msgSystemRandom(3);
//					break;
//				case 3:
//					msgSystemRandom(2);
//					break;
//				case 4:
//					msgSystemRandom(4);
//					break;
//			}
//		}

		if (isDie) {
			ThreadPoolManager.getInstance().schedule(new Runnable() {

				@Override
				public void run() {
					getOwner().getController().onDie(getOwner());
				}
			}, delayDie);
		}

		if (isTry) {
			ThreadPoolManager.getInstance().schedule(new Runnable() {

				@Override
				public void run() {
					isTry = false;
				}
			}, delayTry);
		}
	}

	private int distance(int npcId) {
		switch (npcId) {			
			case 247554:
			case 835801:
			case 835803:
			case 835808:
			case 836204:
			case 835810:
			case 835952: // ab1_sim_flag_l_01
			case 835953: // ab1_sim_flag_d_01;
			case 835954: // ab1_sim_flag_l_02
			case 835955: // ab1_sim_flag_d_02
			case 248472: // idabre_core_03_boss_hailstorm_npc
				return 3;
			case 857727: // f6_environment_cloud_npc
			case 857728: // f6_environment_windbox_npc01
			case 830207: // Housing L
			case 830210:
			case 830698:
			case 830699:
			case 830294:
			case 235181: // Gerha guards L
			case 235182:
			case 235183:
			case 235184:
			case 830444: // Housing D
			case 830749:
			case 830758:
			case 830430:
			case 235177: // Gerha guards D
			case 235178:
			case 235179:
			case 235180:
			case 835800:
			case 834491: // idluna_def_doctor_02a
			case 703349: // idluna_siege_healobj_01	
				return 5;						
			case 283086: // IDTiamat Time accelerator
			case 246419: // ideternity_03_def_boss_sum_01
			case 246428: // ideternity_03_guard_boss_li_wi_sum_02
			case 246434: // ideternity_03_guard_boss_da_wi_sum_02
			case 243871: // idlf1_t_noshownpc_anu_skill
				return 7;
			case 206442: // Fly ring	
			case 206443:
			case 206444:
			case 206445:
			case 206446:
			case 206447:
			case 206448:
			case 206449:
			case 206450:
			case 206451:
			case 206452:
			case 206453:
			case 206454:
			case 206455:
			case 206456:
				return 8;
			case 220537: // ideternity_02_nepilim_boss_area
			case 220591: // ideternity_02_nepilim_boss_area_nodespawn
			case 248014: // idabre_core_03_witch_boss_skill_npc			
				return 10;
			case 283223: // IDTiamat Slowed time
			case 283088:
				return 50;
		}
		return 15;
	}
//
//	private void msgSystemRandom(int id) {
//		switch (id) {
//			case 1:
//				switch (Rnd.get(4)) {
//					case 0:
//						sendMsg(390577);
//						break;
//					case 1:
//						sendMsg(390583);
//						break;
//					case 2:
//						sendMsg(390600);
//						break;
//					case 3:
//						sendMsg(390621);
//						break;
//				}
//				break;
//			case 2:
//				switch (Rnd.get(4)) {
//					case 0:
//						sendMsg(390612);
//						break;
//					case 1:
//						sendMsg(390618);
//						break;
//					case 2:
//						sendMsg(390619);
//						break;
//					case 3:
//						sendMsg(390622);
//						break;
//				}
//				break;
//			case 3:
//				switch (Rnd.get(3)) {
//					case 0:
//						sendMsg(1501172);
//						break;
//					case 1:
//						sendMsg(1501173);
//						break;
//					case 2:
//						sendMsg(1501174);
//						break;
//				}
//				break;
//			case 4:
//				switch (Rnd.get(3)) {
//					case 0:
//						sendMsg(1501175);
//						break;
//					case 1:
//						sendMsg(1501176);
//						break;
//					case 2:
//						sendMsg(1501177);
//						break;
//				}
//				break;
//		}
//	}
//	
	/*
	private void requestDialog(Player player, int type, String msg) {
		requestDialog(player, type, 0f, 0f, 0f, (byte) 0, msg);
	}
	*/
//	
//	private void requestDialog(Player player, int type, float x, float y, float z, byte h,  String msg) {
//		RequestResponseHandler handler = new RequestResponseHandler(player) {
//
//			@Override
//			public void acceptRequest(Creature requester, Player responder) {
//				switch (type) {
//					case 1:
//						if (x != 0) {
//							boolean isRace = !player.getRace().equals(Race.ASMODIANS);
//							if (QuestService.isQuestVar(player, isRace ? 10112 : 20112, 2))
//								TeleportService2.teleportTo(player, 400010000, 1536.16f, 1565.02f, 2552.66f, (byte) 71, TeleportAnimation.BEAM_ANIMATION);
//							else
//								TeleportService2.teleportTo(player, 400010000, x, y, z, h, TeleportAnimation.BEAM_ANIMATION);
//						}
//						break;
//					default:
//						break;
//				}
//			}
//
//			@Override
//			public void denyRequest(Creature requester, Player responder) {
//
//			}
//			
//			@Override
//			public void enterInstanceRequest(Creature requester, Player responder) {
//				
//			}
//		};
//
//		boolean requested = player.getResponseRequester().putRequest(902247, handler);
//		if (requested) {
//			PacketSendUtility.sendPacket(player, new SM_QUESTION_WINDOW(902247, 0, 0, msg + "?"));
//		}
//	}
	
//	@Override
//	public int modifyDamage(int damage) {
//		return 1;
//	}
	
	private void onPassFlyRing(Player player, String flyRing) {
		QuestEngine.getInstance().onPassFlyingRing(new QuestEnv(null, player, 0, 0), flyRing);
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

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
	}

}
