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

import java.util.List;

import org.lightning.digital.game.engines.html.handler.GeneralHTMLHandler;
import org.lightning.digital.game.engines.html.handler.HTMLName;
import org.lightning.digital.game.engines.html.models.FontColor;
import org.lightning.digital.game.engines.html.models.elements.HTMLPollIntroduction;
import org.lightning.digital.game.engines.html.models.elements.HTMLPollTitle;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLQuestion;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLQuestions;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.html.HtmlQuestion;
import org.lightning.digital.game.services.html.HtmlQuestionsService;

/**
 * @author WeRn
 *
 */
@HTMLName("html_questions")
public class HtmlQuestionsHTML extends GeneralHTMLHandler {
	
	@SuppressWarnings("unused")
	private Player player;
	private HtmlQuestion question;
	
	public HtmlQuestionsHTML() {
		super();
	}

	@Override
	public void initData(Object... data) {
		this.player = (Player) data[0];
		this.question = (HtmlQuestion) data[1];
	}

	@Override
	public void initElements() {
		//html engine
		addElement(new HTMLPollTitle("<center>" + this.question.getTitle() + "</center>", "ACFF00"));	
		addElement(new HTMLPollIntroduction(this.question.getText()));
		addElement(new HTMLPollIntroduction("Максимальная длинна ответа: 255 символов.", FontColor.RED));
		HTMLQuestions questions = new HTMLQuestions();
		HTMLQuestion question = new HTMLQuestion("Введите Ваш ответ:");
		question.setEditInput("Edit input here");
		questions.addQuestion(question);
		addElement(questions);
	}
	
	@Override
	public void handle(Player actor, int htmlObjId, List<Integer> itemIds, String answers) {
		HtmlQuestionsService.getInstance().sendAnswer(actor, this.question, answers);
	}
}
