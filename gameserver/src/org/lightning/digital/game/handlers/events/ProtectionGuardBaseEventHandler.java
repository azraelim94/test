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
import org.lightning.digital.game.engines.ai.event.AIEventType;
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
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.model.templates.item.actions.SkillUseAction;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.WorldPosition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Interlude
 *
 */
@EventID(10500)
public class ProtectionGuardBaseEventHandler extends GeneralEventHandler {

	private static final Logger log = LoggerFactory.getLogger("CUSTOM_EVENTS_LOG");

	protected String RESPAWN_CHANGE_ZONE_NAME;
	protected String FINAL_DESTINATION_ZONE_NAME;
	protected String GENERAL_WALKER_ID;
	protected int GENERAL_NPC_ID;
	protected int FLAG_NPC_ID;
	protected int GENERAL_START_MOVE_DELAY;
	protected int EVENT_DURATION;
	protected boolean KICK_AFTER_EVENT_END = false;
	protected boolean isFinished = false;
	protected WorldPosition greenPos;
	protected WorldPosition bluePos;
	protected WorldPosition secondGreenPos;
	protected WorldPosition secondBluePos;
	protected String zoneName;
	protected long startTime;
	protected int currentStage;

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
	public void onEventCreate(final WorldMapInstance inst) {
		super.onEventCreate(inst);
		initVariables();
		generalStartMove();
		changeStage(1);
//		this.antiAFKSystem = new AntiAFKSystem(7 * 60 * 1000, 7 * 60 * 1000);
	}

	protected void initVariables() {
		RESPAWN_CHANGE_ZONE_NAME = "ZH_START_ZONE";
		FINAL_DESTINATION_ZONE_NAME = "ZH_END_ZONE";
		GENERAL_WALKER_ID = "customeventzh";
		GENERAL_NPC_ID = 216516;
		FLAG_NPC_ID = 701800;
		GENERAL_START_MOVE_DELAY = 1 * 60;
		EVENT_DURATION = 30 * 60;
		KICK_AFTER_EVENT_END = false;
		List<Point> templatePoints = eventTemplate.getEntryPoints().getPoints();
		greenPos = new WorldPosition(eventTemplate.getWorldId());
		greenPos.setXYZH(templatePoints.get(0).getX(), templatePoints.get(0).getY(), templatePoints.get(0).getZ(),
				templatePoints.get(0).getH());
		bluePos = new WorldPosition(eventTemplate.getWorldId());
		bluePos.setXYZH(templatePoints.get(1).getX(), templatePoints.get(1).getY(), templatePoints.get(1).getZ(),
				templatePoints.get(1).getH());
		secondGreenPos = new WorldPosition(eventTemplate.getWorldId());
		secondGreenPos.setXYZH(588.0936f, 187.00261f, 534.2341f, (byte) 13);
		secondBluePos = new WorldPosition(eventTemplate.getWorldId());
		secondBluePos.setXYZH(1271.2601f, 193.71042f, 597.0617f, (byte) 16);
	}

	@Override
	public void onStartEventDestroy() {
		zoneName = eventTemplate.getDescriptions().getDescription(Language.RUSSIAN).getName();
	}

	@Override
	public void onEventDestroy() {
		super.onEventDestroy();
	}

	protected void generalStartMove() {
		ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : instance.getPlayersInside()) {
				super.cancelRoot(player);
			}
			changeStage(2);
			Npc general = instance.getNpc(GENERAL_NPC_ID);
			Npc flag = instance.getNpc(FLAG_NPC_ID);
			general.getSpawn().setWalkerId(GENERAL_WALKER_ID);
			WalkManager.startWalking((NpcAI2) general.getAi2());
			PacketSendUtility.broadcastPacket(general, new SM_EMOTION(general, EmotionType.START_EMOTE2, 0, general.getObjectId()));
			flag.setTarget(general);
			flag.getAi2().onCreatureEvent(AIEventType.FOLLOW_ME, general);
		}, GENERAL_START_MOVE_DELAY * 1000);
	}

	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		try {
			PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
					player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
			if (lastAttacker instanceof Player) {
				PvpService.getInstance().doReward(player);
			} else if (lastAttacker.getMaster() instanceof Player) {
				PvpService.getInstance().doReward(player);
			}
			if (player.getKisk() != null) {
				PacketSendUtility.sendPacket(player,
						new SM_DIE(false, false, player.getKisk().getRemainingLifetime(), 0, false));
			} else
				PacketSendUtility.sendPacket(player, new SM_DIE(false, false, 0, 8));
		} catch (Exception e) {
			log.error("Error in RaceGeneralEventHandler location.", e);
		}
		return true;
	}
	
	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		Player mostPlayerDamage = npc.getAggroList().getMostPlayerDamage();
		if (mostPlayerDamage == null) {
			return;
		}
		if (npc.getNpcId() == GENERAL_NPC_ID) {
			this.isFinished = true;
			announce("Хранитель убит!", "Keeper killed!");
			for (Player p : instance.getPlayersInside()) {
				if (isAttacker(p)) {
					rewardWinner(p);
				} else {
					rewardLooser(p);
				}
			}
			kickAfterEventEnd();
		}
	}

	@Override
	public void onEnterZone(final Npc npc, ZoneInstance zone) {
		if (npc.getNpcId() == GENERAL_NPC_ID) {
			if (zone.getAreaTemplate().getZoneName() == ZoneName.get(RESPAWN_CHANGE_ZONE_NAME)) {
				greenPos = secondGreenPos;
				bluePos = secondBluePos;
			}
		}
	}

	@Override
	public void onEnterRestZone(Npc npc) {
		if (npc.getNpcId() == GENERAL_NPC_ID) {
			this.isFinished = true;
			announce("Хранитель прибыл в крепость!", "Keeper arrived to fortess!");
			for (Player p : instance.getPlayersInside()) {
				if (!isAttacker(p)) {
					rewardWinner(p);
				} else {
					rewardLooser(p);
				}
			}
			npc.getController().onDelete();
			kickAfterEventEnd();
		}
	}

	private void changeStage(int newStage) {
		startTime = System.currentTimeMillis();
		currentStage = newStage;
		if (newStage == 2) {
			for (Player p : instance.getPlayersInside())
				sendTimer(p);
		}
	}

	private void sendTimer(Player p) {
		switch (currentStage) {
		case 1: {
			int restTime = (int) (GENERAL_START_MOVE_DELAY - (System.currentTimeMillis() - startTime) / 1000);
			PacketSendUtility.sendPacket(p, new SM_QUEST_ACTION(0, restTime));
			break;
		}
		case 2: {
			int restTime = (int) (EVENT_DURATION - (System.currentTimeMillis() - startTime) / 1000);
			PacketSendUtility.sendPacket(p, new SM_QUEST_ACTION(0, restTime));
			break;
		}
		}
	}

	@Override
	public void rewardWinner(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 18, ObjectStatus.WINNER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLooser(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 18, ObjectStatus.LOOSER);
		super.endEvent(player);
	}

	private void checkPlayersBalance() {
		if (this.isFinished)
			return;
		int greenInside = instance.getGreenTeamPlayersInside().size();
		int blueInside = instance.getBlueTeamPlayersInside().size();
		if (greenInside > blueInside * 2) {
			this.isFinished = true;
			for (Player p : instance.getGreenTeamPlayersInside())
				rewardWinner(p);
			for (Player p : instance.getBlueTeamPlayersInside())
				rewardLooser(p);
			Npc general = instance.getNpc(GENERAL_NPC_ID);
			if (general != null)
				general.getController().onDelete();
		} else if (blueInside > greenInside * 2) {
			this.isFinished = true;
			for (Player p : instance.getBlueTeamPlayersInside())
				rewardWinner(p);
			for (Player p : instance.getGreenTeamPlayersInside())
				rewardLooser(p);
			Npc general = instance.getNpc(GENERAL_NPC_ID);
			if (general != null)
				general.getController().onDelete();
		}
	}

	protected void kickAfterEventEnd() {
		if (this.KICK_AFTER_EVENT_END) {
			ThreadPoolManager.getInstance().schedule(() -> {
				for (Player p : instance.getPlayersInside())
					TeleportService2.teleportFromEvent(p);
			}, 30 * 1000);
		}
	}

	@Override
	public boolean onRevive(Player player, int skillId) {
		if (player.getKisk() != null) {
			PlayerReviveService.kiskRevive(player);
		} else {
			PlayerReviveService.revive(player, 100, 100, false, skillId);
			PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
			PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
			PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
			teleportToRespawnPosition(player);
			player.getKnownList().doUpdate();
		}
		return true;
	}

	@Override
	public void onEnterEvent(final Player player) {
		super.onEnterEvent(player);
		player.getCommonData().setDp(0);
		super.applyRoot(player);
		if (!this.isFinished) {
			sendTimer(player);
		}
		if (player.getEventSettings().getEventTeam() == EventTeam.GREEN) {
			TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Вы присоеденились к GREEN team.",
					"You joined the GREEN team.");
		} else if (player.getEventSettings().getEventTeam() == EventTeam.BLUE) {
			TranslationService.getInstance().sendColorMessage(player, Color.BLUE, "Вы присоеденились к BLUE team.",
					"You joined the BLUE team.");
		}
		if (isAttacker(player)) {
			TranslationService.getInstance().sendWhiteMessage(player,
					"[kvalue:1; Ваша задача: Уничтожить хранителя. Если он прибудет в крепость, вы проиграете. ;str]",
					"[kvalue:1; Your task: Destroy the keeper. If he arrives at the fortress, you will lose. ;str]");
		} else {
			TranslationService.getInstance().sendWhiteMessage(player,
					"[kvalue:1; Ваша задача: Защитить хранителя. Если его убьют, вы проиграете. ;str]",
					"[kvalue:1; Your task: Protect the keeper. If he is killed, you lose. ;str]");
		}
	}

	protected boolean isAttacker(Player player) {
		return player.getEventSettings().getEventTeam() == EventTeam.GREEN;
	}

	@Override
	public void onLeaveEvent(Player player) {
		super.onLeaveEvent(player);
		if (!this.isFinished) {
			PacketSendUtility.sendMessage(player,
					"Вы покинули ивент до его завершения. Если будете делать это регулярно, будете наказаны!");
			PacketSendUtility.sendMessage(player,
					"You left the event before it ended. If you do this regularly, you will be punished!");
			checkPlayersBalance();
		}
		super.cancelRoot(player);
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
			TranslationService.getInstance().sendMessage(player, "Использование DP скиллов запрещено",
					"Can't use DP skills here");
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
		case 160001273:
		case 160001274:
		case 160002273:
		case 160002274:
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

	private void teleportToRespawnPosition(Player player) {
		switch (player.getEventSettings().getEventTeam()) {
		case GREEN:
			TeleportService2.teleportTo(player, eventTemplate.getWorldId(), player.getInstanceId(), greenPos.getX(),
					greenPos.getY(), greenPos.getZ(), player.getHeading());
			break;
		case BLUE:
			TeleportService2.teleportTo(player, eventTemplate.getWorldId(), player.getInstanceId(), bluePos.getX(),
					bluePos.getY(), bluePos.getZ(), player.getHeading());
			break;
		default:
			break;
		}
	}

	@Override
	public TribeClass getTribe(Player player) {
		switch (player.getEventSettings().getEventTeam()) {
		case GREEN:
			return TribeClass.GUARD;
		case BLUE:
			return TribeClass.GUARD_DARK;
		default:
			return null;
		}
	}
}
