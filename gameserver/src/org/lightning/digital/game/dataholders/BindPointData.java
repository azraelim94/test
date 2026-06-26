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

import org.lightning.digital.game.model.templates.BindPointTemplate;

/**
 * @author avol
 */
@XmlRootElement(name = "bind_points")
@XmlAccessorType(XmlAccessType.FIELD)
public class BindPointData {

	@XmlElement(name = "bind_point")
	private List<BindPointTemplate> bplist;

	@XmlTransient
	private Map<Integer, BindPointTemplate> bindplistData = new HashMap<>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		for (BindPointTemplate bind : bplist) {
			bindplistData.put(bind.getNpcId(), bind);
		}
	}

	public int size() {
		return bindplistData.size();
	}

	public BindPointTemplate getBindPointTemplate(int npcId) {
		return bindplistData.get(npcId);
	}
}
