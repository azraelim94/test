/*
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.events.rukibikiCircusTroupe;

import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAY_MOVIE;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.knownlist.Visitor;

/**
 *
 * @author Ritsu
 */
@AIName("solidironchain")
public class SolidIronChainAI2 extends AggressiveNpcAI2 
{

	@Override
	public boolean canThink() 
	{
		return false;
	}

	private AtomicBoolean moviePlayed = new AtomicBoolean();

	@Override
	protected void handleDespawned() 
	{
		super.handleDespawned();
		if (moviePlayed.compareAndSet(false, true))
		{
			getPosition().getWorldMapInstance().doOnAllPlayers(new Visitor<Player>() 
				{

				@Override
				public void visit(Player p) 
				{
					PacketSendUtility.sendPacket(p, new SM_PLAY_MOVIE(0, 983));
				}

				});
		}
	}

}
