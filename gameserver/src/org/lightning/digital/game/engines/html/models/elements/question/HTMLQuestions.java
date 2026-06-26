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
package org.lightning.digital.game.engines.html.models.elements.question;

import java.util.LinkedList;
import java.util.List;

import org.lightning.digital.game.engines.html.models.elements.HTMLElement;


/**
 * @author ViAl
 *
 */
public class HTMLQuestions implements HTMLElement {

	private StringBuilder text;
	private List<HTMLQuestion> questions;
	
	public HTMLQuestions() {
		this.text = new StringBuilder();
		this.questions = new LinkedList<HTMLQuestion>();
	}
	
	public void addQuestion(HTMLQuestion question) {
		this.questions.add(question);
	}
	
	@Override
	public String getText() {
		this.text.append("\t<questions>\n");
		for(HTMLQuestion q : questions)
			this.text.append(q.getText());
		this.text.append("\t</questions>\n");
		
		return this.text.toString();
	}

}
