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
package org.lightning.digital.game.handlers.instances;

import org.lightning.digital.game.engines.instance.handler.InstanceID;


/**
 * @author Cheatkiller
 *
 */
@InstanceID(301330000)
public class DanuarReliquaryInstance_L extends DanuarReliquaryInstance {
	
	 @Override
	 protected void finalSpawn() {
  	 spawn(730843, 255.66669f, 263.78525f, 241.7986f, (byte) 86); // Spawn exit portal
		 spawn(802183, 256.65f, 258.09f, 241.78f, (byte) 100);
		 //TODO
   }
}
