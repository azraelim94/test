/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.instances;

import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.WorldPosition;

import com.aionemu.commons.utils.Rnd;

/**
 * @author xTz, Ritsu, Tibald
 */
@InstanceID(310110000)
public class TheobomosLabInstance extends GeneralInstanceHandler {
	
	private boolean isInstanceDestroyed;
	private boolean isDead1 = false;
	private boolean isDead2 = false;
	
	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		if(isInstanceDestroyed)
			return;
		Creature master = npc.getMaster();
		if (master instanceof Player)
			return;

		int npcId = npc.getNpcId();
		switch (npcId) {
			case 280971:
			case 280972: {
				if(guardDie(npc))
				removeBuff();
			}
		}
	}
        
	
/**	@Override
	public void onEnterInstance(Player player) 
	{
		final QuestState qs = player.getQuestStateList().getQuestState(1094);
		if (qs != null && qs.getStatus() == QuestStatus.COMPLETE) 
			doors.get(37).setOpen(true);
		else
			doors.get(37).setOpen(false);
	}//this door is static door, so we cant control it.
	*/
	
	@Override
	public void onInstanceDestroy() {
		isDead1 = false;
		isDead2 = false;
		isInstanceDestroyed = true;
	}
	
	private boolean guardDie(Npc npc) {
		WorldPosition p = npc.getPosition();
		int npcId = npc.getNpcId();
		Npc orb = getNpc(280973);
		if(MathUtil.getDistance(orb, npc) <= 7) {
			switch (npcId) {
				case 280971: {
					isDead1 = true;
					break;
				}
				case 280972: {
					isDead2 = true;
					break;
				}
			}
			return true;
		}
		else {
			npc.getController().onDelete();
			spawn(npcId, p.getX(), p.getY(), p.getZ(), (byte) 41);
			return false;
		}
	}
	
	private void removeBuff() {
		ThreadPoolManager.getInstance().schedule(() ->  {
				if(!isInstanceDestroyed && isDead1 && isDead2) {
					getNpc(214668).getEffectController().removeEffect(18481);
					getNpc(280973).getController().onDelete();
				}
		}, 1000);
	}
        
        @Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		if (Rnd.get(1, 100) > 50) {
			switch(Rnd.get(1, 3)) {
				case 1:
					spawn(798223, 256.26215f, 512.9742f, 187.79453f, (byte) 0);
					break;
				case 2:
					spawn(798223, 360.16098f, 526.9446f, 186.20251f, (byte) 105);
					break;
				case 3:
					spawn(798223, 476.77145f, 541.5697f, 187.79453f, (byte) 90);
					break;
			}
		}
	}
}
