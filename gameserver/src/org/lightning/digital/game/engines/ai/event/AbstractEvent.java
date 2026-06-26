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
package org.lightning.digital.game.engines.ai.event;

import java.util.EventObject;

/**
 * @author Rolandas
 */
public abstract class AbstractEvent<SourceType> extends EventObject {

	private static final long serialVersionUID = -5493949678727753836L;

	protected Object[] callingArguments;

	private boolean handled;

	public AbstractEvent(SourceType source) {
		super(source);
	}

	@SuppressWarnings("unchecked")
	public SourceType getSource() {
		return (SourceType) super.getSource();
	}

	public boolean isHandled() {
		return handled;
	}

	public void setHandled(boolean handled) {
		this.handled = handled;
	}
}
