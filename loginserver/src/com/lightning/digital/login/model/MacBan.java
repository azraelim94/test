/*
 *   Lightning Digital - Login Server Aion - core Aion emulator emu.
 *   Copyright (C) 2018-2019  Lightning Digital <lightning-digital.ru>
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.lightning.digital.login.model;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * @author WeRn
 *
 */
public class MacBan {

	private String mac;
	private LocalDateTime endDate;
	
	
	public MacBan(String mac, LocalDateTime endDate) {
		this.mac = mac;
		this.endDate = endDate;
	}

	public LocalDateTime getEndDate() {
		return endDate;
	}

	public String getMac() {
		return mac;
	}
	
	public boolean isBanned() {
		if (LocalDateTime.now(ZoneId.systemDefault()).isBefore(getEndDate()))
			return true;
		
		return false;
	}
}
