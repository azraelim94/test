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
package org.lightning.digital.game.services;

import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.instance.services.InstanceService;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Gatherable;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticDoor;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;

/**
 * @author WeRn
 *
 */
public class WorldActionService {

	public void onPlayerLogin(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				InstanceService.onPlayerLogin(player);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				EventService.getInstance().onPlayerLogin(player);
				break;
		}
	}
	
	public void onPlayerLogOut(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onPlayerLogOut(player);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onPlayerLogOut(player);
				break;
		}
	}
	
	public void onBeforeSpawn(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onBeforeEnterInstance(player);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onBeforeEnterEvent(player);
				break;
		}
	}
	
	public void onEnterWorld(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				InstanceService.onEnterInstance(player);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onEnterEvent(player);
				break;
		}
	}
	
	public void onLeaveWorld(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				InstanceService.onLeaveInstance(player);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				if (!player.getPosition().isSpawned())
					return;
				player.getPosition().getWorldMapInstance().getEventHandler().onLeaveEvent(player);
				break;
		}
	}
	
	public void onOpenDoor(Player player, int doorId) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onOpenDoor(doorId);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onOpenDoor(doorId);
				break;
		}
	}
	
	public void onEnterZone(Player player, ZoneInstance zone) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onEnterZone(player, zone);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onEnterZone(player, zone);
				break;
		}
	}
	
	public void onLeaveZone(Player player, ZoneInstance zone) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onLeaveZone(player, zone);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onLeaveZone(player, zone);
				break;
		}
	}
	
	public void onEnterZone(Npc npc, ZoneInstance zone) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				npc.getPosition().getWorldMapInstance().getInstanceHandler().onEnterZone(npc, zone);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				npc.getPosition().getWorldMapInstance().getEventHandler().onEnterZone(npc, zone);
				break;
		}
	}
	
	public void onLeaveZone(Npc npc, ZoneInstance zone) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				npc.getPosition().getWorldMapInstance().getInstanceHandler().onLeaveZone(npc, zone);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				npc.getPosition().getWorldMapInstance().getEventHandler().onLeaveZone(npc, zone);
				break;
		}
	}
	
	public void onPlayMovieEnd(Player player, int movieId) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onPlayMovieEnd(player, movieId);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onPlayMovieEnd(player, movieId);
				break;
		}
	}
	
	public void onExit(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onExitInstance(player);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onExitEvent(player);
				break;
		}
	}
	
	public boolean onDie(Player player, Creature lastAttacker) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().onDie(player, lastAttacker);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().onDie(player, lastAttacker);
			default:
				return false;
		}
	}
	
	public void onDie(Npc npc, Creature lastAttacker) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				npc.getPosition().getWorldMapInstance().getInstanceHandler().onDie(npc, lastAttacker);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				npc.getPosition().getWorldMapInstance().getEventHandler().onDie(npc, lastAttacker);
				break;
		}
	}
	
	public void onDropRegistered(Npc npc) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				npc.getPosition().getWorldMapInstance().getInstanceHandler().onDropRegistered(npc);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				npc.getPosition().getWorldMapInstance().getEventHandler().onDropRegistered(npc);
				break;
		}
	}
	
	public void onGather(Player player, Gatherable gatherable) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onGather(player, gatherable);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onGather(player, gatherable);
				break;
		}
	}
	
	public boolean canStartUseItem(Player player, Npc npc) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().canStartUseItem(player, npc);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().canStartUseItem(player, npc);
			default:
				return true;
		}
	}
	
	public void handleUseItemFinish(Player player, Npc npc) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				npc.getPosition().getWorldMapInstance().getInstanceHandler().handleUseItemFinish(player, npc);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				npc.getPosition().getWorldMapInstance().getEventHandler().handleUseItemFinish(player, npc);
				break;
		}
	}
	
	public boolean canUseSkill(Player player, Skill skill) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().canUseSkill(player, skill);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().canUseSkill(player, skill);
			default:
				return true;
		}
	}
	
	public boolean canUseItem(Player player, Item item) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().canUseItem(player, item);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().canUseItem(player, item);
			default:
				return true;
		}
	}
	
	public void onLeaveTeam(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onLeaveTeam(player);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onLeaveTeam(player);
				break;
		}
	}
	
	public boolean isInSameTeamOverriden(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().isInSameTeamOverriden();
			default:
				return false;
		}
	}
	
	public boolean isInSameTeam(Player p1, Player p2) {
		switch(p1.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return p1.getPosition().getWorldMapInstance().getEventHandler().isInSameTeam(p1, p2);
			default:
				return false;
		}
	}
	
	public boolean isSpeakingBetweenFactionsEnabled(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().isSpeakingBetweenFactionsEnabled();
			default:
				return false;
		}
	}
	
	public boolean isPlayerNameOverride(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().isPlayerNameOverride(player);
			default:
				return false;
		}
	}
	
	public boolean isPlayerNameOnKillOverride(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().isPlayerNameOnKillOverride(player);
			default:
				return false;
		}
	}
	
	public boolean isLegionNameOverride(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().isLegionNameOverride(player);
			default:
				return false;
		}
	}
	
	public boolean isTitleOverride(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().isTitleOverride(player);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().isTitleOverride(player);
			default:
				return false;
		}
	}
	
	public boolean isAbyssRankOverride(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().isAbyssRankOverride(player);
			default:
				return false;
		}
	}
	
	public boolean isApRewardOverride(Player killer, Player victim) {
		switch(victim.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return victim.getPosition().getWorldMapInstance().getEventHandler().isApRewardOverride(killer, victim);
			default:
				return false;
		}
	}
	
	public boolean isApLossOverride(Player killer, Player victim) {
		switch(victim.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return victim.getPosition().getWorldMapInstance().getEventHandler().isApLossOverride(killer, victim);
			default:
				return false;
		}
	}
	
	public boolean isMorphOverride(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().isMorphOverride(player);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().isMorphOverride(player);
			default:
				return false;
		}
	}
	
	public String getPlayerName(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getPlayerName(player);
			default:
				return player.getName();
		}
	}
	
	public String getPlayerNameOnKill(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getPlayerNameOnKill(player);
			default:
				return player.getName();
		}
	}
	
	public String getLegionName(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getLegionName(player);
			default:
				return player.getLegion().getLegionName();
		}
	}
	
	public int getTitleId(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().getTitleId(player);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getTitleId(player);
			default:
				return player.getCommonData().getTitleId();
		}
	}
	
	public int getAbyssRank(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getAbyssRank(player);
			default:
				return player.getAbyssRank().getRank().getId();
		}
	}
	
	public int getApReward(Player killer, Player victim) {
		switch(victim.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return victim.getPosition().getWorldMapInstance().getEventHandler().getApReward(killer, victim);
			default:
				return 0;
		}
	}
	
	public int getApLoss(Player killer, Player victim) {
		switch(victim.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return victim.getPosition().getWorldMapInstance().getEventHandler().getApLoss(killer, victim);
			default:
				return 0;
		}
	}
	
	public int getMorphId(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().getMorphId(player);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getMorphId(player);
			default:
				return 0;
		}
	}
	
	public void onSeeVisibleObject(Player player, VisibleObject object) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().onSeeVisibleObject(player, object);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onSeeVisibleObject(player, object);
				break;
		}
	}
	
	public float getItemUseCooldownRate(Player player, ItemTemplate template) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().getItemUseCooldownRate(template);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getItemUseCooldownRate(template);
			default:
				return 1f;
		}
	}
	
	public float getSkillUseCooldownRate(Player player, SkillTemplate template) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().getSkillUseCooldownRate(player, template);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getSkillUseCooldownRate(player, template);
			default:
				return 1f;
		}
	}
	
	public int getEffectDuration(Player player, Effect effect) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().getEffectDuration(player, effect);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getEffectDuration(player, effect);
			default:
				return 0;
		}
	}
	
	public boolean canUseWindstream(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().canUseWindstream(player);
			default:
				return true;
		}
	}
	
	public boolean handleChatMessage(Player player, String message) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().handleChatMessage(player, message);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().handleChatMessage(player, message);
			default:
				return false;
		}
	}
	
	public void onAddAp(Player player, int value) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onAddAp(player, value);
				break;
		}
	}
	
	public void onHeal(Player effector, Player effected, int value) {
		switch(effector.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				effector.getPosition().getWorldMapInstance().getEventHandler().onHeal(effector, effected, value);
				break;
		}
	}
	
	public boolean canSummonAttack(Player player, Summon summon) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().canSummonAttack(player, summon);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().canSummonAttack(player, summon);
			default:
				return true;
		}
	}
	
	public boolean canSummonCastspell(Player player, Summon summon) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().canSummonCastspell(player, summon);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().canSummonCastspell(player, summon);
			default:
				return true;
		}
	}
	
	public boolean canSummonCommand(Player player, Summon summon) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().canSummonCommand(player, summon);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().canSummonCommand(player, summon);
			default:
				return true;
		}
	}
	
	public boolean canShowBrand(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().canShowBrand(player);
			default:
				return true;
		}
	}
	
	public void onAttack(Creature attacked, Creature attacker, int damage) {
		switch(attacker.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				attacker.getPosition().getWorldMapInstance().getInstanceHandler().onAttack(attacked, attacker, damage);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				attacker.getPosition().getWorldMapInstance().getEventHandler().onAttack(attacked, attacker, damage);
				break;
		}
	}
	
	public void onAggro(Npc npc) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				npc.getPosition().getWorldMapInstance().getInstanceHandler().onAggro(npc);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				npc.getPosition().getWorldMapInstance().getEventHandler().onAggro(npc);
				break;
		}
	}
	
	public void onApplyEffect(Creature effector, Creature effected, int skillId) {
		switch(effected.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				effected.getPosition().getWorldMapInstance().getInstanceHandler().onApplyEffect(effector, effected,skillId);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				effected.getPosition().getWorldMapInstance().getEventHandler().onApplyEffect(effector, effected,skillId);
				break;
		}
	}
	
	public void onEndEffect(Creature effector, Creature effected, int skillId) {
		switch(effected.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				effected.getPosition().getWorldMapInstance().getInstanceHandler().onEndEffect(effector, effected,skillId);
				break;
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				effected.getPosition().getWorldMapInstance().getEventHandler().onEndEffect(effector, effected,skillId);
				break;
		}
	}
	
	public TribeClass getTribe(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().getTribe(player);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().getTribe(player);
			default:
				return null;
		}
	}
	
	public byte getNpcLevel(Npc npc) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return npc.getPosition().getWorldMapInstance().getInstanceHandler().getNpcLevel(npc);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return npc.getPosition().getWorldMapInstance().getEventHandler().getNpcLevel(npc);
			default:
				return 65;
		}
	}
	
	public boolean canActionItems(Player player, Item item, int eventId) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().canActionItems(player, item, eventId);
			default:
				return false;
		}
	}
	
	public void actionItems(Player player, Item item, int eventId) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().actionItems(player, item, eventId);
				break;
		}
	}
	
	public void onPortalDialog(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onPortalDialog();
				break;
		}
	}
	
	public boolean canFly(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().canFly();
			default:
				return false;
		}
	}
	
	public boolean onRevive(Player player, int skillId) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				return player.getPosition().getWorldMapInstance().getInstanceHandler().onRevive(player);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().onRevive(player, skillId);
			default:
				return false;
		}
	}
	
	public boolean canOpenDoor(Player player, StaticDoor door) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case NORMAL:
				player.getPosition().getWorldMapInstance().getInstanceHandler().canOpenDoor(door);
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return player.getPosition().getWorldMapInstance().getEventHandler().canOpenDoor(door);
			default:
				return false;
		}
	}
	
	public void onEvent(Npc npc, Object... args) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				npc.getPosition().getWorldMapInstance().getEventHandler().onEvent(args);
				break;
		}
	}
	
	public void onEnterRestZone(Npc npc) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				npc.getPosition().getWorldMapInstance().getEventHandler().onEnterRestZone(npc);
				break;
		}
	}
	
	public void onAFK(Player player) {
		switch(player.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				player.getPosition().getWorldMapInstance().getEventHandler().onAFK(player);
				break;
		}
	}
	
	public boolean canUseHealEffect(Npc npc, Skill skill) {
		switch(npc.getPosition().getWorldMapInstance().getInstanceType()) {
			case FFA:
			case PVP:
			case TVT:
			case LEGION_WAR:
			case PEACE:
				return npc.getPosition().getWorldMapInstance().getEventHandler().canUseHealEffect(npc, skill);
			default:
				return false;
		}
	}
	
    public static WorldActionService getInstance() {
        return SingletonHolder.instance;
    }
    
    private static final class SingletonHolder {
        protected static final WorldActionService instance = new WorldActionService();
    }
}
