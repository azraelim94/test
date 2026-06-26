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

import org.lightning.digital.game.engines.html.models.FontColor;
import org.lightning.digital.game.engines.html.models.InputType;
import org.lightning.digital.game.engines.html.models.elements.HTMLElement;

/**
 * @author ViAl
 *
 */
public class HTMLQuestion implements HTMLElement {

	private StringBuilder text;
	private HTMLSelect select;
	private HTMLInput editInput;
	
	public HTMLQuestion() {
		this("");
	}
	
	public HTMLQuestion(String title) {
		this(title, FontColor.BLACK);
	}
	
	public HTMLQuestion(String title, FontColor textColor) {
		this(title, String.valueOf(textColor.getHexColor()));
	}
	
	public HTMLQuestion(String title, String hexColor) {
		this.text = new StringBuilder();
		this.text.append("\t\t<question>\n");
		this.text.append("\t\t\t<title>\n");
		this.text.append("\t\t\t\t<![CDATA[\n");
		this.text.append("\t\t\t\t\t<font color='"+hexColor+"'>"+title+"</font>\n");
		this.text.append("\t\t\t\t]]>\n");
		this.text.append("\t\t\t</title>\n");
	}
	
	public void setSelect(HTMLSelect select) {
		this.select = select;
	}
	
	public void setEditInput(String text) {
		this.editInput = new HTMLInput(InputType.EDIT, text);
	}
	
	@Override
	public String getText() {
		if(this.select != null)
			this.text.append(select.getText());
		if(this.editInput != null)
			this.text.append(editInput.getText());
		this.text.append("\t\t</question>");
		return text.toString();
	}

}
