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
package org.lightning.digital.game.utils.xml;

import java.lang.annotation.Annotation;
import java.lang.annotation.AnnotationFormatError;
import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.adapters.XmlAdapter;

/**
 * @author Rolandas
 *
 */
public class CaseInsensitiveEnumAdapter<E extends Enum<E>> extends XmlAdapter<String, E> {

	private Map<String, Enum<E>> annotationValueToEnum = new HashMap<>();
	private Map<Enum<E>, String> enumToAnnotationValue = new HashMap<>();

	public CaseInsensitiveEnumAdapter(Class<E> clazz) {
		try {
			for (E each : clazz.getEnumConstants()) {
				Annotation[] annotations = clazz.getField(each.name()).getAnnotations();
				boolean added = false;
				for (Annotation annotation : annotations) {
					if (annotation instanceof XmlEnumValue) {
						String value = ((XmlEnumValue) annotation).value().toLowerCase();
						if (annotationValueToEnum.containsKey(value))
							throw new AnnotationFormatError("Duplicate annotation '" + value + "' in enum class " + clazz.getCanonicalName());
						annotationValueToEnum.put(value, each);
						enumToAnnotationValue.put(each, value);
						added = true;
					}
				}
				if (!added) {
					annotationValueToEnum.put(each.name().toLowerCase(), each);
					enumToAnnotationValue.put(each, each.name());
				}
			}
		}
		catch (NoSuchFieldException | SecurityException e) {
			e.printStackTrace();
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public E unmarshal(String v) throws Exception {
		return (E) annotationValueToEnum.get(v.trim().toLowerCase());
	}

	@Override
	public String marshal(E v) throws Exception {
		return enumToAnnotationValue.get(v);
	}
}
