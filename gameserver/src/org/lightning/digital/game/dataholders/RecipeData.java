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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.templates.recipe.RecipeTemplate;

/**
 * @author ATracer, MrPoke, KID
 */
@XmlRootElement(name = "recipe_templates")
@XmlAccessorType(XmlAccessType.FIELD)
public class RecipeData {
	
	@XmlElement(name = "recipe_template")
	protected List<RecipeTemplate> list;
	
	@XmlTransient
	private Map<Integer, RecipeTemplate> recipeData = new HashMap<>();
	
	@XmlTransient
	private List<RecipeTemplate> elyos = new ArrayList<>();
	
	@XmlTransient
	private List<RecipeTemplate> asmos = new ArrayList<>();
	
	@XmlTransient
	private List<RecipeTemplate> any = new ArrayList<>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		for (RecipeTemplate it : list) {
			recipeData.put(it.getId(), it);
			if (it.getAutoLearn() == 0)
				continue;
			
			switch(it.getRace()) {
				case ASMODIANS:
					asmos.add(it);
					break;
				case ELYOS:
					elyos.add(it);
					break;
				case PC_ALL:
					any.add(it);
					break;
			}
		}
		list = null;
	}
	
	public List<RecipeTemplate> getAutolearnRecipes(Race race, int skillId, int maxLevel) {
		List<RecipeTemplate> list = new ArrayList<>();
		switch(race) {
			case ASMODIANS:
				for(RecipeTemplate recipe : asmos)
					if(recipe.getSkillid() == skillId && recipe.getSkillpoint() <= maxLevel)
						list.add(recipe);
				break;
			case ELYOS:
				for(RecipeTemplate recipe : elyos)
					if(recipe.getSkillid() == skillId && recipe.getSkillpoint() <= maxLevel)
						list.add(recipe);
				break;
		}
		
		for(RecipeTemplate recipe : any)
			if(recipe.getSkillid() == skillId && recipe.getSkillpoint() <= maxLevel)
				list.add(recipe);
		
		return list;
	}

	public RecipeTemplate getRecipeTemplateById(int id) {
		return recipeData.get(id);
	}

	public Map<Integer, RecipeTemplate> getRecipeTemplates() {
		return recipeData;
	}

	/**
	 * @return recipeData.size()
	 */
	public int size() {
		return recipeData.size();
	}
}
