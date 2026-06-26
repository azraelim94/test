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
package org.lightning.digital.game.handlers.html;

import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.services.AchievementService;
import org.lightning.digital.game.engines.html.handler.GeneralHTMLHandler;
import org.lightning.digital.game.engines.html.handler.HTMLName;
import org.lightning.digital.game.engines.html.models.InputType;
import org.lightning.digital.game.engines.html.models.elements.HTMLPollIntroduction;
import org.lightning.digital.game.engines.html.models.elements.HTMLPollTitle;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLQuestion;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLQuestions;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLSelect;
import org.lightning.digital.game.engines.html.models.elements.rewards.HTMLRewardInfo;
import org.lightning.digital.game.engines.html.models.elements.rewards.HTMLRewardItem;
import org.lightning.digital.game.engines.html.models.elements.rewards.HTMLRewardItems;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.achievement.AchievementRewards;
import org.lightning.digital.game.model.templates.achievement.AchievementTemplate;
import org.lightning.digital.game.model.templates.achievement.RewardItem;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ViAl
 *
 */
@HTMLName("achievement_reward_ru")
public class AchievementRewardRuHTML extends GeneralHTMLHandler {
	
	private Player player;
	private AchievementEnv env;
	private AchievementTemplate template;
	
	public AchievementRewardRuHTML() {
		super();
	}

	/**
	 * @param itemId - id of item which is required for exchange
	 * @param itemCount - count of item which is required for exchange
	 * @param items - map containing exchange result items
	 * @param maxItems - how many items from result player will be able to exchange
	 */
	@Override
	public void initData(Object... data) {
		this.player = (Player) data[0];
		this.env = (AchievementEnv) data[1];
		this.template = (AchievementTemplate) data[2];
	}

	@Override
	public void initElements() {
		AchievementRewards rewards = template.getRewards().get(env.getDifficult());
		String title = template.getTitleRU();
		String introduction = rewards.getIntroducionRU();
		List<String> questions = rewards.getQuestionsRU();
		String score = "Очки достижений: ";
		String kinah = " Кинары: ";
		String exp = " Опыт: ";
		String ap = " Очки бездны: ";
		String dp = " DP: ";
		String toll = " Fun points: ";
		String reward_selectable = "Выберите предмет";
		String reward_some_count = "Выберите %count% предмета удерживая Ctrl";
		String reward_all_item = "Ваша награда";
		
		addElement(new HTMLPollTitle("<center>"+title+"</center>", "ACFF00"));	
		addElement(new HTMLPollIntroduction(introduction));

		
		List<RewardItem> items = AchievementService.getInstance().getRewardItems(env, template, env.getDifficult());
		int count = rewards.getSelectableCount();
		PlayerClass playerClass = player.getCommonData().getPlayerClass();
		List<AchievementRewards> classRewards = template.getSelectableRewardByClass(playerClass);
		if (!classRewards.isEmpty()) {
			AchievementRewards classRewardItem = classRewards.get(env.getDifficult());
			count += classRewardItem.getSelectableCount();
		}
		String rewardInfoTitle = count > 1 ? reward_some_count.replace("%count%", String.valueOf(count)) : count == 1 ? reward_selectable : reward_all_item;
		HTMLRewardInfo rewardInfo = new HTMLRewardInfo(rewardInfoTitle);
		if (!items.isEmpty()) {
			HTMLRewardItems itemRewards = new HTMLRewardItems(count);
			rewardInfo.addElement(itemRewards);
			for(RewardItem rewardItem : items)
				itemRewards.addItem(new HTMLRewardItem(rewardItem.getItemId(), (int) rewardItem.getCount()));
		}
		addElement(rewardInfo);
		HTMLQuestions htmlQuestions = new HTMLQuestions();
		StringBuilder questionTitle = new StringBuilder();
		questionTitle.append(rewards.getScore() > 0 ? score + rewards.getScore() : "");
		questionTitle.append(rewards.getGold() > 0 ? kinah + rewards.getGold() : "");
		questionTitle.append(rewards.getExp() > 0 ? exp + rewards.getExp() : "");
		questionTitle.append(rewards.getAp() > 0 ? ap + rewards.getAp() : "");
		questionTitle.append(rewards.getDp() > 0 ? dp + rewards.getDp() : "");
		questionTitle.append(rewards.getToll() > 0 ? toll + rewards.getToll() : "");
		HTMLQuestion htmlQuestion = new HTMLQuestion(questionTitle.toString(), "F1ED79");
		htmlQuestions.addQuestion(htmlQuestion);
		if (!questions.isEmpty()) {
			HTMLSelect hs = new HTMLSelect();
			htmlQuestion.setSelect(hs);
			for (String question : questions) {				
				hs.addInput(InputType.RADIO, question);
			}
		}
		addElement(htmlQuestions);
		htmlQuestion = new HTMLQuestion("Вы можете заработать толлы сделав репост этого достижения в личном кабинете на сайте!", "F1ED79");
		htmlQuestions.addQuestion(htmlQuestion);
	}
	
	@Override
	public void handle(Player actor, int htmlObjId, List<Integer> itemIds, String answers) {
		int normal = 0, extra = 0;
		for (int id : itemIds) {
			ItemTemplate item = DataManager.ITEM_DATA.getItemTemplate(id);
			switch (item.getExtraInventoryId()) {
				case -1:
					normal++;
					break;
				default:
					extra++;
					break;
			}
		}
		if (normal > player.getInventory().getFreeSlots() || extra > player.getInventory().getSpecialCubeFreeSlots()) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_DECOMPRESS_INVENTORY_IS_FULL);
			AchievementService.getInstance().removeActiveMessageId(player, htmlObjId);
			AchievementService.getInstance().sendFinishedAchievement(player, htmlObjId);
			return;
		}
		AchievementService.getInstance().finishAchievement(actor, template.getId(), itemIds, answers);
	}
}
