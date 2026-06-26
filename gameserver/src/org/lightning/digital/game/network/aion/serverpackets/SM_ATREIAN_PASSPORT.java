/**
 * This file is part of Aion-Lightning <aion-lightning.org>.
 *
 *  Aion-Lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 2 of the License, or
 *  (at your option) any later version.
 *
 *  Aion-Lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details. *
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Aion-Lightning.
 *  If not, see <http://www.gnu.org/licenses/>.
 *
 *
 * Credits goes to all Open Source Core Developer Groups listed below
 * Please do not change here something, ragarding the developer credits, except the "developed by XXXX".
 * Even if you edit a lot of files in this source, you still have no rights to call it as "your Core".
 * Everybody knows that this Emulator Core was developed by Aion Lightning 
 * @-Aion-Unique-
 * @-Aion-Lightning
 * @Aion-Engine
 * @Aion-Extreme
 * @Aion-NextGen
 * @Aion-Core Dev.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import org.lightning.digital.game.model.account.Passport;
import org.lightning.digital.game.model.account.PassportsList;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author ViAl
 */
public class SM_ATREIAN_PASSPORT extends AionServerPacket {

	private PassportsList passports;
	private int stamps;
	private int year;
	private int month;

	public SM_ATREIAN_PASSPORT(PassportsList passports, int stamps, int year, int month) {
		this.passports = passports;
		this.stamps = stamps;
		this.month = month;
		this.year = year;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeH(year);
		writeH(month);
		writeH(0);// unk //can be variable
		writeH(passports.getAllPassports().size());
		
		for (Passport pp : passports.getAllPassports()) {
			writeD(pp.getId());
			writeD(stamps);
			writeH(pp.getRewardStatus());
			writeH(0);
			writeD((int) (pp.getArriveDate().getTime() / 1000));
		}
	}
}
