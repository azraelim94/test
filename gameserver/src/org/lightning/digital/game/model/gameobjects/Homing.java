/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.gameobjects;

import org.apache.commons.lang3.StringUtils;
import org.lightning.digital.game.controllers.NpcController;
import org.lightning.digital.game.model.stats.container.HomingGameStats;
import org.lightning.digital.game.model.stats.container.NpcLifeStats;
import org.lightning.digital.game.model.templates.item.ItemAttackType;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;

/**
 * @author ATracer
 */
public class Homing extends SummonedObject<Creature> {

	/**
	 * Number of performed attacks
	 */
	private int attackCount;
	
	private int skillId;
	
	/**
	 * @param objId
	 * @param controller
	 * @param spawnTemplate
	 * @param objectTemplate
	 * @param level
	 */
	public Homing(int objId, NpcController controller, SpawnTemplate spawnTemplate, NpcTemplate objectTemplate, byte level, int skillId) {
		super(objId, controller, spawnTemplate, objectTemplate, level);
		this.skillId = skillId;
	}
	
	@Override
	protected void setupStatContainers(byte level) {
		setGameStats(new HomingGameStats(this));
		setLifeStats(new NpcLifeStats(this));
	}

	/**
	 * @param attackCount
	 *          the attackCount to set
	 */
	public void setAttackCount(int attackCount) {
		this.attackCount = attackCount;
	}

	/**
	 * @return the attackCount
	 */
	public int getAttackCount() {
		return attackCount;
	}

	/**
	 * @return NpcObjectType.HOMING
	 */
	@Override
	public NpcObjectType getNpcObjectType() {
		return NpcObjectType.HOMING;
	}

	@Override
	public String getMasterName() {
		return StringUtils.EMPTY;
	}

	@Override
	public ItemAttackType getAttackType() {
		if (getName().contains("fire"))
			return ItemAttackType.MAGICAL_FIRE;
		else if (getName().contains("stone") || getName().equals("gryphu"))
			return ItemAttackType.MAGICAL_EARTH;
		else if (getName().contains("water"))
			return ItemAttackType.MAGICAL_WATER;
		else if ((getName().contains("wind")) || (getName().contains("cyclone")) || (getName().contains("elemental")))
			return ItemAttackType.MAGICAL_WIND;
		return ItemAttackType.PHYSICAL;
	}
	
	public int getSkillId() {
		return skillId;
	}
}
