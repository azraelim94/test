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

import org.lightning.digital.game.engines.html.models.InputType;
import org.lightning.digital.game.engines.html.models.elements.HTMLElement;

/**
 * @author ViAl
 *
 */
public class HTMLSelect implements HTMLElement {

	private StringBuilder text;
	private List<HTMLInput> inputs;
	
	public HTMLSelect() {
		this.text = new StringBuilder();
		this.inputs = new LinkedList<HTMLInput>();
	}
	
	public void addInput(InputType inputType, String value) {
		inputs.add(new HTMLInput(inputType, value));
	}
	
	@Override
	public String getText() {
		this.text.append("\t\t\t<select>\n");
		for(HTMLInput i : inputs)
			this.text.append(i.getText());
		this.text.append("\t\t\t</select>\n");
		
		return text.toString();
	}

}
