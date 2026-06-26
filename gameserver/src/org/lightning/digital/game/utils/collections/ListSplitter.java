/*
 * This file is part of aion-lightning <aion-lightning.org>.
 * 
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.utils.collections;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 *
 * @author xTz, Rolandas
 */
public class ListSplitter<T> {

	private T[] objects;
	private Class<?> componentType;
	private int splitCount;
	private int nextStartIndex = 0;
	private int length = 0;
	private boolean fetchedFirst = false;
	private boolean calledNext = false;
	private boolean emptyIsOk = false;

	@SuppressWarnings("unchecked")
	public ListSplitter(Collection<T> collection, int splitCount, boolean emptyIsOk) {
		if (collection != null && collection.size() > 0) {
			this.splitCount = splitCount;
			length = collection.size();
			this.objects = collection.toArray((T[]) new Object[length]); 
			componentType = objects.getClass().getComponentType();
		}
		this.emptyIsOk = emptyIsOk;
	}

	public List<T> getNext() {
		fetchedFirst = true;
		calledNext = true;

		if (length == 0)
			return new ArrayList<>();
		@SuppressWarnings("unchecked")
		T[] subArray = (T[]) Array.newInstance(componentType, Math.min(splitCount, length - nextStartIndex));
		if (subArray.length > 0) {
			System.arraycopy(objects, nextStartIndex, subArray, 0, subArray.length);
			nextStartIndex += subArray.length;
		}
		return Arrays.asList(subArray);
	}

	public int size() {
		return length;
	}

	public boolean isFirst() {
		return !fetchedFirst || calledNext && nextStartIndex - splitCount <= 0;
	}

	public void reset() {
		fetchedFirst = false;
		calledNext = false;
		nextStartIndex = 0;
	}

	/**
	 * Always return true even the array is empty until it was fetched with {@link #getNext()}.
	 * Allows to send empty collections as packets using while loop
	 */
	public boolean hasMore() {
		if (!emptyIsOk && length == 0)
			return false;
		calledNext = false;
		return !fetchedFirst || nextStartIndex < length;
	}

	public boolean isLast() {
		int realNextStart = calledNext ? nextStartIndex - splitCount : nextStartIndex;
		return realNextStart >= length - splitCount;
	}

}