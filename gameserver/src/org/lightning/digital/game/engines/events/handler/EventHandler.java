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
package org.lightning.digital.game.engines.events.handler;

import org.lightning.digital.game.engines.events.templates.CustomEvent;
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
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public interface EventHandler {

	void onEventCreate(WorldMapInstance instance);

	void onStartEventDestroy();
	
	void onEventDestroy();

	void onPlayerLogin(Player player);

	void onPlayerLogOut(Player player);
	
	void onBeforeEnterEvent(Player player);

	void onEnterEvent(Player player);

	void onLeaveEvent(Player player);

	void onOpenDoor(int door);

	void onEnterZone(Player player, ZoneInstance zone);
	
	void onLeaveZone(Player player, ZoneInstance zone);
	
	void onEnterZone(Npc npc, ZoneInstance zone);
	
	void onLeaveZone(Npc npc, ZoneInstance zone);

	void onPlayMovieEnd(Player player, int movieId);

	void onExitEvent(Player player);

	boolean onDie(Player player, Creature lastAttacker);
	
	void onDie(Npc npc, Creature lastAttacker);
	
	void onDropRegistered(Npc npc);
	
	void onGather(Player player, Gatherable gatherable);
	
	boolean canStartUseItem(Player player, Npc npc);
	
	void handleUseItemFinish(Player player, Npc npc);
	
	boolean canUseSkill(Player player, Skill skill);
	
	boolean canUseItem(Player player, Item item);
	
	void onLeaveTeam(Player player);
	
	boolean isInSameTeamOverriden();

	boolean isInSameTeam(Player p1, Player p2);
	
	boolean isSpeakingBetweenFactionsEnabled();
	
	boolean isPlayerNameOverride(Player player);
	
	boolean isPlayerNameOnKillOverride(Player player);
	
	boolean isLegionNameOverride(Player player);
	
	boolean isTitleOverride(Player player);
	
	boolean isAbyssRankOverride(Player player);
	
	boolean isApRewardOverride(Player killer, Player victim);
	
	boolean isApLossOverride(Player killer, Player victim);
	
	boolean isMorphOverride(Player player);

	String getPlayerName(Player player);
	
	String getPlayerNameOnKill(Player player);
	
	String getLegionName(Player player);
	
	int getTitleId(Player player);
	
	int getAbyssRank(Player player);
	
	int getApReward(Player killer, Player victim);
	
	int getApLoss(Player killer, Player victim);
	
	int getMorphId(Player player);
	
	void onSeeVisibleObject(Player player, VisibleObject object);
	
	float getItemUseCooldownRate(ItemTemplate template);
	
	float getSkillUseCooldownRate(Player player, SkillTemplate template);
	
	int getEffectDuration(Player player, Effect effect);

	boolean handleChatMessage(Player player, String message);
	
	void onAddAp(Player player, int value);
	
	void onHeal(Player effector, Player effected, int value);
	
	boolean canSummonAttack(Player owner, Summon summon);
	
	boolean canSummonCastspell(Player owner, Summon summon);
	
	boolean canSummonCommand(Player owner, Summon summon);
	
	void onAttack(Creature attacked, Creature attacker, int damage);

	void onAggro(Npc npc);

	void onApplyEffect(Creature effector, Creature effected, int skillId);

	void onEndEffect(Creature effector, Creature effected, int skillId);

	void onRegisterOnEvent(Player player);
		
	TribeClass getTribe(Player player);
	
	byte getNpcLevel(Npc npc);
	
	boolean canActionItems(Player player, Item item, int eventId);
	
	void actionItems(Player player, Item item, int eventId);
	
	void onPortalDialog();

	boolean onRevive(Player player, int skillId);
	
	boolean canOpenDoor(StaticDoor door);;
	
	VisibleObject spawnEventObject(int npcId, float x, float y, float z, byte heading, int respawnTime, int staticId);
	
	void onEvent(Object... args);
	
	void onEnterRestZone(Npc npc);
	
	void onAFK(Player player);
	
	boolean canUseHealEffect(Npc npc, Skill skill);

	void teleportToEventStart(Player player);
	
	CustomEvent getEventTemplate();
	
	void rewardWinner(Player player);
	
	void rewardLooser(Player player);
	
	void rewardDraw(Player player);
	
	void rewardLeaver(Player player);
}
