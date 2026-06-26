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

import org.lightning.digital.game.engines.html.handler.GeneralHTMLHandler;
import org.lightning.digital.game.engines.html.handler.HTMLName;
import org.lightning.digital.game.engines.html.models.FontColor;
import org.lightning.digital.game.engines.html.models.InputType;
import org.lightning.digital.game.engines.html.models.elements.HTMLPollIntroduction;
import org.lightning.digital.game.engines.html.models.elements.HTMLPollTitle;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLQuestion;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLQuestions;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLSelect;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.report.ReportService;

/**
 * @author ViAl
 *
 */
@HTMLName("report")
public class ReportHTMLHandler extends GeneralHTMLHandler {
	
	private String reportedName;
	
	public ReportHTMLHandler() {
		super();
	}

	@Override
	public void initData(Object... data) {
		this.reportedName = (String) data[0];
	}

	@Override
	public void initElements() {
		addElement(new HTMLPollTitle("<center>1</center>", FontColor.WHITE));
		addElement(new HTMLPollIntroduction("<center>Вы собираетесь пожаловаться на персонажа <font color='FF0000'>"+reportedName+"</font>.<br><br> Выберите причину жалобы:<br></center>"));
		HTMLQuestions questions = new HTMLQuestions();
		HTMLQuestion question = new HTMLQuestion();
		HTMLSelect select = new HTMLSelect();
		select.addInput(InputType.RADIO, "1) Использование читов(ноаним, л2пх, спидхак и т.д.)");
		select.addInput(InputType.RADIO, "2) Оскорбительная лексика(маты, оскорбления)");
		select.addInput(InputType.RADIO, "3) Сговор в FFA");
		select.addInput(InputType.RADIO, "4) Другое");
		question.setSelect(select);
		questions.addQuestion(question);
		question = new HTMLQuestion("<center>Описание нарушения:</center>");
		question.setEditInput("...");
		questions.addQuestion(question);
		addElement(questions);
	}
	
	@Override
	public void handle(Player actor, int htmlObjId, List<Integer> itemIds,
			String answers) {
		answers = answers.replaceAll("\"", "");
		String[] data = answers.split(",");
		Integer reportReason = Integer.valueOf(data[0]);
		String reportDescription = data.length == 2 ? data[1] : "";
		ReportService.sendReport(actor, reportedName, reportReason, reportDescription);
	}
}
