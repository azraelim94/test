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
package org.lightning.digital.game.handlers.adminCommands;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.configs.main.DropConfig;
import org.lightning.digital.game.configs.main.EventsConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.GlobalDropData;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.drop.Drop;
import org.lightning.digital.game.model.drop.DropGroup;
import org.lightning.digital.game.model.drop.NpcDrop;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.event.EventTemplate;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropExcludedNpc;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropItem;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropMap;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropNpc;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropRace;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropRating;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropTribe;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropWorld;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropZone;
import org.lightning.digital.game.model.templates.globaldrops.GlobalExclusion;
import org.lightning.digital.game.model.templates.globaldrops.GlobalRule;
import org.lightning.digital.game.model.templates.globaldrops.GlobalRule.RestrictionRace;
import org.lightning.digital.game.model.templates.npc.AbyssNpcType;
import org.lightning.digital.game.model.templates.npc.NpcRank;
import org.lightning.digital.game.model.templates.npc.NpcRating;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.basespawns.BaseSpawnTemplate;
import org.lightning.digital.game.model.templates.spawns.riftspawns.RiftSpawnTemplate;
import org.lightning.digital.game.model.templates.spawns.siegespawns.SiegeSpawnTemplate;
import org.lightning.digital.game.model.templates.spawns.vortexspawns.VortexSpawnTemplate;
import org.lightning.digital.game.services.EventClientService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.models.WorldDropType;

import javolution.util.FastList;

/**
 * @author WeRn
 *
 */
@AdminCommandName("dropinfo")
public class DropInfoAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		Npc currentNpc = null;
		NpcDrop npcDrop = null;
		if (params.length > 0) {
			int npcId = Integer.parseInt(params[0]);
			NpcTemplate npcTemplate = DataManager.NPC_DATA.getNpcTemplate(npcId);
			if (npcTemplate == null){
				PacketSendUtility.sendMessage(player, "Incorrect npcId: "+ npcId);
				return;
			}
			npcDrop = npcTemplate.getNpcDrop();
		}
		else {
			VisibleObject visibleObject = player.getTarget();

			if (visibleObject == null) {
				PacketSendUtility.sendMessage(player, "You should target some NPC first !");
				return;
			}

			if (visibleObject instanceof Npc) {
				npcDrop = ((Npc)visibleObject).getNpcDrop();
				currentNpc = ((Npc)visibleObject);
			}
		}
		if (npcDrop == null){
			PacketSendUtility.sendMessage(player, "No drops for the selected NPC");
			return;
		}
		
		int count = 0;
		PacketSendUtility.sendMessage(player, "[Drop Info for the specified NPC]\n");
		for (DropGroup dropGroup: npcDrop.getDropGroup()){
			String maxItems = (DropConfig.DROP_ENABLE_SUPPORT_NEW_DROP_CATEGORY_CALCULATION && DropConfig.DROP_ENABLE_SUPPORT_NEW_NPCDROPS_FILES ? " MaxDropGroup: " + dropGroup.getMaxItems() : (dropGroup.isUseCategory() ?  " MaxDropGroup: 1": " MaxDropGroup: 99"));
			PacketSendUtility.sendMessage(player, "DropGroup: "+ dropGroup.getGroupName() + maxItems);
			for (Drop drop : dropGroup.getDrop()){
				PacketSendUtility.sendMessage(player, "[item:" + drop.getItemId() + "]" + "	Rate: " + drop.getChance());
				count ++;
			}
		}
		if (EventsConfig.ENABLE_EVENT_SERVICE) {
			PacketSendUtility.sendMessage(player, "Events Enabled");
		
			FastList<Integer> noReductionMaps = new FastList<Integer>();
			for (String zone : DropConfig.DISABLE_DROP_REDUCTION_IN_ZONES.split(",")) {
				noReductionMaps.add(Integer.parseInt(zone));
			}

			boolean isNpcQuest = currentNpc.getAi2().getName().equals("quest_use_item");
			boolean isNpcChest = currentNpc.getAi2().getName().equals("chest");

			//some exclusion from drops
			if (!isNpcQuest && !hasGlobalNpcExclusions(currentNpc)) {
				List<EventTemplate> activeEvents = EventClientService.getInstance().getActiveEvents();
				for (EventTemplate eventTemplate : activeEvents) {
					if (eventTemplate.getEventDrops() == null) {
						continue;
					}
					List<GlobalRule> eventDropRules = eventTemplate.getEventDrops().getAllRules();

					for (GlobalRule rule : eventDropRules) {
						if (rule.getGlobalRuleItems() == null) {
							continue;
						}
						//instances with world drop type == None must not have global drops (example Arenas)
						if (currentNpc.getWorldDropType().equals(WorldDropType.NONE)) {
							continue;
						}
						//if getGlobalRuleNpcs() != null means drops are for specified npcs (like named drops) 
						//so the following restrictions will be ignored
						if (rule.getGlobalRuleNpcs() == null) {
							//EXCLUSIONS:
							//siege spawns, base spawns, rift spawns and vortex spawns must not have drops 
							if (currentNpc.getSpawn() instanceof SiegeSpawnTemplate || currentNpc.getSpawn() instanceof RiftSpawnTemplate 
								|| currentNpc.getSpawn() instanceof VortexSpawnTemplate || currentNpc.getSpawn() instanceof BaseSpawnTemplate)   {
								continue;
							}
							//if npc level ==1 means missing stats, so better exclude it from drops
							if (!isNpcChest && currentNpc.getLevel() < 2)  {
								continue;
							}
							//if abyss type npc != null or npc is chest, the npc will be excluded from drops
							if ((!isNpcChest && currentNpc.getAbyssNpcType() != AbyssNpcType.NONE) || isNpcChest)  {
								continue;
							}
						}

						float chance = rule.getChance();
						//if fixed_chance == true means all mob will have the same base chance (npcRating and npcRank will be excluded from calculation)
						if (!rule.isFixedChance())
							chance *= getRankModifier(currentNpc) * getRatingModifier(currentNpc);

						if (!DropConfig.DISABLE_DROP_REDUCTION && ((isNpcChest && currentNpc.getLevel() != 1 || !isNpcChest)) && !noReductionMaps.contains(currentNpc.getWorldId())) {
							if ((player.getLevel() - currentNpc.getLevel()) >= 10 && !rule.getNoReduction()) 
								continue;
						}
						if (!checkRestrictionRace(rule, player))
							continue;
						if (!checkGlobalRuleMaps(rule, currentNpc))
							continue;
						if (!checkGlobalRuleWorlds(rule, currentNpc))
							continue;
						if (!checkGlobalRuleRatings (rule, currentNpc))
							continue;
						if (!checkGlobalRuleRaces (rule, currentNpc))
							continue;
						if (!checkGlobalRuleTribes (rule, currentNpc))
							continue;
						if (!checkGlobalRuleZones (rule, currentNpc))
							continue;
						if (!checkGlobalRuleNpcs (rule, currentNpc))
							continue;
						//not used anymore, converted into Ids during Load Static Data
						//if (!checkGlobalRuleNpcNames (rule, currentNpc))
						//	continue;
						if (checkGlobalRuleExcludedNpcs (rule, currentNpc))
							continue;
						List<Integer> alloweditems = getAllowedItems (rule, currentNpc);
						if (alloweditems.size() == 0)
							continue;

						PacketSendUtility.sendMessage(player, "EventDropGroup: "+ rule.getRuleName() + " MaxDropGroup: "+ rule.getMaxDropRule());

						for (Integer itemId : alloweditems){
							PacketSendUtility.sendMessage(player, "[item:" + itemId + "]" + "	Chance: " + chance );
							count ++;
						}
					}
				}
			}	
		}
		if (DropConfig.ENABLE_GLOBAL_DROPS) {
			PacketSendUtility.sendMessage(player, "GlobalDrops Enabled");
		
			FastList<Integer> noReductionMaps = new FastList<Integer>();
			for (String zone : DropConfig.DISABLE_DROP_REDUCTION_IN_ZONES.split(",")) {
				noReductionMaps.add(Integer.parseInt(zone));
			}

			boolean isNpcChest = currentNpc.getAi2().getName().equals("chest");
			boolean isNpcQuest = currentNpc.getAi2().getName().equals("quest_use_item");

			//if npc ai == quest_use_item it will be always excluded from global drops
			if (!isNpcQuest && !hasGlobalNpcExclusions(currentNpc)) {
				GlobalDropData globalDrops = DataManager.GLOBAL_DROP_DATA;
				List<GlobalRule> globalrules =  globalDrops.getAllRules();
				for (GlobalRule rule : globalrules) {
					if (rule.getGlobalRuleItems() == null) {
						continue;
					}
					//instances with world drop type == None must not have global drops (example Arenas)
					if (currentNpc.getWorldDropType().equals(WorldDropType.NONE)) {
						continue;
					}

					//if getGlobalRuleNpcs() != null means drops are for specified npcs (like named drops) 
					//so the following restrictions will be ignored
					if (rule.getGlobalRuleNpcs() == null) {
						//EXCLUSIONS:
						//siege spawns, base spawns, rift spawns and vortex spawns must not have drops 
						if (currentNpc.getSpawn() instanceof SiegeSpawnTemplate || currentNpc.getSpawn() instanceof RiftSpawnTemplate 
							|| currentNpc.getSpawn() instanceof VortexSpawnTemplate || currentNpc.getSpawn() instanceof BaseSpawnTemplate)   {
							continue;
						}
						//if npc level ==1 means missing stats, so better exclude it from drops
						if (!isNpcChest && currentNpc.getLevel() < 2)  {
							continue;
						}
						//if abyss type npc != null or npc is chest, the npc will be excluded from drops
						if ((!isNpcChest && currentNpc.getAbyssNpcType() != AbyssNpcType.NONE) || isNpcChest)  {
							continue;
						}
					}

					float chance = rule.getChance();
					//if fixed_chance == true means all mob will have the same base chance (npcRating and npcRank will be excluded from calculation)
					if (!rule.isFixedChance())
						chance *= getRankModifier(currentNpc) * getRatingModifier(currentNpc);

					if (!DropConfig.DISABLE_DROP_REDUCTION && ((isNpcChest && currentNpc.getLevel() != 1 || !isNpcChest)) && !noReductionMaps.contains(currentNpc.getWorldId())) {
						if ((player.getLevel() - currentNpc.getLevel()) >= 10 && !rule.getNoReduction()) 
							continue;
					}
					if (!checkRestrictionRace(rule, player))
						continue;
					if (!checkGlobalRuleMaps(rule, currentNpc))
						continue;
					if (!checkGlobalRuleWorlds(rule, currentNpc))
						continue;
					if (!checkGlobalRuleRatings (rule, currentNpc))
						continue;
					if (!checkGlobalRuleRaces (rule, currentNpc))
						continue;
					if (!checkGlobalRuleTribes (rule, currentNpc))
						continue;
					if (!checkGlobalRuleZones (rule, currentNpc))
						continue;
					if (!checkGlobalRuleNpcs (rule, currentNpc))
						continue;
					//not used anymore, converted into Ids during Load Static Data
					//if (!checkGlobalRuleNpcNames (rule, currentNpc))
					//	continue;
					if (checkGlobalRuleExcludedNpcs (rule, currentNpc))
						continue;
					List<Integer> alloweditems = getAllowedItems (rule, currentNpc);
					if (alloweditems.size() == 0)
						continue;

					PacketSendUtility.sendMessage(player, "GlobalDropGroup: "+ rule.getRuleName() + " MaxDropGroup: "+ rule.getMaxDropRule());

					for (Integer itemId : alloweditems){
						PacketSendUtility.sendMessage(player, "[item:" + itemId + "]" + "	Chance: " + chance );
						count ++;
					}
				}
			}
		}
		PacketSendUtility.sendMessage(player, count + " drops available for the selected NPC");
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
			if (player.getRace() == Race.ASMODIANS && rule.getRestrictionRace().equals(RestrictionRace.ELYOS) || 
				player.getRace() == Race.ELYOS && rule.getRestrictionRace().equals(RestrictionRace.ASMODIANS))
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
	//not used anymore, converted into Ids during Load Static Data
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

	private List<Integer> getAllowedItems (GlobalRule rule, Npc npc) {
		List<Integer> alloweditems = new ArrayList<Integer>();
		for (GlobalDropItem globalItem : rule.getGlobalRuleItems().getGlobalDropItems()) {
			int diff = npc.getLevel() - globalItem.getItemTemplate().getLevel();
			if (diff >= rule.getMinDiff() && diff <= rule.getMaxDiff()) {
				alloweditems.add(globalItem.getId());
			}
		}
		return alloweditems;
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

}
