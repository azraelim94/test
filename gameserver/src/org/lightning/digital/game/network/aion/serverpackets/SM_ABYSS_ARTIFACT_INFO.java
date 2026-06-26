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
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.ArrayList;
import java.util.Collection;

import org.lightning.digital.game.model.siege.ArtifactLocation;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.services.SiegeService;

public class SM_ABYSS_ARTIFACT_INFO extends AionServerPacket {

	private Collection<ArtifactLocation> locations;

	public SM_ABYSS_ARTIFACT_INFO(Collection<ArtifactLocation> collection) {
		this.locations = collection;
	}

	public SM_ABYSS_ARTIFACT_INFO(int loc) {
		locations = new ArrayList<ArtifactLocation>();
		locations.add(SiegeService.getInstance().getArtifact(loc));
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeH(locations.size());
		for (ArtifactLocation artifact : locations) {
			writeD(artifact.getLocationId() * 10 + 1);
			writeC(artifact.getStatus().getValue());
			writeD(0);
		}
	}

}