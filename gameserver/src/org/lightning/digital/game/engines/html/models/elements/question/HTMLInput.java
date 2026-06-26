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

import org.lightning.digital.game.engines.html.models.InputType;
import org.lightning.digital.game.engines.html.models.elements.HTMLElement;

/**
 * @author ViAl
 *
 */
public class HTMLInput implements HTMLElement {

	private StringBuilder text;
	
	public HTMLInput(InputType inputType, String value) {
		this.text = new StringBuilder();
		this.text.append("\t\t\t\t<input type='"+inputType.toString().toLowerCase()+"'>");
		this.text.append(value);
		this.text.append("</input>\n");
	}
	
	@Override
	public String getText() {
		return this.text.toString();
	}

}
