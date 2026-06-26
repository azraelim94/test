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
package org.lightning.digital.game.engines.html.models.elements;

import org.lightning.digital.game.engines.html.models.FontColor;

/**
 * @author ViAl
 *
 */
public class HTMLPollTitle implements HTMLElement {
	
	private StringBuilder text;
	
	public HTMLPollTitle() {
		this("");
	}
	
	public HTMLPollTitle(String title) {
		this(title, FontColor.BLACK);
	}
	
	public HTMLPollTitle(String title, FontColor textColor) {
		this(title, String.valueOf(textColor.getHexColor()));
	}
	
	public HTMLPollTitle(String title, String hexColor) {
		this.text = new StringBuilder();
		this.text.append("\t<poll_title>\n");
		this.text.append("\t\t<![CDATA[");
		this.text.append("<font color='"+hexColor+"'>"+title+"</font>");
		this.text.append("]]>\n");
		this.text.append("\t</poll_title>\n");
	}

	@Override
	public String getText() {
		return text.toString();
	}
}
