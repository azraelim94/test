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

import org.lightning.digital.game.model.templates.windstreams.WindstreamTemplate;

/**
 * @author LokiReborn
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "")
@XmlRootElement(name = "windstreams")
public class WindstreamData {
	
	@XmlElement(name="windstream")
	private List<WindstreamTemplate> wts;
	
	@XmlTransient
	private Map<Integer, WindstreamTemplate> windstreams = new HashMap<>();
		
	void afterUnmarshal(Unmarshaller u, Object parent) {
		for(WindstreamTemplate wt: wts) {
			windstreams.put(wt.getMapid(), wt);
		}
		
		wts = null;
	}
	
	public WindstreamTemplate getStreamTemplate(int mapId) {
		return windstreams.get(mapId);
	}

	/**
	 * @return items.size()
	 */
	public int size() {
		return windstreams.size();
	}
}

