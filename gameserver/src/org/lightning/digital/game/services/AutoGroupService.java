/*
 * This file is part of aion-lightning <aion-lightning.org>.
 * 
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.instance.InstanceEngine;
import org.lightning.digital.game.engines.instance.services.InstanceService;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.autogroup.AGQuestion;
import org.lightning.digital.game.model.autogroup.AutoGroupType;
import org.lightning.digital.game.model.autogroup.AutoInstance;
import org.lightning.digital.game.model.autogroup.EntryRequestType;
import org.lightning.digital.game.model.autogroup.LookingForParty;
import org.lightning.digital.game.model.autogroup.SearchInstance;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.model.templates.InstanceCooltime;
import org.lightning.digital.game.network.aion.serverpackets.SM_AUTO_GROUP;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.bg.BgWindow;
import org.lightning.digital.game.services.instance.PvPArenaService;
import org.lightning.digital.game.services.instance.periodic.DredgionService2;
import org.lightning.digital.game.services.instance.periodic.EngulfedOphidianBridgeService;
import org.lightning.digital.game.services.instance.periodic.IdgelDomeService;
import org.lightning.digital.game.services.instance.periodic.IronWallFrontService;
import org.lightning.digital.game.services.instance.periodic.KamarBattlefieldService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMap;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.WorldMapInstanceFactory;

import javolution.util.FastList;

/**
 *
 * @author xTz
 */
public class AutoGroupService {

	private ConcurrentHashMap<Integer, LookingForParty> searchers = new ConcurrentHashMap<>();
	private ConcurrentHashMap<Integer, AutoInstance> autoInstances = new ConcurrentHashMap<>();
	private Collection<Integer> penaltys = new FastList<Integer>().shared();
	private Lock lock = new ReentrantLock();

	private AutoGroupService() {
	}

	public void startLooking(Player player, int instanceMaskId, EntryRequestType ert) {
		AutoGroupType agt = AutoGroupType.getAGTByMaskId(instanceMaskId);
		if (agt == null) {
			return;
		}
		if (!canEnter(player, ert, agt)) {
			return;
		}
		Integer obj = player.getObjectId();
		LookingForParty lfp = searchers.get(obj);
		if (penaltys.contains(obj)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400181, agt.getInstanceMapId()));
			return;
		}
		if (lfp == null) {
			searchers.put(obj, new LookingForParty(player, instanceMaskId, ert));
		} else if (lfp.hasPenalty() || lfp.isRegistredInstance(instanceMaskId)) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400181, agt.getInstanceMapId()));
			return;
		} else {
			lfp.addInstanceMaskId(instanceMaskId, ert);
		}

		if (ert.isGroupEntry()) {
			for (Player member : player.getPlayerGroup2().getOnlineMembers()) {
				if (agt.isIconInvite()) {
					PacketSendUtility.sendPacket(member, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), true));
				}
				PacketSendUtility.sendPacket(member, new SM_SYSTEM_MESSAGE(1400194, agt.getInstanceMapId()));
				PacketSendUtility.sendPacket(member, new SM_AUTO_GROUP(agt, BgWindow.WAITING_WINDOW.getId(), ert.getId(), player.getName()));
			}
		} else {
			if (agt.isIconInvite()) {
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), true));
			}
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400194, agt.getInstanceMapId()));
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.WAITING_WINDOW.getId(), ert.getId(), player.getName()));
		}
		startSort(ert, instanceMaskId, true);
	}

	public synchronized void pressEnter(Player player, int instanceMaskId) {
		AutoInstance instance = getAutoInstance(player, instanceMaskId);
		if (instance == null || instance.players.get(player.getObjectId()).isPressedEnter()) {
			return;
		}
		AutoGroupType agt = AutoGroupType.getAGTByMaskId(instanceMaskId);
		if (agt == null) {
			return;
		}
		if (player.isInGroup2()) {
			PlayerGroupService.removePlayer(player);
		}
		if (player.isInAlliance2()) {
			PlayerAllianceService.removePlayer(player);
		}
		player.getController().cancelAllTasks();
		instance.onPressEnter(player);
		PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.AFTER_CLICK_ENTER.getId()));
	}

	public void onEnterInstance(Player player) {
		if (player.isInInstance()) {
			Integer obj = player.getObjectId();
			AutoInstance autoInstance = autoInstances.get(player.getInstanceId());
			if (autoInstance != null && autoInstance.players.containsKey(obj)) {
				autoInstance.onEnterInstance(player);
			}
		}
	}

	public void unregisterLooking(Player player, int instanceMaskId) {
		Integer obj = player.getObjectId();
		LookingForParty lfp = searchers.get(obj);
		SearchInstance si;
		if (lfp != null) {
			lfp.setPenaltyTime();
			si = lfp.getSearchInstance(instanceMaskId);
			if (si != null) {
				if (lfp.unregisterInstance(instanceMaskId) == 0) {
					searchers.remove(obj);
					startPenalty(obj);
				}
				getInstance().unRegisterSearchInstance(player, si);
			}
		}
	}

	public void cancelEnter(Player player, int instanceMaskId) {
		AutoInstance autoInstance = getAutoInstance(player, instanceMaskId);
		if (autoInstance != null) {
			Integer obj = player.getObjectId();
			if (!autoInstance.players.get(obj).isInInstance()) {
				autoInstance.unregister(player);
				if (!searchers.containsKey(obj)) {
					startPenalty(obj);
				}
				if (autoInstance.agt.hasRegisterQuick()) {
					startSort(EntryRequestType.QUICK_GROUP_ENTRY, instanceMaskId, false);
				}
				if (autoInstance.players.isEmpty()) {
					WorldMapInstance instance = autoInstance.instance;
					autoInstance = autoInstances.remove(instance.getInstanceId());
					InstanceService.destroyInstance(instance);
					autoInstance.clear();
				}
			}
			if (autoInstance.agt.isIronWarFront() && IronWallFrontService.getInstance().isRegisterAvailable()) {
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(autoInstance.agt, BgWindow.ENTRY_ICON.getId()));
			}
			else if (autoInstance.agt.isDredgion() && DredgionService2.getInstance().isRegisterAvailable()) {
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(autoInstance.agt, BgWindow.ENTRY_ICON.getId()));
			} else if (autoInstance.agt.isKamar() && KamarBattlefieldService.getInstance().isRegisterAvailable()) {
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(autoInstance.agt, BgWindow.ENTRY_ICON.getId()));
			} 
			else if (autoInstance.agt.isEngulfedOB() && EngulfedOphidianBridgeService.getInstance().isRegisterAvailable()) 
			{
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(autoInstance.agt, BgWindow.ENTRY_ICON.getId()));
			}
			else if (autoInstance.agt.isIdgelDome() && IdgelDomeService.getInstance().isRegisterAvailable()) 
			{
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(autoInstance.agt, BgWindow.ENTRY_ICON.getId()));
			}
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(autoInstance.agt, BgWindow.CANCEL_LOOKING.getId()));
		}
	}

	public void onPlayerLogin(Player player) {
		if(DredgionService2.getInstance().isRegisterAvailable())
			for (byte maskId : DredgionService2.getInstance().getMaskIds()) {
				if (DredgionService2.getInstance().getInstanceMaskId(player) == maskId) {
				}
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
			}
		
		if(KamarBattlefieldService.getInstance().isRegisterAvailable())
			for (byte maskId : KamarBattlefieldService.getInstance().getMaskIds()) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), !KamarBattlefieldService.getInstance().isEnterAvailable(player)));
			}
		
		if(EngulfedOphidianBridgeService.getInstance().isRegisterAvailable())
			for (byte maskId : EngulfedOphidianBridgeService.getInstance().getMaskIds()) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), !EngulfedOphidianBridgeService.getInstance().isEnterAvailable(player)));
			}
		
		if(IronWallFrontService.getInstance().isRegisterAvailable())
			for (byte maskId : IronWallFrontService.getInstance().getMaskIds()) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), !IronWallFrontService.getInstance().isEnterAvailable(player)));
			}
		
		if(IdgelDomeService.getInstance().isRegisterAvailable())
			for (byte maskId : IdgelDomeService.getInstance().getMaskIds()) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), !IdgelDomeService.getInstance().isEnterAvailable(player)));
			}
		
		Integer obj = player.getObjectId();
		LookingForParty lfp = searchers.get(obj);
		if (lfp != null) {
			for (SearchInstance searchInstance : lfp.getSearchInstances()) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(searchInstance.getInstanceMaskId());

				if (searchInstance.getEntryRequestType().isGroupEntry() && !player.isInGroup2()) {
					int instanceMaskId = searchInstance.getInstanceMaskId();
					lfp.unregisterInstance(instanceMaskId);
					if (searchInstance.isIronWallFront() && IronWallFrontService.getInstance().isRegisterAvailable()) {
						PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
					}
					else if (searchInstance.isDredgion() && DredgionService2.getInstance().isRegisterAvailable()) {
						PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
					} else if (searchInstance.isKamar() && KamarBattlefieldService.getInstance().isRegisterAvailable()) {
						PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
					} 
					else if (searchInstance.isEngulfedOB() && EngulfedOphidianBridgeService.getInstance().isRegisterAvailable()) {
						PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
					}
					else if (searchInstance.isIdgelDome() && IdgelDomeService.getInstance().isRegisterAvailable()) {
						PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
					}
					PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.CANCEL_LOOKING.getId()));
					continue;
				}
				int waitTime = searchInstance.getRemainingTime() + searchInstance.getEntryRequestType().getId();
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ON_LOGIN.getId(), waitTime, player.getName()));
				if (searchInstance.isDredgion()) {
					PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), true));
				}
			}
			if (lfp.getSearchInstances().isEmpty()) {
				searchers.remove(obj);
				return;
			}
			lfp.setPlayer(player);
			for (SearchInstance si : lfp.getSearchInstances()) {
				startSort(si.getEntryRequestType(), si.getInstanceMaskId(), true);
			}
		}
	}

	public void onEnterWorld(Player player) {
		if(DredgionService2.getInstance().isRegisterAvailable())
			for (byte maskId : DredgionService2.getInstance().getMaskIds()) {
				if (DredgionService2.getInstance().getInstanceMaskId(player) == maskId) {
				}
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
			}
		
		if(KamarBattlefieldService.getInstance().isRegisterAvailable())
			for (byte maskId : KamarBattlefieldService.getInstance().getMaskIds()) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), !KamarBattlefieldService.getInstance().isEnterAvailable(player)));
			}
		
		if(EngulfedOphidianBridgeService.getInstance().isRegisterAvailable())
			for (byte maskId : EngulfedOphidianBridgeService.getInstance().getMaskIds()) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), !EngulfedOphidianBridgeService.getInstance().isEnterAvailable(player)));
			}
		
		if(IronWallFrontService.getInstance().isRegisterAvailable())
			for (byte maskId : IronWallFrontService.getInstance().getMaskIds()) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), !IronWallFrontService.getInstance().isEnterAvailable(player)));
			}
		
		if(IdgelDomeService.getInstance().isRegisterAvailable())
			for (byte maskId : IdgelDomeService.getInstance().getMaskIds()) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(maskId);
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId(), !IdgelDomeService.getInstance().isEnterAvailable(player)));
			}
	}

	public void onPlayerLogOut(Player player) {
		Integer obj = player.getObjectId();
		int instanceId = player.getInstanceId();
		LookingForParty lfp = searchers.get(obj);
		if (lfp != null) {
			lfp.setPlayer(null);
			if (lfp.isOnStartEnterTask()) {
				for (AutoInstance autoInstance : autoInstances.values()) {
					if (autoInstance.players.containsKey(obj) && !autoInstance.players.get(obj).isInInstance()) {
						cancelEnter(player, autoInstance.agt.getInstanceMaskId());
					}
				}
			}
		}

		if (player.isInInstance()) {
			AutoInstance autoInstance = autoInstances.get(instanceId);
			if (autoInstance != null && autoInstance.players.containsKey(obj)) {
				WorldMapInstance instance = autoInstance.instance;
				if (instance != null) {
					autoInstance.players.get(obj).setOnline(false);
					if (autoInstance.players.values().stream().filter( t -> t.isOnline() == true).count() < 1) {
						autoInstance = autoInstances.remove(instanceId);
						InstanceService.destroyInstance(instance);
						autoInstance.clear();
					}
				}
			}
		}
	}

	public void onLeaveInstance(Player player) {
		if (player.isInInstance()) {
			Integer obj = player.getObjectId();
			int instanceId = player.getInstanceId();
			AutoInstance autoInstance = autoInstances.get(instanceId);
			if (autoInstance != null && autoInstance.players.containsKey(obj)) {
				autoInstance.onLeaveInstance(player);
				if (autoInstance.players.values().stream().filter(t -> t.isOnline() == true).count() == 0) {
					WorldMapInstance instance = autoInstance.instance;
					autoInstances.remove(instanceId);
					if (instance != null) {
						InstanceService.destroyInstance(instance);
					}
				} else if (autoInstance.agt.hasRegisterQuick()) {
					startSort(EntryRequestType.QUICK_GROUP_ENTRY, autoInstance.agt.getInstanceMaskId(), false);
				}
			}
		}
	}

	private void startSort(EntryRequestType ert, Integer instanceMaskId, boolean checkNewGroup) {
		lock.lock();
		try {
			Collection<Player> players = new HashSet<Player>();
			if (ert.isQuickGroupEntry()) {
				for (LookingForParty lfp : searchers.values()) {
					if (lfp.getPlayer() == null || lfp.isOnStartEnterTask()) {
						continue;
					}
					for (AutoInstance autoInstance : autoInstances.values()) {
						int searchMaskId = autoInstance.agt.getInstanceMaskId();
						SearchInstance searchInstance = lfp.getSearchInstance(searchMaskId);
						if (searchInstance != null && searchInstance.getEntryRequestType().isQuickGroupEntry()) {
							Player owner = lfp.getPlayer();
							if (autoInstance.addPlayer(owner, searchInstance).isAdded()) {
								lfp.setStartEnterTime();
								if (lfp.unregisterInstance(searchMaskId) == 0) {
									players.add(owner);
								}
								PacketSendUtility.sendPacket(lfp.getPlayer(), new SM_AUTO_GROUP(autoInstance.agt, BgWindow.CONFIRM_WINDOW.getId()));
							}
						}
					}
				}
				for (Player p : players) {
					searchers.remove(p.getObjectId());
				}
				players.clear();
			}
			if (checkNewGroup) {
				AutoGroupType agt = AutoGroupType.getAGTByMaskId(instanceMaskId);
				AutoInstance autoInstance = agt.getAutoInstance();
				autoInstance.initialize(instanceMaskId);
				boolean canCreate = false;
				Iterator<LookingForParty> iter = searchers.values().iterator();
				LookingForParty lfp;
				while (iter.hasNext()) {
					lfp = iter.next();
					if (lfp.getPlayer() == null || lfp.isOnStartEnterTask()) {
						continue;
					}
					SearchInstance searchInstance = lfp.getSearchInstance(instanceMaskId);
					if (searchInstance != null) {
						if (searchInstance.getEntryRequestType().isGroupEntry()) {
							if (!lfp.getPlayer().isInGroup2()) {
								if (lfp.unregisterInstance(instanceMaskId) == 0) {
									iter.remove();
								}
								continue;
							}
						}
						AGQuestion question = autoInstance.addPlayer(lfp.getPlayer(), searchInstance);
						if (!question.isFailed()) {
							if (searchInstance.getEntryRequestType().isGroupEntry()) {
								for (Player member : lfp.getPlayer().getPlayerGroup2().getOnlineMembers()) {
									if (searchInstance.getMembers().contains(member.getObjectId())) {
										players.add(member);
									}
								}
							} else {
								players.add(lfp.getPlayer());
							}
						}
						if (question.isReady()) {
							canCreate = true;
							break;
						}
					}
				}
				if (canCreate) {
					WorldMapInstance instance = createInstance(agt.getInstanceMapId(), agt.getDifficultId());
					autoInstance.onInstanceCreate(instance);
					autoInstances.put(instance.getInstanceId(), autoInstance);
					for (Player player : players) {
						Integer obj = player.getObjectId();
						lfp = searchers.get(obj);
						if (lfp != null) {
							lfp.setStartEnterTime();
							if (lfp.unregisterInstance(autoInstance.agt.getInstanceMaskId()) == 0) {
								searchers.remove(obj);
							}
						}
						PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.CONFIRM_WINDOW.getId()));
						pressEnter(player, instanceMaskId);
					}
				} else {
					autoInstance.clear();
				}
				players.clear();
			}
		} finally {
			lock.unlock();
		}
	}

	private boolean canEnter(Player player, EntryRequestType ert, AutoGroupType agt) {
		int mapId = agt.getInstanceMapId();
		int instanceMaskId = agt.getInstanceMaskId();
		if (!agt.hasLevelPermit(player.getLevel())) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_LEVEL);
			return false;
		}
		if (agt.isIronWarFront() && !IronWallFrontService.getInstance().isRegisterAvailable()) {
			return false;
		} 
		else if (agt.isKamar() && !KamarBattlefieldService.getInstance().isRegisterAvailable()) {
			return false;
		} 
		else if (agt.isEngulfedOB() && !EngulfedOphidianBridgeService.getInstance().isRegisterAvailable()) 
		{
			return false;
		} 
		else if (agt.isIdgelDome() && !IdgelDomeService.getInstance().isRegisterAvailable()) 
		{
			return false;
		} 
		else if (agt.isDredgion() && !DredgionService2.getInstance().isRegisterAvailable()) {
			return false;
		} else if ((agt.isPvPFFAArena() || agt.isPvPSoloArena() || agt.isHarmonyArena() || agt.isGloryArena())
				&& !PvPArenaService.isPvPArenaAvailable(player, agt)) {
			return false;
		} else if (hasCoolDown(player, mapId)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
			return false;
		}
		switch (ert) {
			case NEW_GROUP_ENTRY:
				if (!agt.hasRegisterNew()) {
					return false;
				}
				break;
			case QUICK_GROUP_ENTRY:
				if (!agt.hasRegisterQuick()) {
					return false;
				}
				break;
			case GROUP_ENTRY:
				if (!agt.hasRegisterGroup()) {
					return false;
				}
				PlayerGroup group = player.getPlayerGroup2();
				if (group == null || !group.isLeader(player)) {
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_NOT_LEADER);
					return false;
				}
				if (agt.isHarmonyArena() || agt.isTrainigHarmonyArena()) {
					if (group.getOnlineMembers().size() > 3) {
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_TOO_MANY_MEMBERS(3, Integer.toString(mapId)));
						return false;
					}
				}
				for (Player member : group.getMembers()) {
					if (group.getLeaderObject().equals(member)) {
						continue;
					}
					LookingForParty lfp = searchers.get(member.getObjectId());
					if (lfp != null && lfp.isRegistredInstance(instanceMaskId)) {
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_MEMBER(member.getName()));
						return false;
					}
					if (agt.isHarmonyArena() && !PvPArenaService.checkItem(member, agt)) {
						PacketSendUtility.sendPacket(member, new SM_SYSTEM_MESSAGE(1400219, agt.getInstanceMapId()));
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_MEMBER(member.getName()));
						return false;
					}
					if (agt.isIronWarFront()&& IronWallFrontService.getInstance().hasCooldown(member)) {
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_MEMBER(member.getName()));
						return false;
					}
					else if (agt.isEngulfedOB() && EngulfedOphidianBridgeService.getInstance().hasCooldown(member)) 
					{
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_MEMBER(member.getName()));
						return false;
					} 
					else if (agt.isIdgelDome() && IdgelDomeService.getInstance().hasCooldown(member)) 
					{
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_MEMBER(member.getName()));
						return false;
					} 
					else if (agt.isKamar() && KamarBattlefieldService.getInstance().hasCooldown(member)) {
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_MEMBER(member.getName()));
						return false;
					} else if (agt.isDredgion() && DredgionService2.getInstance().hasCooldown(member)) {
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_MEMBER(member.getName()));
						return false;
					} else if (hasCoolDown(member, mapId)) {
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_MEMBER(member.getName()));
						return false;
					}
					if (!agt.hasLevelPermit(member.getLevel())) {
						PacketSendUtility.sendPacket(member, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_LEVEL);
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_INSTANCE_ENTER_MEMBER(member.getName()));
						return false;
					}
				}
				break;
		}
		return true;
	}

	private AutoInstance getAutoInstance(Player player, int instanceMaskId) {
		for (AutoInstance autoInstance : autoInstances.values()) {
			if (autoInstance.agt.getInstanceMaskId() == instanceMaskId && autoInstance.players.containsKey(player.getObjectId())) {
				return autoInstance;
			}
		}
		return null;
	}

	private boolean hasCoolDown(Player player, int worldId) {
		int instanceCooldownRate = InstanceService.getInstanceRate(player, worldId);
		int useDelay = 0;
		int instanceCooldown = 0;
		InstanceCooltime clt = DataManager.INSTANCE_COOLTIME_DATA.getInstanceCooltimeByWorldId(worldId);
		if (clt != null) {
			instanceCooldown = clt.getEntCoolTime();
		}
		if (instanceCooldownRate > 0) {
			useDelay = instanceCooldown / instanceCooldownRate;
		}
		return player.getPortalCooldownList().isPortalUseDisabled(worldId) && useDelay > 0;
	}

	private WorldMapInstance createInstance(int worldId, byte difficultId) {
		WorldMap map = World.getInstance().getWorldMap(worldId);
		int nextInstanceId = map.getNextInstanceId();
		WorldMapInstance worldMapInstance = WorldMapInstanceFactory.createWorldMapInstance(map, nextInstanceId);
		map.addInstance(nextInstanceId, worldMapInstance);
		SpawnEngine.spawnInstance(worldId, worldMapInstance.getInstanceId(), difficultId);
		InstanceEngine.getInstance().onInstanceCreate(worldMapInstance);
		return worldMapInstance;
	}

	private void startPenalty(final Integer obj) {
		if (penaltys.contains(obj)) {
			penaltys.remove(obj);
		}
		penaltys.add(obj);
		ThreadPoolManager.getInstance().schedule(() -> {
			if (penaltys.contains(obj)) {
				penaltys.remove(obj);
			}
		}, 10000);
	}

	public void unRegisterInstance(byte instanceMaskId) {
		for (LookingForParty lfp : searchers.values()) {
			if (lfp.isRegistredInstance(instanceMaskId)) {
				if (lfp.getPlayer() != null) {
					getInstance().unregisterLooking(lfp.getPlayer(), instanceMaskId);
				} else {
					getInstance().unRegisterSearchInstance(null, lfp.getSearchInstance(instanceMaskId));
					if (lfp.unregisterInstance(instanceMaskId) == 0) {
						searchers.values().remove(lfp);
					}
				}
			}
		}
	}

	private void unRegisterSearchInstance(Player player, SearchInstance si) {
		int instanceMaskId = si.getInstanceMaskId();
		AutoGroupType agt = AutoGroupType.getAGTByMaskId(instanceMaskId);

		if (si.getEntryRequestType().isGroupEntry() && si.getMembers() != null) {
			for (Integer obj : si.getMembers()) {
				Player member = World.getInstance().findPlayer(obj);
				if (member != null) {
					if (si.isDredgion() && DredgionService2.getInstance().isRegisterAvailable()) {
						PacketSendUtility.sendPacket(member, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
					}
					PacketSendUtility.sendPacket(member, new SM_AUTO_GROUP(agt, BgWindow.CANCEL_LOOKING.getId()));
				}
			}
		}
		if (player != null) {
			if (si.isDredgion() && DredgionService2.getInstance().isRegisterAvailable()) {
				PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.ENTRY_ICON.getId()));
			}
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, BgWindow.CANCEL_LOOKING.getId()));
		}
	}

	public void unRegisterInstance(Integer instanceId) {
		AutoInstance autoInstance = autoInstances.remove(instanceId);
		if (autoInstance != null) {
			WorldMapInstance instance = autoInstance.instance;
			if (instance != null) {
				InstanceService.destroyInstance(instance);
			}
			autoInstance.clear();
		}
	}

	public boolean isAutoInstance(int instanceId) {
		return autoInstances.containsKey(instanceId);
	}

	public static AutoGroupService getInstance() {
		return NewSingletonHolder.INSTANCE;
	}

	private static class NewSingletonHolder {

		private static final AutoGroupService INSTANCE = new AutoGroupService();
	}

}
