/*
 * M.O.G. Devs Team
 * www.mmorpg-onlinegames.ru
 * Teg's {/aiononline, /eveonline}
 *
 * AG Point
 */
package org.lightning.digital.game.model;

/**
 * @author Dision
 */
public class AGPoint {

	private Integer ap;
	private Integer gp;

	public AGPoint(int ap, int gp) {
		this.ap = ap;
		this.gp = gp;
	}

	public Integer getAP() {
		return this.ap;
	}

	public Integer getGP() {
		return this.gp;
	}
	
}
