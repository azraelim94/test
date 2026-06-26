/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services.drop;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.configs.main.DropConfig;
import org.lightning.digital.game.configs.main.EventsConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.GlobalDropData;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.drop.Drop;
import org.lightning.digital.game.model.drop.DropItem;
import org.lightning.digital.game.model.drop.NpcDrop;
import org.lightning.digital.game.model.gameobjects.DropNpc;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.model.team2.common.legacy.LootGroupRules;
import org.lightning.digital.game.model.templates.event.EventTemplate;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropExcludedNpc;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropItem;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropMap;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropNpc;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropNpcGroup;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropRace;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropRating;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropTribe;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropWorld;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropZone;
import org.lightning.digital.game.model.templates.globaldrops.GlobalExclusion;
import org.lightning.digital.game.model.templates.globaldrops.GlobalRule;
import org.lightning.digital.game.model.templates.housing.HouseType;
import org.lightning.digital.game.model.templates.npc.AbyssNpcType;
import org.lightning.digital.game.model.templates.npc.NpcRank;
import org.lightning.digital.game.model.templates.npc.NpcRating;
import org.lightning.digital.game.model.templates.spawns.basespawns.BaseSpawnTemplate;
import org.lightning.digital.game.model.templates.spawns.riftspawns.RiftSpawnTemplate;
import org.lightning.digital.game.model.templates.spawns.siegespawns.SiegeSpawnTemplate;
import org.lightning.digital.game.model.templates.spawns.vortexspawns.VortexSpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_LOOT_STATUS;
import org.lightning.digital.game.services.EventClientService;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.stats.DropRewardEnum;
import org.lightning.digital.game.world.models.WorldDropType;

import com.aionemu.commons.utils.Rnd;

import javolution.util.FastList;

/**
 * @author xTz, Aioncool, Bobobear
 */
public class DropRegistrationService {

	private Map<Integer, Set<DropItem>> currentDropMap = new ConcurrentHashMap<>();
	private Map<Integer, DropNpc> dropRegistrationMap = new ConcurrentHashMap<>();
	private FastList<Integer> noReductionMaps;
	public void registerDrop(Npc npc, Player player, Collection<Player> groupMembers) {
		registerDrop(npc, player, player.getLevel(), groupMembers);
	}

	private DropRegistrationService() {
		init();
		noReductionMaps = new FastList<Integer>();
		for (String zone : DropConfig.DISABLE_DROP_REDUCTION_IN_ZONES.split(",")) {
			noReductionMaps.add(Integer.parseInt(zone));
		}
	}

	public final void init() {
		
	}

	/**
	 * After NPC dies, it can register arbitrary drop
	 */
	public void registerDrop(Npc npc, Player player, int heighestLevel, Collection<Player> groupMembers) {

		if (player == null) {
			return;
		}
		int npcObjId = npc.getObjectId();

		// Getting all possible drops for this Npc
		NpcDrop npcDrop = npc.getNpcDrop();
		Set<DropItem> droppedItems = new HashSet<DropItem>();
		int index = 1;
		int dropChance = 100;
		int npcLevel = npc.getLevel();
		boolean isChest = npc.getAi2().getName().equals("chest");
		if (!DropConfig.DISABLE_DROP_REDUCTION && ((isChest && npcLevel != 1 || !isChest)) && !noReductionMaps.contains(npc.getWorldId())) {
			dropChance = DropRewardEnum.dropRewardFrom(npcLevel - heighestLevel); // reduce chance depending on level
		}

		// Generete drop by this player
		Player genesis = player;
		Integer winnerObj = 0;

		// Distributing drops to players
		Collection<Player> dropPlayers = new ArrayList<Player>();
		Collection<Player> winningPlayers = new ArrayList<Player>();
		if (player.isInGroup2() || player.isInAlliance2()) {
			List<Integer> dropMembers = new ArrayList<Integer>();
			LootGroupRules lootGrouRules = player.getLootGroupRules();
			
			switch (lootGrouRules.getLootRule()) {
				case ROUNDROBIN:
					int size = groupMembers.size();
					if (size > lootGrouRules.getNrRoundRobin())
						lootGrouRules.setNrRoundRobin(lootGrouRules.getNrRoundRobin() + 1);
					else
						lootGrouRules.setNrRoundRobin(1);

					int i = 0;
					for (Player p : groupMembers) {
						i++;
						if (i == lootGrouRules.getNrRoundRobin()) {
							winningPlayers.add(p);
							winnerObj = p.getObjectId();
							setItemsToWinner(droppedItems, winnerObj);
							genesis = p;
							break;
						}
					}
					break;
				case FREEFORALL:
					winningPlayers = groupMembers;
					break;
				case LEADER:
					Player leader = player.isInGroup2() ? player.getPlayerGroup2().getLeaderObject() : player
						.getPlayerAlliance2().getLeaderObject();
					winningPlayers.add(leader);
					winnerObj = leader.getObjectId();
					setItemsToWinner(droppedItems, winnerObj);
					
					genesis = leader;
					break;
			}

			for (Player member : winningPlayers) {
				dropMembers.add(member.getObjectId());
				dropPlayers.add(member);
			}
			DropNpc dropNpc = new DropNpc(npcObjId);
			dropRegistrationMap.put(npcObjId, dropNpc);
			dropNpc.setPlayersObjectId(dropMembers);
			dropNpc.setInRangePlayers(groupMembers);
			dropNpc.setGroupSize(groupMembers.size());
		}
		else {
			List<Integer> singlePlayer = new ArrayList<Integer>();
			singlePlayer.add(player.getObjectId());
			dropPlayers.add(player);
			dropRegistrationMap.put(npcObjId, new DropNpc(npcObjId));
			dropRegistrationMap.get(npcObjId).setPlayersObjectId(singlePlayer);
		}

		// Drop rate from NPC can be boosted by Spiritmaster Erosion skill
		float boostDropRate = npc.getGameStats().getStat(StatEnum.BOOST_DROP_RATE, 100).getCurrent() / 100f;

		//Drop rate can be boosted by player buff too
		boostDropRate += genesis.getGameStats().getStat(StatEnum.DR_BOOST, 0).getCurrent() / 100f;

		// Some personal drop boost
		// EoR 10% Boost drop rate
		boostDropRate += genesis.getCommonData().getCurrentReposteEnergy() > 0 ? 0.1f : 0;
		// EoS 5% Boost drop rate
		boostDropRate += genesis.getCommonData().getCurrentSalvationPercent() > 0 ? 0.05f : 0;
		// Deed to Palace 5% Boost drop rate
		boostDropRate += genesis.getActiveHouse() != null ? genesis.getActiveHouse().getHouseType().equals(HouseType.PALACE) ? 0.05f : 0 : 0;
		// Hmm.. 169625013 have boost drop rate 5% info but no such desc on buff
		
		// can be exploited on duel with Spiritmaster Erosion skill
		boostDropRate += genesis.getGameStats().getStat(StatEnum.BOOST_DROP_RATE, 100).getCurrent() / 100f - 1;

		float dropRate = genesis.getRates().getDropRate() * boostDropRate * dropChance / 100F;

		if (npcDrop != null) {
			index = npcDrop.dropCalculator(droppedItems, index, dropRate, genesis.getRace(), groupMembers);
		}

		// Updating current dropMap
		currentDropMap.put(npcObjId, droppedItems);

		index = QuestService.getQuestDrop(droppedItems, index, npc, groupMembers, genesis);

		if (EventsConfig.ENABLE_EVENT_SERVICE) {
			boolean isNpcQuest = npc.getAi2().getName().equals("quest_use_item");
			//if npc ai == quest_use_item it will be always excluded from event drops
			//also check if npc must be excluded due to global npc restrictions
			if (!isNpcQuest && !hasGlobalNpcExclusions(npc)) {
				List<EventTemplate> activeEvents = EventClientService.getInstance().getActiveEvents();
				for (EventTemplate eventTemplate : activeEvents) {
					if (eventTemplate.getEventDrops() == null) {
						continue;
					}
					//instances with world drop type == None must not have global drops (example Arenas)
					if (npc.getWorldDropType().equals(WorldDropType.NONE)) {
						continue;
					}

					List<GlobalRule> eventDropRules = eventTemplate.getEventDrops().getAllRules();

					for (GlobalRule rule : eventDropRules) {
						if (rule.getGlobalRuleItems() == null) {
							continue;
						}

						//if getGlobalRuleNpcs() != null means drops are for specified npcs (like named drops) 
						//so the following restrictions will be ignored
						if (rule.getGlobalRuleNpcs() == null) {
							//EXCLUSIONS:
							//siege spawns, base spawns, rift spawns and vortex spawns must not have drops 
							if (npc.getSpawn() instanceof SiegeSpawnTemplate || npc.getSpawn() instanceof RiftSpawnTemplate 
								|| npc.getSpawn() instanceof VortexSpawnTemplate || npc.getSpawn() instanceof BaseSpawnTemplate) 
								continue;
							//if npc level ==1 means missing stats, so better exclude it from drops
							if (!isChest && npc.getLevel() < 2)  {
								continue;
							}
							//if abyss type npc != null or npc is chest, the npc will be excluded from drops
							if ((!isChest && npc.getAbyssNpcType() != AbyssNpcType.NONE) || isChest)  {
								continue;
							}
						}

						float chance = rule.getChance();
						//if fixed_chance == true means all mobs will have the same base chance (npcRating and npcRank will be excluded from calculation)
						if (!rule.isFixedChance())
							chance *= getRankModifier(npc) * getRatingModifier(npc);
						//add drop rate multiplier
						float percent = chance * dropRate; 
						if (Rnd.get() * 100 > percent) {
							continue;
						}

						if (!DropConfig.DISABLE_DROP_REDUCTION && ((isChest && npc.getLevel() != 1 || !isChest)) && !noReductionMaps.contains(npc.getWorldId())) {
							if ((player.getLevel() - npc.getLevel()) >= 10 && !rule.getNoReduction()) 
								continue;
						}
						if (!checkRestrictionRace(rule, player))
							continue;
						if (!checkGlobalRuleMaps(rule, npc))
							continue;
						if (!checkGlobalRuleWorlds(rule, npc))
							continue;
						if (!checkGlobalRuleRatings (rule, npc))
							continue;
						if (!checkGlobalRuleRaces (rule, npc))
							continue;
						if (!checkGlobalRuleTribes (rule, npc))
							continue;
						if (!checkGlobalRuleZones (rule, npc))
							continue;
						if (!checkGlobalRuleNpcs (rule, npc))
							continue;
						if (!checkGlobalRuleNpcGroups(rule, npc)) //drop group from npc_templates
							continue;
						//not used anymore, converted into Ids during Load Static Data
						//if (!checkGlobalRuleNpcNames (rule, npc))
						//	continue;
						if (checkGlobalRuleExcludedNpcs (rule, npc))
							continue;
						List<Integer> alloweditems = getAllowedItems (rule, npc, player);
						if (alloweditems.size() == 0)
							continue;

					   if (rule.isDropEachMember() && (player.isInGroup2() || player.isInAlliance2())) {
						  for (Player member : winningPlayers) {
							 for (int itemListed : alloweditems) {
								DropItem dropitem = new DropItem(new Drop(itemListed, 1, 1, 100, false));
								dropitem.setCount(getItemCount(itemListed, rule, npc));
								dropitem.setIndex(index++);
								dropitem.setPlayerObjId(member.getObjectId());
								dropitem.setWinningPlayer(member);
								dropitem.isDistributeItem(true);
								droppedItems.add(dropitem);
							 }
						  }
					   }
						else {
							for (int itemListed : alloweditems) {
								droppedItems.add(regDropItem(index++, winnerObj, npcObjId, itemListed, getItemCount(itemListed, rule, npc)));
							}
						}
					}
				}
			}
		}
		
		if (DropConfig.ENABLE_GLOBAL_DROPS) {
			boolean isNpcQuest = npc.getAi2().getName().equals("quest_use_item");
			GlobalDropData globalDrops = DataManager.GLOBAL_DROP_DATA;
			List<GlobalRule> globalrules =  globalDrops.getAllRules();
			//if npc ai == quest_use_item it will be always excluded from global drops
			if (!isNpcQuest && !hasGlobalNpcExclusions(npc)) {
				for (GlobalRule rule : globalrules) {
					if (rule.getGlobalRuleItems() == null) {
						continue;
					}
					//instances with world drop type == None must not have global drops (example Arenas)
					if (npc.getWorldDropType().equals(WorldDropType.NONE)) {
						continue;
					}

					//if getGlobalRuleNpcs() != null means drops are for specified npcs (like named drops) 
					//so the following restrictions will be ignored
					if (rule.getGlobalRuleNpcs() == null) {
						//EXCLUSIONS:
						//siege spawns, base spawns, rift spawns and vortex spawns must not have drops 
						if (npc.getSpawn() instanceof SiegeSpawnTemplate || npc.getSpawn() instanceof RiftSpawnTemplate 
							|| npc.getSpawn() instanceof VortexSpawnTemplate || npc.getSpawn() instanceof BaseSpawnTemplate) 
							continue;
						//if npc level ==1 means missing stats, so better exclude it from drops
						if (!isChest && npc.getLevel() < 2)  {
							continue;
						}
						//if abyss type npc != null or npc is chest, the npc will be excluded from drops
						if ((!isChest && npc.getAbyssNpcType() != AbyssNpcType.NONE) || isChest)  {
							continue;
						}
					}

					float chance = rule.getChance();
					//if fixed_chance == true means all mobs will have the same base chance (npcRating and npcRank will be excluded from calculation)
					if (!rule.isFixedChance())
						chance *= getRankModifier(npc) * getRatingModifier(npc);
					//add drop rate multiplier
					float percent = chance * dropRate; 
					if (Rnd.get() * 100 > percent) {
						continue;
					}

					if (!DropConfig.DISABLE_DROP_REDUCTION && ((isChest && npc.getLevel() != 1 || !isChest)) && !noReductionMaps.contains(npc.getWorldId())) {
						if ((player.getLevel() - npc.getLevel()) >= 10 && !rule.getNoReduction()) 
							continue;
					}
					if (!checkRestrictionRace(rule, player))
						continue;
					if (!checkGlobalRuleMaps(rule, npc))
						continue;
					if (!checkGlobalRuleWorlds(rule, npc))
						continue;
					if (!checkGlobalRuleRatings (rule, npc))
						continue;
					if (!checkGlobalRuleRaces (rule, npc))
						continue;
					if (!checkGlobalRuleTribes (rule, npc))
						continue;
					if (!checkGlobalRuleZones (rule, npc))
						continue;
					if (!checkGlobalRuleNpcs (rule, npc))
						continue;
					if (!checkGlobalRuleNpcGroups(rule, npc)) //drop group from npc_templates
						continue;
					//not used anymore, converted into Ids during Load Static Data
					//if (!checkGlobalRuleNpcNames (rule, npc))
					//	continue;
					if (checkGlobalRuleExcludedNpcs (rule, npc))
						continue;
					List<Integer> alloweditems = getAllowedItems (rule, npc, player);
					if (alloweditems.size() == 0)
						continue;

				   if (rule.isDropEachMember() && (player.isInGroup2() || player.isInAlliance2())) {
					  for (Player member : winningPlayers) {
						 for (int itemListed : alloweditems) {
							DropItem dropitem = new DropItem(new Drop(itemListed, 1, 1, 100, false));
							dropitem.setCount(getItemCount(itemListed, rule, npc));
							dropitem.setIndex(index++);
							dropitem.setPlayerObjId(member.getObjectId());
							dropitem.setWinningPlayer(member);
							dropitem.isDistributeItem(true);
							droppedItems.add(dropitem);
						 }
					  }
				   }
					else {
						for (int itemListed : alloweditems) {
							droppedItems.add(regDropItem(index++, winnerObj, npcObjId, itemListed, getItemCount(itemListed, rule, npc)));
						}
					}
				}
			}
		}

		if (npc.getPosition().isInstanceMap()) {
			WorldActionService.getInstance().onDropRegistered(npc);
		}
		npc.getAi2().onGeneralEvent(AIEventType.DROP_REGISTERED);

		for (Player p : dropPlayers) {
			PacketSendUtility.sendPacket(p, new SM_LOOT_STATUS(npcObjId, 0));
		}

		DropService.getInstance().scheduleFreeForAll(npcObjId);
	}

	public void setItemsToWinner(Set<DropItem> droppedItems, Integer obj) {
		for (DropItem dropItem : droppedItems) {
			if (!dropItem.getDropTemplate().isEachMember()) {
			   if (obj == 0)
				  dropItem.getPlayerObjIds().clear();
			   else
				  dropItem.setPlayerObjId(obj);
			}
		}
	}

	public DropItem regDropItem(int index, int playerObjId, int objId, int itemId, long count) {
		DropItem item = new DropItem(new Drop(itemId, 1, 1, 100, false));
		item.setPlayerObjId(playerObjId);
		item.setNpcObj(objId);
		item.setCount(count);
		item.setIndex(index);
		return item;
	}

	/**
	 * @return dropRegistrationMap
	 */
	public Map<Integer, DropNpc> getDropRegistrationMap() {
		return dropRegistrationMap;
	}

	/**
	 * @return currentDropMap
	 */
	public Map<Integer, Set<DropItem>> getCurrentDropMap() {
		return currentDropMap;
	}

	public static DropRegistrationService getInstance() {
		return SingletonHolder.instance;
	}

	private boolean hasGlobalNpcExclusions (Npc npc) {
		for (GlobalExclusion gde : DataManager.GLOBAL_EXCLUSION_DATA.getGlobalExclusions()) {
			if (gde.getNpcIds() != null && gde.getNpcIds().contains(npc.getNpcId()) ||
				gde.getNpcNames() != null && gde.getNpcNames().contains(npc.getName()) ||
				gde.getNpcTemplateTypes() != null &&  gde.getNpcTemplateTypes().contains(npc.getNpcTemplateType())	||
				gde.getNpcTribes() != null && npc.getTribe() != null && gde.getNpcTribes().contains(npc.getTribe()) ||
				gde.getNpcAbyssTypes() != null && gde.getNpcAbyssTypes().contains(npc.getAbyssNpcType()))
				return true;
		}
		return false;
	}

	private boolean checkRestrictionRace (GlobalRule rule, Player player) {
	  if (rule.getRestrictionRace() != null) {
		 if (player.getRace() == Race.ASMODIANS && rule.getRestrictionRace().equals(GlobalRule.RestrictionRace.ELYOS)
				 || player.getRace() == Race.ELYOS && rule.getRestrictionRace().equals(GlobalRule.RestrictionRace.ASMODIANS))
			return false;
	  }
	  return true;
   }

	private boolean checkGlobalRuleMaps (GlobalRule rule, Npc npc) {
		if (rule.getGlobalRuleMaps() != null) {
			boolean stepCheck= false;
			for (GlobalDropMap gdMap : rule.getGlobalRuleMaps().getGlobalDropMaps()) {
				if (gdMap.getMapId() == npc.getPosition().getMapId()) {
					stepCheck = true;
					break;
				}	
			}	
			return stepCheck;
		}
		return true;
	}
	
	private boolean checkGlobalRuleWorlds (GlobalRule rule, Npc npc) {
		if (rule.getGlobalRuleWorlds() != null) {
			boolean	stepCheck= false;
			for (GlobalDropWorld gdWorld : rule.getGlobalRuleWorlds().getGlobalDropWorlds()) {
				if (gdWorld.getWorldDropType().equals(npc.getWorldDropType())) {
					stepCheck = true;
					break;
				}	
			}	
			return stepCheck;
		}
		return true;
	}

	private boolean checkGlobalRuleRatings (GlobalRule rule, Npc npc) {
		if (rule.getGlobalRuleRatings() != null) {
			boolean stepCheck= false;
			for (GlobalDropRating gdRating : rule.getGlobalRuleRatings().getGlobalDropRatings()) {
				if (gdRating.getRating().equals(npc.getRating())) {
					stepCheck = true;
					break;
				}	
			}	
			return stepCheck;
		}
		return true;
	}

	private boolean checkGlobalRuleRaces (GlobalRule rule, Npc npc) {
		if (rule.getGlobalRuleRaces() != null) {
			boolean stepCheck= false;
			for (GlobalDropRace gdRace : rule.getGlobalRuleRaces().getGlobalDropRaces()) {
				if (gdRace.getRace().equals(npc.getRace())) {
					stepCheck = true;
					break;
				}	
			}	
			return stepCheck;
		}
		return true;
	}

	private boolean checkGlobalRuleTribes (GlobalRule rule, Npc npc) {
		if (rule.getGlobalRuleTribes() != null) {
			boolean stepCheck= false;
			for (GlobalDropTribe gdTribe : rule.getGlobalRuleTribes().getGlobalDropTribes()) {
				if (gdTribe.getTribe().equals(npc.getTribe())) {
					stepCheck = true;
					break;
				}	
			}	
			return stepCheck;
		}
		return true;
	}
	
	private boolean checkGlobalRuleZones (GlobalRule rule, Npc npc) {
		if (rule.getGlobalRuleZones() != null) {
			boolean stepCheck= false;
			for (GlobalDropZone gdZone : rule.getGlobalRuleZones().getGlobalDropZones()) {
				if (npc.isInsideZone(ZoneName.get(gdZone.getZone()))) {
					stepCheck = true;
					break;
				}	
			}	
			return stepCheck;
		}
		return true;
	}

	private boolean checkGlobalRuleNpcs (GlobalRule rule, Npc npc) {
		if (rule.getGlobalRuleNpcs() != null) {
			boolean stepCheck= false;
			for (GlobalDropNpc gdNpc : rule.getGlobalRuleNpcs().getGlobalDropNpcs()) {
				if (gdNpc.getNpcId() == npc.getNpcId()) {
					stepCheck = true;
					break;
				}	
			}	
			return stepCheck;
		}
		return true;
	}

		private boolean checkGlobalRuleNpcGroups (GlobalRule rule, Npc npc) {
				if (rule.getGlobalRuleNpcGroups() != null) {
					boolean	stepCheck= false;
					for (GlobalDropNpcGroup gdGroup : rule.getGlobalRuleNpcGroups().getGlobalDropNpcGroups()) {
						if (gdGroup.getGroup().equals(npc.getGroupDrop())) {
							stepCheck = true;
							break;
						}	
					}	
					return stepCheck;
				}
				return true;
			}
		
	//not used anymore, converted into npc Ids during Load Static Data
	/**
	private boolean checkGlobalRuleNpcNames (GlobalRule rule, Npc npc) {
		if (rule.getGlobalRuleNpcNames() != null) {
			boolean stepCheck= false;
			for (GlobalDropNpcName gdNpcName : rule.getGlobalRuleNpcNames().getGlobalDropNpcNames()) {
				if (gdNpcName.getFunction().equals(StringFunction.CONTAINS)
						&& npc.getName().toLowerCase().contains(gdNpcName.getValue().toLowerCase()))
						stepCheck = true;
				if (gdNpcName.getFunction().equals(StringFunction.END_WITH)
						&& npc.getName().toLowerCase().endsWith(gdNpcName.getValue().toLowerCase()))
						stepCheck = true;
				if (gdNpcName.getFunction().equals(StringFunction.START_WITH)
						&& npc.getName().toLowerCase().startsWith(gdNpcName.getValue().toLowerCase()))
						stepCheck = true;
				if (gdNpcName.getFunction().equals(StringFunction.EQUALS)
					&& npc.getName().toLowerCase().equals(gdNpcName.getValue().toLowerCase()))
					stepCheck = true;
			}	
			return stepCheck;
		}
		return true;
	}
	**/
	private boolean checkGlobalRuleExcludedNpcs (GlobalRule rule, Npc npc) {
		boolean stepCheck= false;
		if (rule.getGlobalRuleExcludedNpcs() != null) {
			for (GlobalDropExcludedNpc gdExcludedNpc : rule.getGlobalRuleExcludedNpcs().getGlobalDropExcludedNpcs()) {
				if (gdExcludedNpc.getNpcId() == npc.getNpcId()) {
					stepCheck = true;
					break;
				}	
			}	
		}
		return stepCheck;
	}

	private List<Integer> getAllowedItems (GlobalRule rule, Npc npc, Player player) {
		List<Integer> alloweditems = new ArrayList<Integer>();
		List<Integer> droppeditems = new ArrayList<Integer>();
		for (GlobalDropItem globalItem : rule.getGlobalRuleItems().getGlobalDropItems()) {
			//check for prevent different race drops 
			if (player.getRace() == Race.ASMODIANS && globalItem.getItemTemplate().getRace().equals(Race.ELYOS) || 
				player.getRace() == Race.ELYOS && globalItem.getItemTemplate().getRace().equals(Race.ASMODIANS)) {
				continue;
			}
			int diff = npc.getLevel() - globalItem.getItemTemplate().getLevel();
			if (diff >= rule.getMinDiff() && diff <= rule.getMaxDiff()) {
				alloweditems.add(globalItem.getId());
			}
		}
		if (alloweditems.size() >= 1) {
			for (int i = 0; i < rule.getMaxDropRule(); i++) {
				int rndIndex=Rnd.get(0, alloweditems.size() - 1);
				droppeditems.add(alloweditems.get(rndIndex));
				alloweditems.remove(rndIndex);
				if (alloweditems.size() == 0)
					break;
			}	
		}
		return droppeditems;
	}

	private long getItemCount (int itemId, GlobalRule rule, Npc npc) {
		long count = 1;
		if (itemId == 182400001)
			count = rule.getMaxCount() >1 ? Rnd.get((int)(rule.getMinCount() * npc.getLevel() * getRatingModifier(npc)),(int) (rule.getMaxCount() * npc.getLevel() * getRatingModifier(npc) * npc.getHpGauge())) : (int) (rule.getMinCount() * npc.getLevel() * getRatingModifier(npc) * npc.getHpGauge());
		else
			count = rule.getMaxCount() >1 ? Rnd.get((int)rule.getMinCount(), (int) rule.getMaxCount()) : rule.getMinCount();
		return count;
	}
	private float getRankModifier(Npc npc) {
		//Rank modifier : NOVICE:0.5f, DISCIPLINED:1f, SEASONED:1.5f, EXPERT:2f, VETERAN:2.5f, MASTER:3f;
		float rankModifier = 1f;
		if (npc.getRank()!= null) {
			if (npc.getRank().equals(NpcRank.NOVICE))
				rankModifier =0.5f;
			else if (npc.getRank().equals(NpcRank.DISCIPLINED))
				rankModifier =1f;
			else if (npc.getRank().equals(NpcRank.SEASONED))
				rankModifier =1.5f;
			else if (npc.getRank().equals(NpcRank.EXPERT))
				rankModifier =2f;
			else if (npc.getRank().equals(NpcRank.VETERAN))
				rankModifier =2.5f;
			else if (npc.getRank().equals(NpcRank.MASTER))
				rankModifier =3f;
		}
		return rankModifier;
	}
	
	private float getRatingModifier(Npc npc) {
		//Rating modifier: JUNK: 0.5f, NORMAL:1, ELITE:1.5f, HERO:2f, LEGENDARY:2.2f;
		float ratingModifier = 1f;
		if (npc.getRating() != null) {
			if (npc.getRating().equals(NpcRating.JUNK))
				ratingModifier =0.5f;
			else if (npc.getRating().equals(NpcRating.NORMAL))
				ratingModifier =1f;
			else if (npc.getRating().equals(NpcRating.ELITE))
				ratingModifier =1.5f;
			else if (npc.getRating().equals(NpcRating.HERO))
				ratingModifier =2f;
			else if (npc.getRating().equals(NpcRating.LEGENDARY))
				ratingModifier =2.2f;
		}
		return ratingModifier;
	}
	
	private static class SingletonHolder {

		protected static final DropRegistrationService instance = new DropRegistrationService();
	}

}