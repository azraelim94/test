/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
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

import org.lightning.digital.game.model.siege.ArtifactLocation;
import org.lightning.digital.game.model.siege.FortressLocation;
import org.lightning.digital.game.model.siege.OutpostLocation;
import org.lightning.digital.game.model.siege.SiegeLocation;
import org.lightning.digital.game.model.siege.SourceLocation;
import org.lightning.digital.game.model.templates.siegelocation.SiegeLocationTemplate;

/**
 * @author Sarynth, antness
 */
@XmlRootElement(name = "siege_locations")
@XmlAccessorType(XmlAccessType.FIELD)
public class SiegeLocationData {

	@XmlElement(name = "siege_location")
	private List<SiegeLocationTemplate> siegeLocationTemplates;
	/**
	 * Map that contains skillId - SkillTemplate key-value pair
	 */
	@XmlTransient
	private Map<Integer, ArtifactLocation> artifactLocations = new HashMap<>();
	@XmlTransient
	private Map<Integer, FortressLocation> fortressLocations = new HashMap<>();
	@XmlTransient
	private Map<Integer, OutpostLocation> outpostLocations = new HashMap<>();
	@XmlTransient
	private Map<Integer, SourceLocation> sourceLocations = new HashMap<>();
	@XmlTransient
	private Map<Integer, SiegeLocation> siegeLocations = new HashMap<>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		artifactLocations.clear();
		fortressLocations.clear();
		outpostLocations.clear();
		sourceLocations.clear();
		siegeLocations.clear();
		for (SiegeLocationTemplate template : siegeLocationTemplates)
			switch (template.getType()) {
				case FORTRESS:
					FortressLocation fortress = new FortressLocation(template);
					fortressLocations.put(template.getId(), fortress);
					siegeLocations.put(template.getId(), fortress);
					artifactLocations.put(template.getId(), new ArtifactLocation(template));
					break;
				case ARTIFACT:
					ArtifactLocation artifact = new ArtifactLocation(template);
					artifactLocations.put(template.getId(), artifact);
					siegeLocations.put(template.getId(), artifact);
					break;
				case BOSSRAID_LIGHT:
				case BOSSRAID_DARK:
					OutpostLocation protector = new OutpostLocation(template);
					outpostLocations.put(template.getId(), protector);
					siegeLocations.put(template.getId(), protector);
					break;
				case SOURCE:
					SourceLocation source = new SourceLocation(template);
					sourceLocations.put(template.getId(), source);
					siegeLocations.put(template.getId(), source);
					break;
				default:
					break;
			}
	}

	public int size() {
		return siegeLocations.size();
	}

	public Map<Integer, ArtifactLocation> getArtifacts() {
		return artifactLocations;
	}

	public Map<Integer, FortressLocation> getFortress() {
		return fortressLocations;
	}

	public Map<Integer, OutpostLocation> getOutpost() {
		return outpostLocations;
	}

	public Map<Integer, SourceLocation> getSource() {
		return sourceLocations;
	}

	public Map<Integer, SiegeLocation> getSiegeLocations() {
		return siegeLocations;
	}

}