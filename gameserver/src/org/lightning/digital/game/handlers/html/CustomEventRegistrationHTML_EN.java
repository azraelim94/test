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

import org.lightning.digital.game.engines.events.services.CustomEventsService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.html.handler.GeneralHTMLHandler;
import org.lightning.digital.game.engines.html.handler.HTMLName;
import org.lightning.digital.game.engines.html.models.InputType;
import org.lightning.digital.game.engines.html.models.elements.HTMLPollIntroduction;
import org.lightning.digital.game.engines.html.models.elements.HTMLPollTitle;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLQuestion;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLQuestions;
import org.lightning.digital.game.engines.html.models.elements.question.HTMLSelect;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author ViAl
 *
 */
@HTMLName("custom_events_registration_en")
public class CustomEventRegistrationHTML_EN extends GeneralHTMLHandler {
	
	private CustomEvent event;
	
	public CustomEventRegistrationHTML_EN() {
		super();
	}

	@Override
	public void initData(Object... data) {
		this.event = (CustomEvent) data[0];
	}

	@Override
	public void initElements() {
		addElement(new HTMLPollTitle("Opened registration on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\"."));
		addElement(new HTMLPollIntroduction(event.getDescriptions().getDescription(Language.ENGLISH).getDialog()));
		HTMLQuestions questions = new HTMLQuestions();
		HTMLQuestion question = new HTMLQuestion();
		HTMLSelect select = new HTMLSelect();
		select.addInput(InputType.RADIO, "Yes");
		select.addInput(InputType.RADIO, "No");
		question.setSelect(select);
		questions.addQuestion(question);
		addElement(questions);
	}
	
	@Override
	public void handle(Player actor, int htmlObjId, List<Integer> itemIds,
			String answers) {
		if(answers.contains("1"))
			CustomEventsService.getInstance().registerPlayer(actor, event);
	}
}
