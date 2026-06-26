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
package org.lightning.digital.game.services.html;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.HTMLQuestionsDAO;
import org.lightning.digital.game.database.dao.HTMLQuestionsUsageDAO;
import org.lightning.digital.game.engines.html.HTMLEngine;
import org.lightning.digital.game.engines.html.handler.HTMLHandler;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.Gender;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.html.HTMLVisibleType;
import org.lightning.digital.game.model.html.HtmlQuestion;
import org.lightning.digital.game.services.custom.TranslationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class HtmlQuestionsService {

	private final Logger log = LoggerFactory.getLogger(HtmlQuestionsService.class);
	private Map<Integer, HtmlQuestion> handlers = new HashMap<>();
	
	public HtmlQuestionsService() {
		this.handlers = getDAO().loadQuestions();
		log.info("[HtmlQuestionsService]: Load service.");
	}
	
	public Map<Integer, HtmlQuestion> getQuestions() {
		return handlers;
	}
	
	public void onLogin(Player player) {
		for (HtmlQuestion question : handlers.values()) {
			if (checkCondition(player, question)) {				
				return;
			}
			HTMLHandler handler = HTMLEngine.getInstance().getNotCachedHTMLHandler("html_questions", player, question);
			HTMLEngine.getInstance().sendHandler(player, handler);
			TranslationService.getInstance().sendColorMessage(player, Color.SUCCESFULL, 
					"У Вас появилось новое окно действия.",
					"You have a new action window.",
					"你有一个新的操作窗口。");
		}
	}
	
	public void sendAnswer(Player player, HtmlQuestion env, String answer) {
		getLogDAO().sendUse(player, env, answer);
		TranslationService.getInstance().sendColorMessage(player, Color.SUCCESFULL, 
				"Ваш ответ успешно зарегистрирован.",
				"Your response was registered successfully.",
				"您的回复已成功注册。");
	}
	
	private boolean checkCondition(Player player, HtmlQuestion env) {
		//Player class check
		if(env.getPlayerClass() == null)
			return true;
		if (env.getPlayerClass() != PlayerClass.ALL && !env.getPlayerClass().equals(player.getCommonData().getPlayerClass()))
			return true;
		//Race check
		if (env.getRace() == null)
			return true;
		if (env.getRace() != Race.PC_ALL && !env.getRace().equals(player.getCommonData().getRace()))
			return true;
		//Gender check
		if (env.getGender() != Gender.ALL && !env.getGender().equals(player.getCommonData().getGender()))
			return true;
		//Level check
		if (player.getCommonData().getLevel() < env.getMinLevel() && player.getCommonData().getLevel() > env.getMaxLevel())
			return true;
		//Check player use
		if (env.getType() == HTMLVisibleType.PLAYER)
			return getLogDAO().checkPlayer(player.getObjectId(), env.getId());
		//Check account use
		if (env.getType() == HTMLVisibleType.ACCOUNT)
			return getLogDAO().checkAccount(player.getPlayerAccount().getId(), env.getId());
		return false;
	}
	
	private HTMLQuestionsDAO getDAO() {
		return MySQLDataBaseLoader.get(HTMLQuestionsDAO.class);
	}
	
	private HTMLQuestionsUsageDAO getLogDAO() {
		return MySQLDataBaseLoader.get(HTMLQuestionsUsageDAO.class);
	}
	
	private static HtmlQuestionsService instance = new HtmlQuestionsService();

	public static HtmlQuestionsService getInstance() {
		return instance;
	}
}
