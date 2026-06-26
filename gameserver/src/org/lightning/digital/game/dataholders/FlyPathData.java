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

import org.lightning.digital.game.model.templates.flypath.FlyPathEntry;

/**
 * @author KID
 */
@XmlRootElement(name = "flypath_template")
@XmlAccessorType(XmlAccessType.FIELD)
public class FlyPathData {
	
	@XmlElement(name = "flypath_location")
	private List<FlyPathEntry> list;

	@XmlTransient
	private Map<Short, FlyPathEntry> loctlistData = new HashMap<>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		for (FlyPathEntry loc : list) {
			loctlistData.put(loc.getId(), loc);
		}
	}

	public int size() {
		return loctlistData.size();
	}

	public FlyPathEntry getPathTemplate(short id) {
		return loctlistData.get(id);
	}
}
