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
package org.lightning.digital.game.handlers.events;

import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.model.templates.item.actions.SkillUseAction;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.WorldPosition;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
@EventID(10300)
public class EscortBaseEventHandler extends GeneralEventHandler {

	//settings
	protected long PREPARE_DURATION_MS = 20 * 1000;
	protected long MAX_DURATION_MS = 30 * 60 * 1000;
	protected int WAGON_NPC_ID = 277238;
	protected String WAGON_WALKER_ID = "customeventescort";
	// event work vars
	protected long startTime = 0;
	protected boolean isStarted = false;
	protected boolean isFinished = false;
	protected List<Point> templatePoints = null;
	protected WorldPosition secondAttackerPos = null;

	@Override
	public void onRegisterOnEvent(Player player) {
		if (player.isInTeam()) {
			if (player.isInGroup2())
				super.setGroupTypeIfNot(player.getPlayerGroup2(), TeamType.AUTO_GROUP);
			else
				super.setAllianceTypeIfNot(player.getPlayerAlliance2(), TeamType.AUTO_ALLIANCE);
		}
	}

	@Override
	public void onEventCreate(WorldMapInstance inst) {
		super.onEventCreate(inst);
		this.startTime = System.currentTimeMillis();
		templatePoints = eventTemplate.getEntryPoints().getPoints();
		scheduleStart();
		scheduleEnd();
	}

	private void scheduleStart() {
		ThreadPoolManager.getInstance().schedule(() -> {
			
			isStarted = true;
			startTime = System.currentTimeMillis();
			announce("Ивент начался!");
			for (Npc npc : instance.getNpcs()) {
				npc.getSpawn().setWalkerId(WAGON_WALKER_ID);
				WalkManager.startWalking((NpcAI2) npc.getAi2());
			}
			for (Player player : instance.getPlayersInside()) {
				sendTimer(player);
				super.cancelRoot(player);
			}
			}, PREPARE_DURATION_MS);
	}

	private void scheduleEnd() {
		ThreadPoolManager.getInstance().schedule(() -> {
			isFinished = true;
			announce("Ивент завершён по таймеру!");
			for (Player player : instance.getPlayersInside()) {
				if (player.getLifeStats().isAlreadyDead())
					onRevive(player, 0);
				TeleportService2.teleportFromEvent(player);
			}
		}, MAX_DURATION_MS);
	}

	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		super.applyRoot(player);
		sendTimer(player);
		if (!isStarted)
			player.getEffectController().removeNoEventEffects();
		player.getCommonData().setDp(0);
		if (player.getEventSettings().getEventTeam() == EventTeam.GREEN) {
			TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Вы присоеденились к GREEN team.", "You joined the GREEN team.");
		}
		else if (player.getEventSettings().getEventTeam() == EventTeam.BLUE) {
			TranslationService.getInstance().sendColorMessage(player, Color.BLUE, "Вы присоеденились к BLUE team.", "You joined the BLUE team.");
		}
		if (isAttacker(player)) {
			TranslationService.getInstance().sendWhiteMessage(player,
					"[kvalue:1; Уничтожьте вражеский караван. Ивент завершится после уничтожения каравана, или по прибытию каравана в точку назначения. ;str]",
					"[kvalue:1; Kill enemies caravan. Event'll finish after caravan destroying or when caravan arrive ;str]");
		} else {
			TranslationService.getInstance().sendWhiteMessage(player,
					"[kvalue:1; Защитите ваш караван. Ивент завершится после уничтожения каравана, или по прибытию каравана в точку назначения. ;str]",
					"[kvalue:1; Protect your caravan. Event'll finish after caravan destroying or when caravan arrive ;str]");
		}
	}

	@Override
	public void onEvent(Object... args) {
		int arg = (Integer) args[0];
		if (arg == 1) { // wagon arrived
			announce("Один из караванщиков прибыл в точку назначения.",
					"One of caravan members arrived to destination point.");
			for (Player player : instance.getPlayersInside()) {
				if (!isAttacker(player))
					rewardForNpc(player, false);
				else {
					rewardForLose(player);
				}
			}
			checkForEnd();
		}
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		if (npc.getNpcId() == WAGON_NPC_ID) {
			announce("Один из караванщиков уничтожен.", "One of caravan members killed.");
			for (Player player : instance.getPlayersInside()) {
				if (isAttacker(player))
					rewardForNpc(player, true);
				else {
					rewardForLose(player);
				}
			}
			checkForEnd();
		}
	}

	@Override
	public boolean onDie(Player victim, Creature lastAttacker) {
		if (victim.getAggroList().getMostPlayerDamage() != null)
			lastAttacker = victim.getAggroList().getMostPlayerDamage();
		PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0,
				victim.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		if (lastAttacker instanceof Player) {
			Player killer = (Player) lastAttacker;
//			onPvpKill(victim, killer);
			if (Rnd.get(0, 100) <= 10) {
				for (Player member : killer.getCurrentTeam().getOnlineMembers())
					SkillEngine.getInstance().applyEffectDirectly(21924, member, member, 30000);
			}
		}
//		} else if (lastAttacker.getMaster() instanceof Player) {
//			Player killer = (Player) lastAttacker.getMaster();
////			onPvpKill(victim, killer);
//		}
		boolean showPacket = victim.hasResurrectBase() ? false : true;
		if (showPacket) {
			PacketSendUtility.sendPacket(victim, new SM_DIE(victim.canUseRebirthRevive(), victim.haveSelfRezItem(), 0, 8));
		}
		return true;
	}

	protected void rewardForNpc(Player player, boolean forKill) {
		if (forKill)
			TranslationService.getInstance().sendWhiteMessage(player, "Вы получаете награду за уничтожение повозки");
		else
			TranslationService.getInstance().sendWhiteMessage(player, "Вы получаете награду за прибытие повозки в точку назначения");
		BattlegroundRewardsService.getInstance().onReward(player, 11, ObjectStatus.WINNER);
	}
	
	private void rewardForLose(Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 11, ObjectStatus.LOOSER);
	}

	protected void checkForEnd() {
		if (getRestNpcsCount() == 0) {
			for (Player player : instance.getPlayersInside()) {
				if (player.getLifeStats().isAlreadyDead())
					onRevive(player, 0);
				if (player.isInGroup2())
					super.setGroupTypeIfNot(player.getPlayerGroup2(), TeamType.GROUP);
			}
			announce("Ивент завершен!", "Event finished!");
			ThreadPoolManager.getInstance().schedule(() -> {
				for (Player player : instance.getPlayersInside())
					TeleportService2.teleportFromEvent(player);
			}, 5000);
		}
	}

	protected int getRestNpcsCount() {
		int count = 0;
		for (Npc npc : instance.getNpcs(WAGON_NPC_ID)) {
			if (!npc.getLifeStats().isAlreadyDead())
				count++;
		}

		return count;
	}

	@Override
	public void onReviveAction(Player player) {
		sendTimer(player);
		player.getCommonData().setDp(0);
		SkillEngine.getInstance().applyEffectDirectly(21802, player, player, 30000);
		teleport(player);
	}

	protected void sendTimer(Player player) {
		if (isFinished)
			return;
		if (isStarted)
			return;

		long restTime = (startTime + PREPARE_DURATION_MS) - System.currentTimeMillis();
		if (restTime > 0)
			super.sendTimer(player, (int) (restTime / 1000));
	}

	@Override
	public void onEnterZone(final Npc npc, ZoneInstance zone) {
		if (secondAttackerPos != null)
			return;
		if (npc.getNpcId() == WAGON_NPC_ID) {
			if (zone.getAreaTemplate().getZoneName() == ZoneName.get("ESCORT_ZONE")) {
				secondAttackerPos = new WorldPosition(600090000);
				secondAttackerPos.setXYZH(454.9f, 1101.4f, 185f, (byte) 29);
			}
		}
	}

	protected boolean isAttacker(Player player) {
		return player.getEventSettings().getEventTeam() == EventTeam.BLUE;
	}

	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		if (!super.canUseSkill(player, skill))
			return false;
		if (this.isFinished)
			return true;
		if (skill.getSkillTemplate().hasReturnEffect() || skill.getSkillTemplate().hasSummonGroupGate()
				|| skill.getSkillTemplate().hasEscape()) {
			TranslationService.getInstance().sendMessage(player, "Нельзя покинуть ивент до его завершения",
					"Can't leave event before end");
			return false;
		}
		if (skill.getSkillTemplate().getStartconditions() != null
				&& skill.getSkillTemplate().getDpCondition() != null) {
			TranslationService.getInstance().sendMessage(player, "Использование DP скиллов запрещено", "Can't use DP skills here");
			return false;
		}
		if (skill.getSkillTemplate().hasRebirthEffect() || skill.getSkillTemplate().hasResurrectEffect()) {
			TranslationService.getInstance().sendMessage(player, "Использование воскрешающих скиллов запрещено",
					"Can't use ressurection skills here");
			return false;
		}
		return true;
	}

	@Override
	public boolean canUseItem(Player player, Item item) {
		if (this.isFinished)
			return true;
		switch (item.getItemId()) {
		case 164000010:
		case 161000004:
		case 161001004:
		case 160001274:
		case 160002273:
		case 160002274:
		case 162002024:
			return false;
		default: {
			ItemActions actions = item.getItemTemplate().getActions();
			if (actions == null)
				return true;
			SkillUseAction skillUse = actions.getSkillUseAction();
			if (skillUse == null)
				return true;
			SkillTemplate skillTemplate = DataManager.SKILL_DATA.getSkillTemplate(skillUse.getSkillid());
			if (skillTemplate.hasReturnEffect()) {
				TranslationService.getInstance().sendMessage(player, "Нельзя покинуть ивент до его завершения",
						"Can't leave event before end");
				return false;
			}
			if (skillTemplate.hasRebirthEffect() || skillTemplate.hasResurrectEffect()) {
				TranslationService.getInstance().sendMessage(player, "Использование воскрешающих скиллов запрещено",
						"Can't use ressurection skills here");
				return false;
			}
			return true;
		}
		}
	}

	@Override
	public TribeClass getTribe(Player player) {
		switch(player.getEventSettings().getEventTeam()) {
			case GREEN:
				return TribeClass.PC;
			case BLUE:
				return TribeClass.PC_DARK;
			default:
				return null;
		}
	}

	public boolean isApRewardOverride(Player killer, Player victim) {
		return true;
	}

	public boolean isApLossOverride(Player killer, Player victim) {
		return true;
	}

	public int getApReward(Player killer, Player victim) {
		return 0;
	}

	public int getApLoss(Player killer, Player victim) {
		return 0;
	}
	
	private void teleport(Player player) {
		List<Point> templatePoints = eventTemplate.getEntryPoints().getPoints();
		Point point = null;
		if (player.getEventSettings().getEventTeam() == EventTeam.GREEN)
			point = templatePoints.get(0);
		else if (player.getEventSettings().getEventTeam() == EventTeam.BLUE)
			point = templatePoints.get(1);
		
		if (point != null)
			super.teleportToEvent(player, point.getX(), point.getY(), point.getZ(), (byte) point.getH());
	}
}
