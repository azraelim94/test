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
package org.lightning.digital.game.engines.instance.handler;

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
import org.lightning.digital.game.model.instance.StageList;
import org.lightning.digital.game.model.instance.StageType;
import org.lightning.digital.game.model.instance.instancereward.InstanceReward;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author ATracer
 */
public interface InstanceHandler {

	void onInstanceCreate(WorldMapInstance instance);
	
	void onStartInstanceDestroy();
	
	void onInstanceDestroy();

	void onPlayerLogin(Player player);

	void onPlayerLogOut(Player player);
	
	void onBeforeEnterInstance(Player player);

	void onEnterInstance(Player player);

	void onLeaveInstance(Player player);

	void onOpenDoor(int door);

	void onEnterZone(Player player, ZoneInstance zone);

	void onLeaveZone(Player player, ZoneInstance zone);
	
	void onEnterZone(Npc npc, ZoneInstance zone);
	
	void onLeaveZone(Npc npc, ZoneInstance zone);

	void onPlayMovieEnd(Player player, int movieId);
	
	void onExitInstance(Player player);

	void doReward(Player player);

	boolean onDie(Player player, Creature lastAttacker);

	void onStopTraining(Player player);
	
	void onDie(Npc npc, Creature lastAttacker);
	
	void onChangeStage(StageType type);
	
	void onChangeStageList(StageList list);
	
	StageType getStage();
	
	void onDropRegistered(Npc npc);
	
	void onGather(Player player, Gatherable gatherable);
	
	InstanceReward<?> getInstanceReward();
	
	boolean onPassFlyingRing(Player player, String flyingRing);
	
	boolean canStartUseItem(Player player, Npc npc);
	
	void handleUseItemFinish(Player player, Npc npc);
	
	boolean canUseSkill(Player player, Skill skill);
	
	boolean canUseItem(Player player, Item item);
	
	void onLeaveTeam(Player player);
	
	boolean isTitleOverride(Player player);
	
	boolean isMorphOverride(Player player);
	
	int getTitleId(Player player);
	
	int getMorphId(Player player);
	
	void onSeeVisibleObject(Player player, VisibleObject object);
	
	float getItemUseCooldownRate(ItemTemplate template);
	
	float getSkillUseCooldownRate(Player player, SkillTemplate template);
	
	int getEffectDuration(Player player, Effect effect);
	
	boolean canUseWindstream(Player player);

	boolean handleChatMessage(Player player, String message);
	
	boolean canSummonAttack(Player owner, Summon summon);
	
	boolean canSummonCastspell(Player owner, Summon summon);
	
	boolean canSummonCommand(Player owner, Summon summon);
	
	boolean canShowBrand(Player player);

	void onAttack(Creature attacked, Creature attacker, int damage);

	void onAggro(Npc npc);

	void onApplyEffect(Creature effector, Creature effected, int skillId);

	void onEndEffect(Creature effector, Creature effected, int skillId);
	
	void onRegisterOnEvent(Player player);
		
	TribeClass getTribe(Player player);
	
	byte getNpcLevel(Npc npc);
	
	void onPortalDialog();
	
	boolean canFly();

	boolean onRevive(Player player);
	
	boolean onReviveItem(Player player);

	boolean onReviveRebirth(Player player);

	boolean onReviveSkills(Player player);
	
	boolean onReviveDistanceSkills(Player player, Creature healer);
	
	boolean canOpenDoor(StaticDoor door);
}