/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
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
package org.lightning.digital.game.handlers.ai.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.handler.RunningOffRunnable;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.skill.NpcSkillEntry;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.aionemu.commons.utils.Rnd;


/**
 * @author WeRn
 *
 */
@AIName("visual_contact")
public class VisualContactAI2 extends AggressiveNpcAI2 {

	private AtomicBoolean isHome = new AtomicBoolean(true);
	private List<Integer> percents = new ArrayList<>();
	private List<Future<?>> tasks = new ArrayList<>();
	private boolean isControl = false;
	private boolean isInProgress = false;
	
	@Override
	protected void handleSpawned() {
		addPercent();
		effectTask();
		super.handleSpawned();
	}
	
	public void startSkillTask() {
		tasks.add(ThreadPoolManager.getInstance().scheduleAtFixedRate(new Runnable() {

			@Override
			public void run() {
				if (isAlreadyDead() || !isInProgress)
					stopTask();
				else {
					randomSkillEvent();
				}
			}
		}, 5000, Rnd.get(7000, 10000)));
	}
	
	public void effectTask() {
		tasks.add(ThreadPoolManager.getInstance().scheduleAtFixedRate(new Runnable() {

			@Override
			public void run() {
				if (isAlreadyDead())
					stopTask();
//				else {
//					effectEvent();
//				}
			}
		}, 1500, 10 * 60000));
	}
	
	@Override
	protected void handleMoveArrived() {
		switch (getNpcId()) {
			// Instance: Mirash Sanctum
			case 248479:
			case 248481:
			case 248483:
				if (isWalkerRouteStep(getOwner(), 21)) {
					getOwner().getSpawn().setWalkerId("");
					WalkManager.stopWalking((NpcAI2) getOwner().getAi2());	
				}
				break;
		}
		super.handleMoveArrived();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		switch (getNpcId()) {
			case 246506:
			case 246507:
			case 246508:
			case 246509:
			case 246544:
			case 246545:
			case 246546:
			case 246547:
				forcedChekPosition(50); // Check float range
				break;
		}
		
		if (isHome.compareAndSet(true, false)) {	
			isInProgress = true;
			
			if (!isControl) {
				if (isInProgress && isSuccess()) {
					controlEffect(creature);
				}
				isControl = true;
			}		
			tasks.add(ThreadPoolManager.getInstance().scheduleAtFixedRate(new RunningOffRunnable(getOwner(), creature, false), 10000, 10000)); // Attack run
			startSkillTask();
		}
		checkPercentage(getLifeStats().getHpPercentage()); // Percent HP to running
	}

	private void checkPercentage(int hpPercentage) {
		for(Integer percent : percents) {
			if (hpPercentage <= percent) {
				switch (percent) {
					case 50:
					case 20:
						if (isSuccess()) {
							if (getOwner().getTarget() != null && getOwner().getTarget() instanceof Player) {
								Player target = (Player) getOwner().getTarget();
								PacketSendUtility.sendPacket(target, SM_SYSTEM_MESSAGE.STR_UI_COMBAT_NPC_FLEE(getOwner().getObjectTemplate().getName()));
								tasks.add(ThreadPoolManager.getInstance().schedule(new RunningOffRunnable(getOwner(), target, true), 1000)); // run
							}	
						}
						break;
				}
				percents.remove(percent);
				break;
			}
		}
	}
	
	private void addPercent() {
		percents.clear();
		Collections.addAll(percents, new Integer[] {50, 20});
	}
	
	private void randomSkillEvent() {
		tasks.add(ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				if (isAlreadyDead() || !isInProgress)
					stopTask();
				else {
					NpcSkillEntry skill = getOwner().getSkillList().getRandomSkill();
					if (skill != null)
						AI2Actions.useSkill(VisualContactAI2.this, skill.getSkillId());
//					else
//						skillClassWeapon();
				}
			}
		}, 1000));
	}
	
//	private void effectEvent() {
//		tasks.add(ThreadPoolManager.getInstance().schedule(new Runnable() {
//
//			@Override
//			public void run() {
//				if (isAlreadyDead())
//					stopTask();
//				else {
//					int skillIdN = DataManager.NPC_SKILL_DATA.getNpcEffectList(getOwner().getNpcId(), null, null) == null ? 0 : DataManager.NPC_SKILL_DATA.getNpcEffectList(getOwner().getNpcId(), null, null).getSkillId();
//					int skillIdT = DataManager.NPC_SKILL_DATA.getNpcEffectList(0, getOwner().getTribe(), null) == null ? 0 : DataManager.NPC_SKILL_DATA.getNpcEffectList(0, getOwner().getTribe(), null).getSkillId();
//					int skillIdR = DataManager.NPC_SKILL_DATA.getNpcEffectList(0, null, getOwner().getRace()) == null ? 0 : DataManager.NPC_SKILL_DATA.getNpcEffectList(0, null, getOwner().getRace()).getSkillId();
//					int skillIdTR = DataManager.NPC_SKILL_DATA.getNpcEffectList(0, getOwner().getTribe(), getOwner().getRace()) == null ? 0 : DataManager.NPC_SKILL_DATA.getNpcEffectList(0, getOwner().getTribe(), getOwner().getRace()).getSkillId();
//					
//					if (skillIdN != 0)
//						skill(skillIdN);
//					else if (skillIdT != 0)
//						skill(skillIdT);
//					else if (skillIdR != 0)
//						skill(skillIdR);
//					else if (skillIdTR != 0)
//						skill(skillIdTR);
//				}
//			}
//		}, 1000));
//	}
	
//	private void skill(int skillId) {
//		if (!getOwner().getEffectController().hasAbnormalEffect(skillId))
//			useSkillProp(getOwner(), skillId);
//	}
//
//	private void skillClassWeapon() {
//		try {
//			NpcTemplate npcTemplate = getOwner().getObjectTemplate();
//			TribeClass tribe = getOwner().getTribe();
//			NpcEquippedGear gear = npcTemplate.getEquipment();
//			
////			if (tribe == TribeClass.XDRAKAN && 
////				(getOwner().getWorldId() == 302340000 || 
////				getOwner().getWorldId() == 301720000 || 
////				getOwner().getWorldId() == 310160000 || 
////				getOwner().getWorldId() == 320160000)) { // Bastion of Souls, Frozen Monolith, Mirash Sanctum
////				getOwner().setTribe(TribeClass.ERESUKIGAL);
////			}
//			
//			switch (tribe) {
//				case MONSTER:
//					switch (getOwner().getWorldId()) {
//						case 210070000:
//						case 220080000:
//						case 210100000:
//						case 220110000:
//						case 600090000:
//						case 600100000:
//							useSkillMonster();
//							break;
//					}
//					break;
//				case AGGRESSIVESUPPORTMONSTER:
//				case AGGRESSIVESINGLEMONSTER:
//				case NLIZARDRAISER:
//				case NLIZARDMAN:
//				case NNAGA:
//				case NNAGA_ELEMENTALIST:
//				case NNAGA_ELEMENTAL:
//				case XDRAKAN:
//				case XDRAKAN_ELEMENTALIST:
//				case XDRAKAN_PRIEST:
//				case TDOWN_DRAKAN:
//				case TIAMATREMNANT_DRAKAN:
//				case TIAMATREMNANT_LIZARD:
//				case TIAMATREMNANT_LIZARD_INJURY:
//				case IDYUN_XDRAKAN:
//				case IDLDF4_RE_01_FRIEND:
//				case IDLDF4_RE_01:
//					for (Entry<ItemSlot, ItemTemplate> item : gear) {
//						if (item.getValue().getWeaponType() != null) {
//							if (getOwner().getWorldId() == 302340000)
//								weaponSkillEresukigal(item.getValue().getWeaponType(), tribe);
//							else
//								weaponSkillTiamat(item.getValue().getWeaponType(), tribe);
//						}
//					}
//					break;
//				case GUARD_DRAGON:
//				case AGRRESSIVEFRIENDLYVRITRA:
//				case AGRRESSIVEFRIENDLYVRITRA2:
//				case AGRRESSIVEVRITRAANDPC:
//				case IDF5U1_VRITRA:
//				case IDF5U2_VRITRA:
//				case IDKAMAR_VRITRA:
//				case IDRUNEWP_VRITRA:
//				case VRITRA:
//				case VRITRASUPPORT:
//				case UNDER_01_WAR_VRITRA:
//				case IDF5_U3_VRITRA_01:
//				case IDF5_U3_VRITRA_02:
//				case IDF5_U3_VRITRA:
//				case IDF5_U3_VRITRA_SUM:
//				case IDFORTRESS_VRITRA:
//				case LDF5_FORTRESS_VRITRA:
//				case IDLDF5RE_SOLO_VRITRA_01:
//				case GAB1_SUB_DRAKAN:
//				case DF5_VRITRA:
//					for (Entry<ItemSlot, ItemTemplate> item : gear) {
//						if (item.getValue().getWeaponType() != null) {
//							weaponSkillVritra(item.getValue().getWeaponType(), tribe);
//						}
//					}
//					break;
//				case GENERAL:
//				case GENERAL_DARK:
//				case GUARD:
//				case GUARD_DARK:
//				case PROTECTGUARD_LIGHT:
//				case PROTECTGUARD_DARK:
//				case F4GUARD_LIGHT:
//				case F4GUARD_DARK:
//				case GENERAL_ADADR:
//				case GENERALDA_ALIDR:
//				case IDF5_TD_GUARD_LIGHT:
//				case IDF5_TD_GUARD_DARK:
//				case IDF5U2_GUARD:
//				case IDF5U2_GUARD_DARK:
//				case IDKAMAR_PROTECTGUARD_LIGHT:
//				case IDKAMAR_PROTECTGUARD_DARK:
//				case LDF_V_CHIEF_L:
//				case LDF_V_CHIEF_D:
//				case LDF_V_GUARD_LIGHT:
//				case LDF_V_GUARD_DARK:
//				case LDF4A_YUN_GUARD:
//				case IDF5_U1_WAR_01_GUARD:
//				case IDF5_U1_WAR_01_GUARD_DARK:
//				case IDLDF4_RE_01_GUARD:
//				case IDLDF4_RE_01_GUARD_DARK:
//				case LDF4_ADVANCE_LGUARD:
//				case LDF4_ADVANCE_DGUARD:
//				case LF5_DUMMY1_LGUARD:
//				case LF5_DUMMY2_LGUARD:
//				case LDF5_DUMMY1_LGUARD:
//				case LDF5_DUMMY2_LGUARD:
//				case LDF5_DUMMY1_DGUARD:
//				case LDF5_DUMMY2_DGUARD:
//				case DF5_DUMMY1_DGUARD:
//				case DF5_DUMMY2_DGUARD:
//				case LF5_GUARD_01_LIGHT:
//				case LF5_GUARD_02_LIGHT:
//				case LF5_GUARD_03_LIGHT:
//				case LF5_GUARD_04_LIGHT:
//				case DF5_GUARD_01_DARK:
//				case DF5_GUARD_02_DARK:
//				case DF5_GUARD_03_DARK:
//				case DF5_GUARD_04_DARK:
//				case LDF4_ADVANCE_LIPOPOKU:
//				case LDF4_ADVANCE_DACHAPIRE:
//					for (Entry<ItemSlot, ItemTemplate> item : gear) {
//						if (item.getValue().getWeaponType() != null) {
//							weaponSkillGuard(item.getValue().getWeaponType(), tribe);
//						}
//					}
//					break;
//				default:
//					break;
//			}
//		}
//		catch (Exception ex) {}
//	}
//	
//	private void useSkillMonster() {
//		int skillId = 0;
//		switch (Rnd.get(5)) {
//			case 0:
//				skillId = 16734;
//				break;
//			case 1:
//				skillId = 16735;
//				break;
//			case 2:
//				skillId = 16736;
//				break;
//			case 3:
//				skillId = 16737;
//				break;
//			case 4:
//				skillId = 16738;
//				break;
//		}
//		AI2Actions.useSkill(VisualContactAI2.this, skillId);
//	}
//	
//	private void weaponSkillTiamat(WeaponType equipItem, TribeClass tribe) {
//		int rndSkill4 = Rnd.get(4);
//		int rndSkill6 = Rnd.get(6);
//		int rndSkill7 = Rnd.get(7);
//		int skillId = 0;
//		switch (equipItem) {
//			case DAGGER_1H:
//				switch (rndSkill6) {
//					case 0:
//						skillId = 17934;
//						break;
//					case 1:
//						skillId = 18158;
//						break;
//					case 2:
//						skillId = 18159;
//						break;
//					case 3:
//						skillId = 16540;
//						break;
//					case 4:
//						skillId = 16608;
//						break;
//					case 5:
//						skillId = 18160;
//						break;
//				}
//				break;
//			case SWORD_1H:
//			case SWORD_2H:
//			case POLEARM_2H:
//				switch (rndSkill6) {
//					case 0:
//						skillId = 16519;
//						break;
//					case 1:
//						skillId = 18165;
//						break;
//					case 2:
//						skillId = 18166;
//						break;
//					case 3:
//						skillId = 16785;
//						break;
//					case 4:
//						skillId = 18164;
//						break;
//					case 5:
//						skillId = 16608;
//						break;
//				}
//				break;
//			case BOOK_2H:
//			case ORB_2H:
//				switch (rndSkill6) {
//					case 0:
//						skillId = 18174;
//						break;
//					case 1:
//						skillId = 18157;
//						break;
//					case 2:
//						skillId = 16775;
//						break;
//					case 3:
//						skillId = 18175;
//						break;
//					case 4:
//						skillId = 16570;
//						break;
//					case 5:
//						skillId = 17039;
//						break;
//				}
//				break;
//			case MACE_1H:
//			case STAFF_2H:
//				switch (rndSkill7) {
//					case 0:
//						skillId = 16638;
//						break;
//					case 1:
//						skillId = 16837;
//						break;
//					case 2:
//						skillId = 17008;
//						break;
//					case 3:
//						skillId = 16565;
//						break;
//					case 4:
//						skillId = 17450;
//						break;
//					case 5:
//						skillId = 16566;
//						break;
//					case 6:
//						skillId = 16563;
//						break;
//				}
//				break;
//			case BOW:
//				switch (rndSkill7) {
//					case 0:
//						skillId = 16543;
//						break;
//					case 1:
//						skillId = 16812;
//						break;
//					case 2:
//						skillId = 16815;
//						break;
//					case 3:
//						skillId = 18173;
//						break;
//					case 4:
//						skillId = 17003;
//						break;
//					case 5:
//						skillId = 16674;
//						break;
//					case 6:
//						skillId = 18178;
//						break;
//				}
//				break;
//			default:
//				switch (rndSkill4) {
//					case 0:
//						skillId = 16843;
//						break;
//					case 1:
//						skillId = 16840;
//						break;
//					case 2:
//						skillId = 16837;
//						break;
//					case 3:
//						skillId = 16516;
//						break;
//				}
//				break;
//		}	
//		AI2Actions.useSkill(VisualContactAI2.this, skillId);
//	}
//	
//	private void weaponSkillVritra(WeaponType equipItem, TribeClass tribe) {
//		int rndSkill2 = Rnd.get(2);
//		int rndSkill3 = Rnd.get(3);
//		int rndSkill4 = Rnd.get(4);
//		int rndSkill6 = Rnd.get(6);
//		int skillId = 0;
//		switch (equipItem) {
//			case DAGGER_1H:
//				switch (rndSkill6) {
//					case 0:
//						skillId = 18159;
//						break;
//					case 1:
//						skillId = 17446;
//						break;
//					case 2:
//						skillId = 17332;
//						break;
//					case 3:
//						skillId = 17320;
//						break;
//					case 4:
//						skillId = 18158;
//						break;
//					case 5:
//						skillId = 18160;
//						break;
//				}
//				break;
//			case SWORD_1H:
//			case SWORD_2H:
//			case POLEARM_2H:
//				switch (rndSkill4) {
//					case 0:
//						skillId = 18757;
//						break;
//					case 1:
//						skillId = 21207;
//						break;
//					case 2:
//						skillId = 18780;
//						break;
//					case 3:
//						skillId = 20894;
//						break;
//				}
//				break;
//			case BOOK_2H:
//			case ORB_2H:
//				switch (rndSkill2) {
//					case 0:
//						skillId = 19581;
//						break;
//					case 1:
//						skillId = 20711;
//						break;
//				}
//				break;
//			case MACE_1H:
//			case STAFF_2H:
//				skillId = 19168;
//				break;
//			case HARP_2H:
//				skillId = 20715;
//				break;
//			case GUN_1H:
//				switch (rndSkill3) {
//					case 0:
//						skillId = 21292;
//						break;
//					case 1:
//						skillId = 20713;
//						break;
//					case 2:
//						skillId = 20857;
//						break;
//				}
//				break;
//			case BOW:
//				switch (rndSkill3) {
//					case 0:
//						skillId = 18925;
//						break;
//					case 1:
//						skillId = 18351;
//						break;
//					case 2:
//						skillId = 18352;
//						break;
//				}
//				break;
//			default:
//				switch (rndSkill6) {
//					case 0:
//						skillId = 20704;
//						break;
//					case 1:
//						skillId = 21294;
//						break;
//					case 2:
//						skillId = 21297;
//						break;
//					case 3:
//						skillId = 21296;
//						break;
//					case 4:
//						skillId = 16431;
//						break;
//					case 5:
//						skillId = 21239;
//						break;
//				}				
//				break;
//		}	
//		AI2Actions.useSkill(VisualContactAI2.this, skillId);
//	}
//	
//	private void weaponSkillGuard(WeaponType equipItem, TribeClass tribe) {
//		int rndSkill4 = Rnd.get(4);
//		int rndSkill5 = Rnd.get(5);
//		int rndSkill7 = Rnd.get(7);
//		int skillId = 0;
//
//		switch (equipItem) {
//			case DAGGER_1H:
//				switch (rndSkill4) {
//					case 0:
//						skillId = 18930;
//						break;
//					case 1:
//						skillId = 18931;
//						break;
//					case 2:
//						skillId = 18932;
//						break;
//					case 3:
//						skillId = 18933;
//						break;
//				}
//				break;			
//			case SWORD_1H:
//			case SWORD_2H:
//			case POLEARM_2H:
//				switch (rndSkill5) {
//					case 0:
//						skillId = 18918;
//						break;
//					case 1:
//						skillId = 18919;
//						break;
//					case 2:
//						skillId = 18920;
//						break;
//					case 3:
//						skillId = 18923;
//						break;
//					case 4:
//						skillId = 18924;
//						break;
//				}
//				break;
//			case BOOK_2H:
//			case ORB_2H:
//				switch (rndSkill7) {
//					case 0:
//						skillId = 18934;
//						break;
//					case 1:
//						skillId = 18935;
//						break;
//					case 2:
//						skillId = 18936;
//						break;
//					case 3:
//						skillId = 18937;
//						break;
//					case 4:
//						skillId = 18938;
//						break;
//					case 5:
//						skillId = 18939;
//						break;
//					case 6:
//						skillId = 19030;
//						break;
//				}
//				break;
//			case MACE_1H:
//			case STAFF_2H:
//				switch (rndSkill5) {
//					case 0:
//						skillId = 18940;
//						break;
//					case 1:
//						skillId = 18941;
//						break;
//					case 2:
//						skillId = 18942;
//						break;
//					case 3:
//						skillId = 18943;
//						break;
//					case 4:
//						skillId = 18944;
//						break;
//				}
//				break;
//			case BOW:
//				switch (rndSkill5) {
//					case 0:
//						skillId = 18925;
//						break;
//					case 1:
//						skillId = 18926;
//						break;
//					case 2:
//						skillId = 18927;
//						break;
//					case 3:
//						skillId = 18928;
//						break;
//					case 4:
//						skillId = 18929;
//						break;
//				}
//				break;
//			default:
//				skillId = 0;				
//				break;
//		}	
//		AI2Actions.useSkill(VisualContactAI2.this, skillId);
//	}
//	
//	private void weaponSkillEresukigal(WeaponType equipItem, TribeClass tribe) {
//		int rndSkill5 = Rnd.get(5);
//		int rndSkill6 = Rnd.get(6);
//		int rndSkill7 = Rnd.get(7);
//		int rndSkill8 = Rnd.get(8);
//		int skillId = 0;
//		int msgId = 1501792;
//		switch (equipItem) {
//			case DAGGER_1H:
//				msgId = 1501793;
//				
//				switch (rndSkill8) {
//					case 0:
//						skillId = 22699;
//						break;
//					case 1:
//						skillId = 22700;
//						break;
//					case 2:
//						skillId = 22701;
//						break;
//					case 3:
//						skillId = 22702;
//						break;
//					case 4:
//						skillId = 22703;
//						break;
//					case 5:
//						skillId = 22704;
//						break;
//					case 6:
//						skillId = 22705;
//						break;
//					case 7:
//						skillId = 22706;
//						break;
//				}
//				break;
//			case SWORD_1H:
//			case SWORD_2H:
//			case POLEARM_2H:
//				switch (rndSkill7) {
//					case 0:
//						skillId = 22683;
//						break;
//					case 1:
//						skillId = 22684;
//						break;
//					case 2:
//						skillId = 22685;
//						break;
//					case 3:
//						skillId = 22686;
//						break;
//					case 4:
//						skillId = 22687;
//						break;
//					case 5:
//						skillId = 22688;
//						break;
//					case 6:
//						skillId = 17652;
//						break;
//				}
//				break;
//			case BOOK_2H:
//			case ORB_2H:
//				msgId = 1501794;
//				
//				switch (rndSkill6) {
//					case 0:
//						skillId = 22707;
//						break;
//					case 1:
//						skillId = 22708;
//						break;
//					case 2:
//						skillId = 22709;
//						break;
//					case 3:
//						skillId = 22710;
//						break;
//					case 4:
//						skillId = 22711;
//						break;
//					case 5:
//						skillId = 22712;
//						break;
//				}
//				break;
//			case MACE_1H:
//			case STAFF_2H:
//				switch (rndSkill5) {
//					case 0:
//						skillId = 22689;
//						break;
//					case 1:
//						skillId = 22690;
//						break;
//					case 2:
//						skillId = 22691;
//						break;
//					case 3:
//						skillId = 22692;
//						break;
//					case 4:
//						skillId = 22693;
//						break;
//				}
//				break;
//			case BOW:
//				msgId = 1501793;
//				
//				switch (rndSkill5) {
//					case 0:
//						skillId = 22694;
//						break;
//					case 1:
//						skillId = 22695;
//						break;
//					case 2:
//						skillId = 22696;
//						break;
//					case 3:
//						skillId = 22697;
//						break;
//					case 4:
//						skillId = 22698;
//						break;
//				}
//				break;
//			default:
//				switch (rndSkill6) {
//					case 0:
//						skillId = 22683;
//						break;
//					case 1:
//						skillId = 22684;
//						break;
//					case 2:
//						skillId = 22685;
//						break;
//					case 3:
//						skillId = 22686;
//						break;
//					case 4:
//						skillId = 22687;
//						break;
//					case 5:
//						skillId = 22688;
//						break;
//				}
//				break;
//		}	
//		
//		sendMsg(msgId);
//		
//		AI2Actions.useSkill(VisualContactAI2.this, skillId);
//	}
//	
	private void controlEffect(Creature creature) {
		if (creature instanceof Player) {
			Player player = (Player) creature;
			if (MathUtil.getDistance(getOwner(), player) > 9) {
				int skillId = 0;
				switch (Rnd.get(6)) {
					case 0:
						skillId = 16735; // Harpoon
						break;
					case 1:
						skillId = 16745; // Shock
						break;
					case 2:
						skillId = 16776; // Paralyze
						break;
					case 3:
						skillId = 16736; // Stop
						break;
					case 4:
						skillId = 16762; // Silens
						break;
					case 5:
						skillId = 16766; // Stun
						break;
				}
				AI2Actions.useSkill(VisualContactAI2.this, skillId);
			}
		}
	}
	
	public boolean isSuccess() {
		Npc npc = getOwner();
		NpcTemplate template = npc.getObjectTemplate();
		int level = template.getLevel();		
		float success = 30;
		
		if (level <= 10)
			success = 50;
		else if (level >= 11 && level <= 50)
			success = 40;
		else if (level >= 51 && level <= 60)
			success = 30;
		else if (level >= 61)
			success = 25;
		if (success >= 100)
			success = 100;
		
		boolean result = false;
		if (Rnd.get(1, 100) <= success)
			result = true;

		return result;
	}
//	
//	private boolean isBaseBoss(SpawnHandlerType type) {
//		switch (type) {
//			case BOSS:
//				return true;
//		}
//		return false;
//	}

	private void stopTask() {
		stopTask(tasks);
	}
	
	@Override
	protected void handleDespawned() {
		percents.clear();
		stopTask();
		
		switch (getNpcId()) {
			case 246506:
			case 246507:
			case 246508:
			case 246509:
			case 246544:
			case 246545:
			case 246546:
			case 246547:
				cancelCheckPosition();
				break;
		}
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		isInProgress = false;
		percents.clear();
		stopTask();	

		switch (getNpcId()) {
			case 246506:
			case 246507:
			case 246508:
			case 246509:
			case 246544:
			case 246545:
			case 246546:
			case 246547:
				cancelCheckPosition();
				break;
		}
//		try {
//			AionObject winner = getAggroList().getMostDamage();
//			// Base capture
//			int baseId = getOwner().getSpawn().getCaptureId();		
//			SpawnHandlerType handler = getOwner().getSpawn().getHandlerType();
//			if ((baseId != 0) && isBaseBoss(handler)) {
//				Base<?> base = BaseService.getInstance().getActiveBase(baseId);
//				if (winner instanceof Creature) {
//					Creature kill = (Creature) winner;
//					if (kill.getRace().isPlayerRace())
//						base.setRace(kill.getRace());
//				}
//				else if (winner instanceof TemporaryPlayerTeam) {
//					TemporaryPlayerTeam<?> team = (TemporaryPlayerTeam<?>) winner;
//					if (team != null && team.getRace().isPlayerRace())
//						base.setRace(team.getRace());
//				}
//				else {
//					base.setRace(Race.NPC);
//				}
//				BaseService.getInstance().capture(baseId, base.getRace());
//			}
//		}
//		catch (Exception e) {}
		
		super.handleDied();
	}

	@Override
	protected void handleBackHome() {
		isInProgress = false;
		isHome.set(true);
		isControl = false;
		stopTask();
		addPercent();

		switch (getNpcId()) {
			case 246506:
			case 246507:
			case 246508:
			case 246509:
			case 246544:
			case 246545:
			case 246546:
			case 246547:
				cancelCheckPosition();
				break;
		}		
		super.handleBackHome();
	}
}
