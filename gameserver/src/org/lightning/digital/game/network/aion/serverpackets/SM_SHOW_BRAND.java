/**
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import org.lightning.digital.game.engines.events.restrictions.RestrictionEventManager;
import org.lightning.digital.game.engines.events.restrictions.models.EventRestrictionType;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author Sweetkr
 */
public class SM_SHOW_BRAND extends AionServerPacket {

	private final int brandId;
	private final int targetObjectId;
	private final boolean league;

	public SM_SHOW_BRAND(int brandId, int targetObjectId) {
		this.brandId = brandId;
		this.targetObjectId = targetObjectId;
		league = false;
	}

	public SM_SHOW_BRAND(int brandId, int targetObjectId, boolean isLeague) {
		this.brandId = brandId;
		this.targetObjectId = targetObjectId;
		league = isLeague;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeH(league ? 0x02 : 0x01);
		writeD(0x01); // unk
		writeD(brandId);
		writeD(RestrictionEventManager.getInstance().isRestricted(con.getActivePlayer(), EventRestrictionType.SHOW_BRAND) ? 0 : targetObjectId);
		if (league) {
			writeD(2);
			writeD(0);
			writeD(0);
		}
		System.out.println("SHOW");
	}

}