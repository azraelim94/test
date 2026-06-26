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
package org.lightning.digital.game.engines.html.models.elements.rewards;

import java.util.LinkedList;
import java.util.List;

import org.lightning.digital.game.engines.html.models.elements.HTMLElement;

/**
 * @author ViAl
 *
 */
public class HTMLRewardInfo implements HTMLElement {
	
	private String title = "";
	private StringBuilder text;
	private List<HTMLElement> elements;
	
	public HTMLRewardInfo(String title) {
		this.title = title;
		this.text = new StringBuilder();
		this.elements = new LinkedList<HTMLElement>();
	}
	
	public void addElement(HTMLElement e) {
		elements.add(e);
	}
	
	@Override
	public String getText() {
		this.text.append("\t<reward_info><![CDATA[");
		this.text.append(title);
		this.text.append("]]></reward_info>\n");
		for(HTMLElement i : elements)
			this.text.append(i.getText());
		return text.toString();
	}
}
