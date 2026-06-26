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
package org.lightning.digital.game.services.custom;

/**
 * @author ViAl
 *
 */
public class ColoredMessagesService {

	public static String getColoredText(String message, float r, float g, float b) {
		StringBuilder string = new StringBuilder();
		byte pieces = (byte) Math.ceil(message.length() / 5 + 1);
		for (byte piece = 0; piece < pieces; piece++) {
			int from = piece * 5, to = (piece + 1) * 5;
			if (from < 0)
				from = 0;
			if (to > message.length())
				to = message.length();
			String sub = message.substring(from, to);
			if (sub.length() > 0)
				string.append("[color:").append(sub).append(";"+r+" "+g+" "+b+"]");
		}
		return string.toString();
	}
}
