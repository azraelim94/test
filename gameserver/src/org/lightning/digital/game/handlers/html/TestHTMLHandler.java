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
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ViAl
 *
 */
@HTMLName("test")
public class TestHTMLHandler extends GeneralHTMLHandler {
	
	public TestHTMLHandler() {
		super();
	}
	
	@Override
	public void initData(Object... data) {
		// TODO Auto-generated method stub
	}
	
	@Override
	public void initElements() {
		addElement(new HTMLPollTitle("TEST POLL TITLE", FontColor.BLACK));
		addElement(new HTMLPollIntroduction("TEST POLL INTRODUCTION", "4CB1E5"));
		HTMLQuestions questions = new HTMLQuestions();
		HTMLQuestion question1 = new HTMLQuestion("Question number ONE");
		HTMLSelect select1 = new HTMLSelect();
		select1.addInput(InputType.RADIO, "Input 1");
		select1.addInput(InputType.RADIO, "Input 2");
		select1.addInput(InputType.RADIO, "Input 3");
		question1.setSelect(select1);
		HTMLQuestion question2 = new HTMLQuestion("Question number TWO");
		HTMLSelect select2 = new HTMLSelect();
		select2.addInput(InputType.CHECKBOX, "Input 1");
		select2.addInput(InputType.CHECKBOX, "Input 2");
		select2.addInput(InputType.CHECKBOX, "Input 3");
		question2.setSelect(select2);
		HTMLQuestion question3 = new HTMLQuestion("Question number THREE");
		question3.setEditInput("Edit input here");
		questions.addQuestion(question1);
		questions.addQuestion(question2);
		questions.addQuestion(question3);
		addElement(questions);
	}
	
	@Override
	public void handle(Player actor, int htmlObjId, List<Integer> itemIds, String answers) {
		PacketSendUtility.sendMessage(actor, "Test HTML Handler handled successfully. Answers: "+answers);
	}
}
