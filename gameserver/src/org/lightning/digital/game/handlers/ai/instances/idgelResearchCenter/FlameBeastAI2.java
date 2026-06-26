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
package org.lightning.digital.game.handlers.ai.instances.idgelResearchCenter;

import java.util.List;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.WorldMapInstance;


/**
 * @author Ritsu
 *
 */
@AIName("flamebeast")
public class FlameBeastAI2 extends AggressiveNpcAI2 
{
	
	@Override
	protected void handleSpawned() 
	{
		super.handleSpawned();
		SkillEngine.getInstance().getSkill(getOwner(), 21121, 30, getOwner()).useWithoutPropSkill();
	}

	@Override
	protected void handleCreatureSee(Creature creature) 
	{
		checkDistance(this, creature);
	}

	@Override
	protected void handleCreatureMoved(Creature creature)
	{
		checkDistance(this, creature);
	}

	private void checkDistance(NpcAI2 ai, Creature creature) 
	{
		Npc marabata = getPosition().getWorldMapInstance().getNpc(230107);
		if (creature instanceof Npc)
		{
			if (marabata != null && MathUtil.isIn3dRange(getOwner(), marabata, 8) && marabata.getEffectController().hasAbnormalEffect(21121))
			{
				WorldMapInstance instance = getPosition().getWorldMapInstance();
				SkillEngine.getInstance().getSkill(marabata, 21122, 30, marabata).useSkill();
				SkillEngine.getInstance().getSkill(getOwner(), 21122, 30, getOwner()).useSkill();
				deleteNpcs(instance.getNpcs(284642));
			}
		}
	}
	
	private void deleteNpcs(List<Npc> npcs)
	{
		for (Npc npc : npcs) {
			if (npc != null)
				npc.getController().onDelete();
		}
	}

}


