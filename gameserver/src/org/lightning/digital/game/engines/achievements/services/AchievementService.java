package org.lightning.digital.game.engines.achievements.services;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import org.lightning.digital.game.dataholders.AchievementsData;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementItem;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.engines.html.HTMLEngine;
import org.lightning.digital.game.engines.html.handler.HTMLHandler;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.AchievementsStateList;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.RewardType;
import org.lightning.digital.game.model.items.ItemId;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.model.money.MoneyController;
import org.lightning.digital.game.model.templates.achievement.AchievementRewards;
import org.lightning.digital.game.model.templates.achievement.AchievementTemplate;
import org.lightning.digital.game.model.templates.achievement.RewardItem;
import org.lightning.digital.game.model.templates.achievement.XMLStartCondition;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemPacketService.ItemUpdateType;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.item.ItemService.ItemUpdatePredicate;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.idfactory.HTMLIDFactory;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Source
 */
public final class AchievementService {

	static AchievementsData achievementsData = DataManager.ACHIEVEMENT_DATA;
	private final Map<Integer, Map<Integer, Integer>> active_reward_achievement = new HashMap<Integer, Map<Integer, Integer>>();
	private static final Logger log = LoggerFactory.getLogger(AchievementService.class);
	public final ItemUpdatePredicate UPDATE_PREDICATE = ItemService.DEFAULT_UPDATE_PREDICATE;

	public void addPlayerScore(int plyaerId, int score) {
		Map<Integer, Integer> scores = AchievementEngine.getScores();
		if (!scores.containsKey(plyaerId)) {
			scores.put(plyaerId, 0);
		}
		scores.put(plyaerId, scores.get(plyaerId) + score);
	}

	public int getPlayerScore(int playerId) {
		if (AchievementEngine.getScores().get(playerId) != null) {
			return AchievementEngine.getScores().get(playerId);
		}
		return 0;
	}

	public boolean finishAchievement(AchievementEnv env) {
		return finishAchievement(env, new ArrayList<Integer>(), "", 0);
	}

	public boolean finishAchievement(Player player, int achievementId, List<Integer> items, String stringItemsId) {
		return finishAchievement(new AchievementEnv(null, player, achievementId), items, stringItemsId, 0);
	}

	public boolean finishAchievement(AchievementEnv env, List<Integer> items, String stringItemsId, int difficult) {
		Player player = env.getPlayer();
		int id = env.getAchievementId();
		AchievementState state = player.getAchievementsStateList().getAchievementState(id);
		AchievementRewards rewards = new AchievementRewards();
		if (state == null || state.getStatus() != AchievementStatus.REWARD) {
			return false;
		}
		AchievementTemplate template = achievementsData.getAchievementById(id);
		List<RewardItem> rewardList = new ArrayList<RewardItem>();
		if (!template.getRewards().isEmpty()) {
			List<RewardItem> rewardItems = getRewardItems(env, template, difficult);
			if (!items.isEmpty()) {
				for (RewardItem item : rewardItems) {
					if (!items.contains(item.getItemId()))
						continue;
					rewardList.add(item);
				}
			}
			rewards = template.getRewards().get(difficult);
		}
		if (addItems(player, rewardList)) {
			giveReward(env, rewards);
			removeActiveMessageId(player, id);
			return completeAchievement(env, difficult);
		}
		return false;
	}

	public boolean addItems(Player player, List<RewardItem> items) {
		return addItems(player, items, UPDATE_PREDICATE);
	}

	public boolean addItems(Player player, List<RewardItem> items, ItemUpdatePredicate predicate) {
		int slotReq = 0, specialSlot = 0;

		for (RewardItem item : items) {
			if (item.getItemId() != ItemId.KINAH.value() && item.getCount() != 0) {
				ItemTemplate template = DataManager.ITEM_DATA.getItemTemplate(item.getItemId());
				long stackCount = template.getMaxStackCount();
				long count = item.getCount() / stackCount;
				if (item.getCount() % stackCount != 0)
					count++;
				if (template.getExtraInventoryId() > 0) {
					specialSlot += count;
				}
				else {
					slotReq += count;
				}
			}
		}
		Storage inventory = player.getInventory();
		if (slotReq > 0 && inventory.getFreeSlots() < slotReq) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_DECOMPRESS_INVENTORY_IS_FULL);
			return false;
		}
		if (specialSlot > 0 && inventory.getSpecialCubeFreeSlots() < specialSlot) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_DECOMPRESS_INVENTORY_IS_FULL);
			return false;
		}
		for (RewardItem item : items) {
			ItemService.addItem(player, item.getItemId(), item.getCount(), predicate);
		}
		return true;
	}

	public List<RewardItem> getRewardItems(AchievementEnv env, AchievementTemplate template, int difficult) {
		Player player = env.getPlayer();
		List<RewardItem> rewardList = new ArrayList<RewardItem>();

		AchievementRewards rewards = template.getRewards().get(difficult);
		if (rewards != null)
			rewardList.addAll(rewards.getRewardItems());

		PlayerClass playerClass = player.getCommonData().getPlayerClass();
		List<AchievementRewards> classRewards = template.getSelectableRewardByClass(playerClass);
		if (!classRewards.isEmpty()) {
			AchievementRewards classRewardItem = classRewards.get(difficult);
			if (classRewardItem != null) {
				rewardList.addAll(classRewardItem.getRewardItems());
			}
		}

		if (rewardList.isEmpty()) {
			log.warn("Achievement {} have no reward items for {} difficult level", env.getAchievementId(), difficult);
		}
		return rewardList;
	}

	private void giveReward(AchievementEnv env, AchievementRewards rewards) {
		Player player = env.getPlayer();
		if (rewards.getGold() > 0) {
			player.getInventory().increaseKinah((long) (player.getRates().getQuestKinahRate() * rewards.getGold()), ItemUpdateType.INC_KINAH_QUEST);
		}
		if (rewards.getExp() > 0) {
			NpcTemplate npcTemplate = DataManager.NPC_DATA.getNpcTemplate(env.getTargetId());
			player.getCommonData().addExp(rewards.getExp(), RewardType.QUEST, npcTemplate != null ? npcTemplate.getNameId() : 0);
		}
		if (rewards.getScore() > 0) {
			addPlayerScore(player.getObjectId(), rewards.getScore());
		}
		if (rewards.getTitle() != null) {
			player.getTitleList().addTitle(rewards.getTitle(), true, 0);
		}
		if (rewards.getAp() > 0) {
			AbyssPointsService.getInstance().increase(player, (int) (player.getRates().getQuestApRate() * rewards.getAp()));
		}
		if (rewards.getDp() > 0) {
			player.getCommonData().addDp(rewards.getDp());
		}
		if(rewards.getToll() > 0) {
			MoneyController.increaseMoney(player, rewards.getToll());
		}
	}

	private boolean completeAchievement(AchievementEnv env, int difficult) {
		Player player = env.getPlayer();
		int id = env.getAchievementId();
		AchievementState as = player.getAchievementsStateList().getAchievementState(id);
		as.setStatus(AchievementStatus.COMPLETE);
		as.setReward(difficult);
		as.setUpdateRequired();
		AchievementEngine.getInstance().onAchievComplete(env);
		startAchievements(player);
		return true;
	}

	/**
	 * This method will not propagate any exceptions to the caller
	 *
	 * @param env
	 * @return
	 */
	public boolean checkStartConditions(AchievementEnv env) {
		try {
			return checkStartConditionsImpl(env);
		}
		catch (Exception ex) {
			log.error("A: exception in checkStartCondition", ex);
		}
		return false;
	}

	private boolean checkStartConditionsImpl(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementTemplate template = achievementsData.getAchievementById(env.getAchievementId());

		if (template == null)
			return false;

		if (template.getRacePermitted() != null) {
			if (template.getRacePermitted() != player.getRace() && template.getRacePermitted() != Race.PC_ALL) {
				return false;
			}
		}

		if (player.getLevel() < template.getMinlevelPermitted() || template.getMinlevelPermitted() == 99) {
			return false;
		}

		if (template.getMaxlevelPermitted() > 0 && player.getLevel() > template.getMaxlevelPermitted()) {
			return false;
		}

		if (!template.getClassPermitted().isEmpty())
			if (!template.getClassPermitted().contains(player.getCommonData().getPlayerClass())) {
				return false;
			}

		if (template.getGenderPermitted() != null)
			if (template.getGenderPermitted() != player.getGender()) {
				return false;
			}

		if (template.getRequiredRank() != 0) {
			if (player.getAbyssRank().getRank().getId() < template.getRequiredRank()) {
				return false;
			}
		}

		int requiredStartConditions = template.getRequiredConditionCount();
		int fulfilledStartConditions = 0;
		for (XMLStartCondition startCondition : template.getXMLStartConditions()) {
			if (startCondition.check(player)) {
				fulfilledStartConditions++;
			}
		}
		if (fulfilledStartConditions < requiredStartConditions) {
			return false;
		}

		return true;
	}

	/*
	 * Check the starting conditions and start a achievement
	 */
	public AchievementStatus startAchievement(AchievementEnv env) {
		return startAchievement(env, AchievementStatus.START, 0);
	}

	public AchievementStatus startAchievement(AchievementEnv env, int stepGroup) {
		return startAchievement(env, AchievementStatus.START, stepGroup);
	}

	public AchievementStatus startAchievement(AchievementEnv env, AchievementStatus status) {
		return startAchievement(env, status, 0);
	}

	public void startAchievements(Player player) {
		Collection<AchievementTemplate> list = player.getAchievementsStateList().getUnstarted();
		for (AchievementTemplate template : list) {
			startAchievement(new AchievementEnv(null, player, template.getId()));
		}
	}

	public AchievementStatus startAchievement(AchievementEnv env, AchievementStatus status, int stepGroup) {
		Player player = env.getPlayer();
		int id = env.getAchievementId();

		if (!checkStartConditions(env)) {
			return AchievementStatus.LOCKED;
		}

		AchievementState as = player.getAchievementsStateList().getAchievementState(id);
		if (as != null && !as.getStatus().equals(AchievementStatus.NONE)) {
			return AchievementStatus.LOCKED;
		}
		else {
			as = new AchievementState(id, status, 0, stepGroup << 6, 0, null);
			player.getAchievementsStateList().addAchievement(id, as);
		}

		AchievementEngine.getInstance().onAchievStart(env);

		if (as.getStatus().equals(AchievementStatus.REWARD)) {
			AchievementEngine.getInstance().getAchievementHandlerByAchievementId(id).updateAchievementStatus(env);
		}
		return status;
	}

	public boolean collectItemCheck(AchievementEnv env, boolean removeItem) {
		Player player = env.getPlayer();
		int achievementId = env.getAchievementId();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);

		if (as == null && removeItem) {
			return false;
		}

		if (AchievementEngine.getInstance().isHaveHandler(achievementId)) {
			GeneralAchievementHandler handler = AchievementEngine.getInstance().getAchievementHandlerByAchievementId(achievementId);

			Collection<AchievementItem> items = handler.getItems();
			if (!items.isEmpty()) {
				for (AchievementItem collectItem : items) {
					int itemId = collectItem.getId();
					long count = itemId == ItemId.KINAH.value() ? player.getInventory().getKinah() : player.getInventory().getItemCountByItemId(itemId);
					if (collectItem.getCount() > count)
						return false;
				}
				if (removeItem) {
					for (AchievementItem collectItem : items) {
						if (collectItem.getId() == ItemId.KINAH.value())
							player.getInventory().decreaseKinah(collectItem.getCount());
						else {
							player.getInventory().decreaseByItemId(collectItem.getId(), collectItem.getCount());
						}
					}
				}
			}
		}
		return true;
	}

	public VisibleObject spawnAchievementNpc(int worldId, int instanceId, int templateId, float x, float y, float z, byte heading, int staticId) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(worldId, templateId, x, y, z, heading);
		template.setStaticId(staticId);
		return SpawnEngine.spawnObject(template, instanceId);
	}

	public VisibleObject spawnAchievementNpc(int worldId, int instanceId, int templateId, float x, float y, float z, byte heading) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(worldId, templateId, x, y, z, heading);
		return SpawnEngine.spawnObject(template, instanceId);
	}

	public void addNewSpawn(int worldId, int instanceId, int templateId, float x, float y, float z, byte heading) {
		addNewSpawn(worldId, instanceId, templateId, x, y, z, heading, 5);
	}

	public void addNewSpawn(int worldId, int instanceId, int templateId, float x, float y, float z, byte heading, int timeInMin) {
		final Npc npc = (Npc) spawnAchievementNpc(worldId, instanceId, templateId, x, y, z, heading);
		if (!npc.getPosition().isInstanceMap())
			despawnAchievementNpc(npc, timeInMin);
	}

	private void despawnAchievementNpc(final Npc npc, int timeInMin) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (npc == null || npc.getLifeStats().isAlreadyDead()) {
				return;
			}
			else
				npc.getController().onDelete();
		}, 60000 * timeInMin);
	}

	/**
	 * @param achievementId
	 * @param playerLevel
	 * @return
	 */
	public boolean checkLevelRequirement(int achievementId, int playerLevel) {
		return playerLevel >= achievementsData.getAchievementById(achievementId).getMinlevelPermitted();
	}

	public int getLevelRequirementDiff(int achievementId, int playerLevel) {
		AchievementTemplate template = achievementsData.getAchievementById(achievementId);
		if (template == null)
			return 99;
		if (achievementsData.getAchievementById(achievementId).getMinlevelPermitted() == 99)
			return 0;
		return achievementsData.getAchievementById(achievementId).getMinlevelPermitted() - playerLevel;
	}

	public boolean achievementTimerStart(AchievementEnv env, int timeInSeconds) {
		final Player player = env.getPlayer();

		// Schedule Action When Timer Finishes
		Future<?> task = ThreadPoolManager.getInstance().schedule(() -> { AchievementEngine.getInstance().onAchievementTimerEnd(new AchievementEnv(null, player, 0)); }, timeInSeconds * 1000);
		player.getController().addTask(TaskId.QUEST_TIMER, task);
		//PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(env.getActiveAchievementId(), timeInSeconds));
		return true;
	}

	public boolean invisibleTimerStart(AchievementEnv env, int timeInSeconds) {
		final Player player = env.getPlayer();

		// Schedule Action When Timer Finishes
		ThreadPoolManager.getInstance().schedule(() -> { AchievementEngine.getInstance().onInvisibleTimerEnd(new AchievementEnv(null, player, 0)); }, timeInSeconds * 1000);
		return true;
	}

	public boolean achievementTimerEnd(AchievementEnv env) {
		final Player player = env.getPlayer();

		player.getController().cancelTask(TaskId.QUEST_TIMER);
		//PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(env.getActiveAchievementId(), 0));
		return true;
	}

	public Map<Integer, Map<Integer, Integer>> getActiveAchievements() {
		return active_reward_achievement;
	}

	public void sendAchievementRewards(Player player) {
		AchievementsStateList list = player.getAchievementsStateList();
		getActiveAchievements().put(player.getObjectId(), new HashMap<Integer, Integer>());
		for (AchievementState state : list.getActiveAchievements()) {
			if (state.getStatus().equals(AchievementStatus.REWARD)) {
				sendFinishedAchievement(player, state.getAchievementId());
			}
		}
	}

	public void sendFinishedAchievement(Player player, int achievementId) {
		sendFinishedAchievement(new AchievementEnv(null, player, achievementId));
	}
	
	public void sendFinishedAchievement(AchievementEnv env) {
		Player player = env.getPlayer();
		int achievementId = env.getAchievementId();
		int difficult = env.getDifficult();
		int messageId = HTMLIDFactory.getInstance().nextId();
		AchievementTemplate template = DataManager.ACHIEVEMENT_DATA.getAchievementById(achievementId);
		getActiveRewards(player.getObjectId()).put(messageId, achievementId);
		try {
			HTMLHandler handler = HTMLEngine.getInstance().getNotCachedHTMLHandler("achievement_reward_ru", player, env, template, difficult);
			HTMLEngine.getInstance().sendHandler(player, handler, messageId);
		}
		catch (Exception e) {
			log.error("AchievemenetService.sendFinishedAchievement", e);
		}
	}


	public int getActiveAchievementId(Player player, int messageId) {
		Map<Integer, Integer> active = getActiveRewards(player.getObjectId());
		if (active == null) {
			return 0;
		}
		if (!active.containsKey(messageId)) {
			return 0;
		}
		return active.get(messageId);
	}

	public void removeActiveMessageId(Player player, int achievementId) {
		Map<Integer, Integer> active = getActiveRewards(player.getObjectId());
		if (!active.isEmpty()) {
			Integer messageId = 0;
			for (Map.Entry<Integer, Integer> achievement : active.entrySet()) {
				messageId = achievement.getKey();
				if (achievementId == achievement.getValue()) {
					break;
				}
			}
			active.remove(messageId);
		}
	}

	private Map<Integer, Integer> getActiveRewards(int player) {
		if (!getActiveAchievements().containsKey(player)) {
			getActiveAchievements().put(player, new HashMap<Integer, Integer>());
		}
		return getActiveAchievements().get(player);
	}

	public List<Integer> clientData(String clientData) {
		List<Integer> answers = new ArrayList<Integer>();
		clientData = clientData.replaceAll("\"", "");
		for (String data : clientData.split(",")) {
			if ("".equals(data))
				break;
			answers.add(Integer.parseInt(data));
		}
		return answers;
	}

	public void sendMessage(AchievementEnv env) {
		final Player player = env.getPlayer();
		int achievementId = env.getAchievementId();
		final AchievementTemplate template = achievementsData.getAchievementById(achievementId);
		final int pObjectId = player.getObjectId();

		World.getInstance().doOnAllPlayers((Player) -> {
			int oObjectId = Player.getObjectId();
			if (Player.isSpawned()) {
				StringBuilder message = new StringBuilder();
				Language lang = Player.getLanguage();
				switch (lang) {
					case RUSSIAN:
						if (oObjectId == pObjectId) {
							message.append("Вы зарабатываете достижение ").append(colored(template.getTitleRU()));
						}
						else {
							message.append(colored(player.getName())).append(" зарабатывает достижение ").append(colored(template.getTitleRU()));
						}
						break;
					default:
						if (oObjectId == pObjectId) {
							message.append("You have earned achievement ").append(colored(template.getTitleEN()));
						}
						else {
							message.append(colored(player.getName())).append(" has earned achievement ").append(colored(template.getTitleEN()));
						}
						break;
				}
				if (oObjectId == pObjectId)
					PacketSendUtility.sendBrightYellowMessageOnCenter(Player, message.toString());
				else
					PacketSendUtility.sendBrightYellowMessage(Player, message.toString());
			}
		});
	}

	public String getHTML(Player player, int achievementId, int difficult) {
		Language language = player.getLanguage();
		AchievementEnv env = new AchievementEnv(null, player, achievementId);
		AchievementTemplate template = DataManager.ACHIEVEMENT_DATA.getAchievementById(achievementId);
		AchievementRewards rewards = template.getRewards().get(difficult);

		String title, introduction, score, kinah, exp, ap, dp, gp, reward_selectable, reward_some_count, reward_all_item, reward_info;
		List<String> questions;
		switch (language) {
			case RUSSIAN:
				title = template.getTitleRU().isEmpty() ? template.getTitleEN() : template.getTitleRU();
				introduction = rewards.getIntroducionRU().isEmpty() ? rewards.getIntroducionEN() : rewards.getIntroducionRU();
				questions = rewards.getQuestionsRU().isEmpty() ? rewards.getQuestionsEN() : rewards.getQuestionsRU();
				score = "Очки достижений: ";
				kinah = " Кинары: ";
				exp = " Опыт: ";
				ap = " Очки бездны: ";
				dp = " Божественная сила: ";
				gp = " Очки славы: ";
				reward_selectable = "Выберите предмет";
				reward_some_count = "Выберите %count% предмета удерживая Ctrl";
				reward_all_item = "Ваша награда";
				break;
			default:
				title = template.getTitleEN();
				introduction = rewards.getIntroducionEN();
				questions = rewards.getQuestionsEN();
				score = "Achievement points: ";
				kinah = " Kinah: ";
				exp = " Experience: ";
				ap = " Abyss points: ";
				dp = " Divine power: ";
				gp = " Glory points: ";
				reward_selectable = "Select item";
				reward_some_count = "Hold Ctrl and select %count% items";
				reward_all_item = "Your reward";
		}

		StringBuilder achievement = new StringBuilder();
		achievement.append("<poll>\n");

		achievement.append("<poll_title>\n");
		achievement.append("<![CDATA[<font size=\"5\" color=\"ACFF00\"><center>").append(title).append("</center></font>]]>\n");
		achievement.append("</poll_title>\n");

		achievement.append("<poll_introduction>\n");
		achievement.append("<![CDATA[").append(introduction).append("]]>\n");
		achievement.append("</poll_introduction>\n");

		List<RewardItem> items = getRewardItems(env, template, difficult);
		int count = rewards.getSelectableCount();
		PlayerClass playerClass = player.getCommonData().getPlayerClass();
		List<AchievementRewards> classRewards = template.getSelectableRewardByClass(playerClass);
		if (!classRewards.isEmpty()) {
			AchievementRewards classRewardItem = classRewards.get(difficult);
			count += classRewardItem.getSelectableCount();
		}
		reward_info = count > 1 ? reward_some_count.replace("%count%", String.valueOf(count)) : count == 1 ? reward_selectable : reward_all_item;
		achievement.append("<reward_info>\n");
		achievement.append("<![CDATA[").append(items.size() > 0 ? reward_info : "").append("]]>\n");
		achievement.append("</reward_info>\n");
		if (!items.isEmpty()) {
			achievement.append("<reward_items multi_count='").append(count > 0 ? count : items.size()).append("'>\n");
			for (RewardItem item : items) {
				achievement.append("<item_id count='").append(item.getCount()).append("'>").append(item.getItemId()).append("</item_id>\n");
			}
			achievement.append("</reward_items>\n");
		}

		achievement.append("<questions>\n");
		achievement.append("<question page=\"1\">\n");
		achievement.append("<title>\n");
		achievement.append("<![CDATA[<font color=\"F1ED79\">")
				.append(rewards.getScore() > 0 ? score + rewards.getScore() : "")
				.append(rewards.getGold() > 0 ? kinah + rewards.getGold() : "")
				.append(rewards.getExp() > 0 ? exp + rewards.getExp() : "")
				.append(rewards.getAp() > 0 ? ap + rewards.getAp() : "")
				.append(rewards.getDp() > 0 ? dp + rewards.getDp() : "")
				.append(rewards.getGp() > 0 ? gp + rewards.getGp() : "")
				.append("</font>]]>\n");
		achievement.append("</title>\n");
		if (!questions.isEmpty()) {
			achievement.append("<select>\n");
			for (String question : questions) {
				achievement.append("<input type=\"radio\">").append(question).append("</input>\n");
			}
			achievement.append("</select>\n");
		}
		achievement.append("</question>\n");
		achievement.append("</questions>\n");

		achievement.append("</poll>");
		System.err.println(achievement.toString());
		return achievement.toString();
	}

	private String colored(String message) {
		StringBuilder string = new StringBuilder();
		byte pieces = (byte) Math.ceil(message.length() / 5 + 1);
		for (byte piece = 0; piece < pieces; piece++) {
			int from = piece * 5, to = (piece + 1) * 5;
			if (from < 0)
				from = 0;
			if (to > message.length())
				to = message.length();
			String sub = message.substring(from, to);
			if (sub.length() > 0)
				string.append("[color:").append(sub).append(";0.5 1 0]");
		}
		return string.toString();
	}

	public static AchievementService getInstance() {
		return SingletonHolder.instance;
	}

	private static final class SingletonHolder {

		protected static final AchievementService instance = new AchievementService();

	}

}
