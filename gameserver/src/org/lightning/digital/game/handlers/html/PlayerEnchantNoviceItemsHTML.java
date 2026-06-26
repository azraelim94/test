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
package org.lightning.digital.game.handlers.html;

import java.util.ArrayList;
import java.util.List;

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
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.CustomItemService;
import org.lightning.digital.game.services.custom.TranslationService;

/**
 * @author WeRn
 *
 */
@HTMLName("player_enchant_novice_items")
public class PlayerEnchantNoviceItemsHTML extends GeneralHTMLHandler {
	
	private Player player;
	
	public PlayerEnchantNoviceItemsHTML() {
		super();
	}

	@Override
	public void initData(Object... data) {
		this.player = (Player) data[0];
	}

	@Override
	public void initElements() {
		//messages
		String title = null;
		String message = null;
		String button = null;
		switch(player.getLanguage()) {
			case RUSSIAN:
				title = "Усиление предметов новичка Атреи";
				message = "Выберите необходимый предмет для усиления.";
				button = "Усилить";
				break;
			case ENGLISH:
				title = "Strengthening novice Atreus items";
				message = "Select the desired item to enhance.";
				button = "Enchant";
				break;
			case CHINA:
				title = "强化新手阿特鲁斯物品";
				message = "选择要增强的所需项目。";
				button = "附魔";
				break;
		}	
		//items add
		List<Integer> rewardList = new ArrayList<>();
		rewardList.add(101301289);
		rewardList.add(100901398);
		rewardList.add(101701389);
		rewardList.add(100201532);
		rewardList.add(100001769);
		rewardList.add(100101357);
		rewardList.add(101501379);
		rewardList.add(115001799);
		rewardList.add(115001800);
		rewardList.add(100501334);
		rewardList.add(100601453);
		rewardList.add(101801245);
		rewardList.add(101901154);
		rewardList.add(102101089);
		rewardList.add(102001272);
		rewardList.add(101303000);
		rewardList.add(100903000);
		rewardList.add(101703000);
		rewardList.add(100203000);
		rewardList.add(100003000);
		rewardList.add(100103000);
		rewardList.add(101503000);
		rewardList.add(101503001);
		rewardList.add(100503000);
		rewardList.add(100603000);
		rewardList.add(101803000);
		rewardList.add(101903000);
		rewardList.add(102103000);
		rewardList.add(102003000);
		rewardList.add(101303001);
		rewardList.add(100903001);
		rewardList.add(100203001);
		rewardList.add(100003001);
		rewardList.add(100103001);
		rewardList.add(101503002);
		
		//html engine
		addElement(new HTMLPollTitle("<center>"+title+"</center>", "ACFF00"));	
		addElement(new HTMLPollIntroduction(message));

		HTMLRewardInfo rewardInfo = new HTMLRewardInfo("Важно! Предмет должен находиться в Вашем инвентаре.");
		HTMLRewardItems itemRewards = new HTMLRewardItems(1);
		rewardInfo.addElement(itemRewards);
		for(Integer rewardItem : rewardList)
			itemRewards.addItem(new HTMLRewardItem(rewardItem, 1));
		addElement(rewardInfo);
		
		HTMLQuestions questions = new HTMLQuestions();
		HTMLQuestion question = new HTMLQuestion();
		HTMLSelect select = new HTMLSelect();
		select.addInput(InputType.RADIO, button);
		question.setSelect(select);
		questions.addQuestion(question);
		addElement(questions);

	}
	
	@Override
	public void handle(Player actor, int htmlObjId, List<Integer> itemIds, String answers) {
		if(answers.contains("1") && itemIds.size() == 1) {
			int itemId = itemIds.get(0);
			long count = actor.getInventory().getItemCountByItemId(itemId);
			if (count == 1) {
				CustomItemService.getInstance().enchantItem(actor, itemId, 20);
				TranslationService.getInstance().sendTranslationMessage(actor, 100046);
			}
			else
				TranslationService.getInstance().sendTranslationMessage(actor, 100045);
		}
		else
			TranslationService.getInstance().sendTranslationMessage(actor, 100044);
	}
}
