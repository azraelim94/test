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
package org.lightning.digital.game.dataholders;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.templates.portal.PortalDialog;
import org.lightning.digital.game.model.templates.portal.PortalPath;
import org.lightning.digital.game.model.templates.portal.PortalScroll;
import org.lightning.digital.game.model.templates.portal.PortalUse;

/**
 *
 * @author xTz
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
    "portalUse",
    "portalDialog",
    "portalScroll"
})
@XmlRootElement(name = "portal_templates2")
public class Portal2Data {

    @XmlElement(name = "portal_use")
    protected List<PortalUse> portalUse;
    
    @XmlElement(name = "portal_dialog")
    protected List<PortalDialog> portalDialog;
    
    @XmlElement(name = "portal_scroll")
    protected List<PortalScroll> portalScroll;

	@XmlTransient
	private Map<Integer, PortalUse> portalUses = new HashMap<>();
	
	@XmlTransient
	private Map<Integer, PortalDialog> portalDialogs = new HashMap<>();
	
	@XmlTransient
	private Map<String, PortalScroll> portalScrolls = new HashMap<>();

	void afterUnmarshal(Unmarshaller unmarshaller, Object parent) {
		if (portalUse != null) {
			for (PortalUse portal : portalUse) {
				portalUses.put(portal.getNpcId(), portal);
			}
		}
		if (portalDialog != null) {
			for (PortalDialog portal : portalDialog) {
				portalDialogs.put(portal.getNpcId(), portal);
			}
		}
		if (portalScroll != null) {
			for (PortalScroll portal : portalScroll) {
				portalScrolls.put(portal.getName(), portal);
			}
		}
	}

	public int size() {
		return portalScrolls.size() + portalDialogs.size() + portalUses.size();
	}

	public PortalPath getPortalDialog(int npcId, int dialogId, Race race) {
		PortalDialog portal = portalDialogs.get(npcId);
		if (portal != null) {
			for (PortalPath path : portal.getPortalPath()) {
				if (path.getDialog() == dialogId && (race.equals(path.getRace()) 
						|| path.getRace().equals(Race.PC_ALL))) {
					return path;
				}
			}
		}
		return null;
	}

	public boolean isPortalNpc(int npcId) {
		return  portalUses.get(npcId) != null || portalDialogs.get(npcId) != null;
	}

	public PortalUse getPortalUse(int npcId) {
		return portalUses.get(npcId);
	}

	public PortalScroll getPortalScroll(String name) {
		return portalScrolls.get(name);
	}
	
	public int getTeleportDialogId(int npcId) {
		PortalDialog portal = portalDialogs.get(npcId);
		return portal == null ? 1011 : portal.getTeleportDialogId();
	}
}
