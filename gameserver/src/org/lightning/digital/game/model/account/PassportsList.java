/**
 * This file is part of Aion-Lightning <aion-lightning.org>.
 *
 *  Aion-Lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 2 of the License, or
 *  (at your option) any later version.
 *
 *  Aion-Lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details. *
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Aion-Lightning.
 *  If not, see <http://www.gnu.org/licenses/>.
 *
 *
 * Credits goes to all Open Source Core Developer Groups listed below
 * Please do not change here something, ragarding the developer credits, except the "developed by XXXX".
 * Even if you edit a lot of files in this source, you still have no rights to call it as "your Core".
 * Everybody knows that this Emulator Core was developed by Aion Lightning 
 * @-Aion-Unique-
 * @-Aion-Lightning
 * @Aion-Engine
 * @Aion-Extreme
 * @Aion-NextGen
 * @Aion-Core Dev.
 */
package org.lightning.digital.game.model.account;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ViAl
 */
public class PassportsList {

	private final List<Passport> passports;

	public PassportsList() {
		passports = new ArrayList<>();
	}
	
	public void addPassport(Passport passport) {
		passports.add(passport);
	}

	public void removePassport(Passport passport) {
		passports.remove(passport);
	}
	
	public Passport getPassport(int passportId, int timestamp) {
		for(Passport passport : this.passports)
			if(passport.getId() == passportId && passport.getArriveDate().getTime() / 1000 == timestamp)
				return passport;
		return null;
	}
	
	public boolean isPassportPresent(int passportId) {
	   for(Passport pp : this.passports) {
		  if (pp.getId() == passportId)
			 return true;
	   }
	   return false;
	}

	public List<Passport> getAllPassports() {
		return passports;
	}
}
