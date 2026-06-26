/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 * aion-emu is free software: you can redistribute it and/or modify it under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 *
 * aion-emu is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR
 * A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.models.WorldMapType;

/**
 * This packet is notify client what map should be loaded.
 *
 * @author -Nemesiss-
 */
public class SM_PLAYER_SPAWN extends AionServerPacket {

	/**
	 * Player that is entering game.
	 */
	private final Player player;

	/**
	 * Constructor.
	 *
	 * @param player
	 */
	public SM_PLAYER_SPAWN(Player player) {
		super();
		this.player = player;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected void writeImpl(AionConnection con) {
		writeD(player.isInInstance() ? ((1 << 31) + player.getInstanceId()) : player.getWorldId()); // world or instId
		writeD(player.getWorldId());// world + chnl ?
		writeD(0x00); // unk
		writeC(WorldMapType.getWorld(player.getWorldId()).isPersonal() ? 1 : 0);
		writeF(player.getX()); // x
		writeF(player.getY()); // y
		writeF(player.getZ()); // z
		writeC(player.getHeading()); // heading
		writeD(0); // new 2.5
		writeD(0); // new 2.5
		// 1 - Azphels Curse, too much low level player killed
		// 2 - Victorys Pledge, boost attack 15, magic boost by 95, max hp by 440, healing boost by 30
		// 3 - Victorys Pledge, boost attack 20, magic boost by 105, max hp by 520, healing boost by 30
		// 4 - Victorys Pledge, boost attack 20, magic boost by 115, max hp by 600, healing boost by 30
		// 5 - Victorys Pledge, boost attack 25, magic boost by 125, max hp by 680, healing boost by 50
		// 6 - Victorys Pledge, boost attack 25, magic boost by 125, max hp by 680, healing boost by 50
		// 7 - Boost Moral, boost pvp physical and magical defense by 90%, movement speed by 50%, magical resist by 9999, all altered state resist by 1000
		// 8 - Boost Moral, boost pvp physical and magical defense by 90%, movement speed by 50%, magical resist by 9999, all altered state resist by 1000
		// 9 - I never lose, boost pvp physical/magical attack/defense by 10%
		if (player.getSKInfo().getRank() > 0) {
			writeD(1);
		}  else {
			writeD(0);
		}
		if (World.getInstance().getWorldMap(player.getWorldId()).getTemplate().getBeginnerTwinCount() > 0)
			writeC(1);
		else
			writeC(0);
		writeD(0); // 4.0
		writeC(0); // 4.7
	}

}
