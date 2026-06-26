/*
 *   Lightning Digital - Aion Game Server.
 *   Copyright (C) 2017 - 2019 Lightning Digital <lightning-digital.ru>
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package org.lightning.digital.game.model;

/**
 * @author Interlude
 *
 */
public enum Color {
	NONE(0, 0f, 0f, 0f), //без цвета для TranslationSystem
	RED(1, 1.0f, 0f, 0f),
	ORANGE(2, 1.0f, 0.5f, 0f),
	YELLOW(3, 1.0f, 1.0f, 0f),
	LIME(4, 0.5f, 1.0f, 0f),
	GREEN(5, 0f, 1.0f, 0f),
	GYAN(6, 0f, 0.8f, 0.5f),
	BLUE(7, 0f, 0f, 1.0f),
	VIOLET(8, 0.5f, 0f, 1.0f),
	PINK(9, 1f, 0f, 0.5f),
	PURPLE(10, 1f, 0f, 1f),
	AZURE(11, 0f, 1.0f, 1.0f),
	BLACK(12, 0f, 0f, 0f),
	TURQUOISE(13, 0f, 1f, 0.835f), //Бирюзовый
	SCARLET(14, 1f, 0.466f, 0.466f), //Алый
	LIGHT_PURPLE(15, 0.619f, 0.517f, 0.952f),
	CREAM(16, 1f, 0.764f, 0.443f),
	//aionmix
	AIONMIX_RED(17, 0.94f, 0.41f, 0.41f),
	AIONMIX_GREEN(18, 0.64f, 0.94f, 0.41f),
	AIONMIX_BLUE(19, 0.41f, 0.62f, 0.94f),
	AIONMIX_YELLOW(20, 0.94f, 0.91f, 0.41f),
	AIONMIX_VIOLET(21, 0.64f, 0.41f, 0.94f),
	AIONMIX_PINK(22, 0.94f, 0.41f, 0.71f),
	AIONMIX_ORANGE(23, 0.94f, 0.67f, 0.41f),
	AIONMIX_BEIGE(24, 0.90f, 0.79f, 0.68f),

	AIONMIX_CHAT_ELYOS(25, 0.12f, 0.90f, 0.16f),
	AIONMIX_CHAT_ASMO(26, 0.01f, 0.28f, 0.99f),

	
	NOTICE(100, 0f, 1f, 0.835f),
	ELYOS(101, 0.603f, 1f, 0.682f),
	ASMODIANS(102, 0.56f, 0.647f, 1f),
	ERROR(103, 1.0f, 0f, 0f),
	SUCCESFULL(104, 0f, 1.0f, 0f),
	CANCEL(105, 1.0f, 1.0f, 0f),
	INFO(106, 0f, 1f, 0.835f);
	private int id;
	private float r;
	private float g;
	private float b;
	
	private Color(int id, float r, float g, float b) {
		this.id = id;
		this.r = r;
		this.g = g;
		this.b = b;
	}

	public int id() {
		return this.id;
	}
	
	public float getR() {
		return this.r;
	}
	
	public float getG() {
		return this.g;
	}
	
	public float getB() {
		return this.b;
	}

	public static Color getColorId(int id) {
		for (Color da : values()) {
			if (da.id() == id)
				return da;
		}
		return null;
	}
	
	public static String getColoredText(String message, Color color) {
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
				string.append("[color:").append(sub).append(";" + color.getR() + " " + color.getG() + " " + color.getB() + "]");
		}
		return string.toString();
	}
}
