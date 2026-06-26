/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.lightning.digital.login.services;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * @author WeRn
 *
 */
public class LocalDateTimeService {

	private static LocalDateTimeService instance = new LocalDateTimeService();
	
	public static LocalDateTimeService getInstance() {
		return instance;
	}
	
	public LocalDateTime timestampToLocalDateTime(Timestamp timestamp) {
		return timestamp.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
	}
	
	public Timestamp localDateTimeToTimestamp(LocalDateTime datetime) {
		return new Timestamp(datetime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
	}
	
	public LocalDateTime getDefaultDateTime() {
		return LocalDateTime.of(2000, 1, 1, 0, 0, 0);
	}
	
	public int getRepeatCooldown(int pludDay) {
		LocalDateTime repeatDate;
		LocalDateTime tomorrow = LocalDateTime.now().plusDays(pludDay);
		repeatDate = LocalDateTime.of(tomorrow.getYear(), tomorrow.getMonth(), tomorrow.getDayOfMonth(), 0, 0, 0);
		return (int) (repeatDate.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() - LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()) / 1000;
	}
	
	public LocalDateTime parseDateTime(String value) {
		return LocalDateTime.parse(value).atZone(ZoneId.systemDefault()).toLocalDateTime();
	}
	
	public LocalDateTime milliToLocalDateTime(long milli) {
		return Instant.ofEpochMilli(milli).atZone(ZoneId.systemDefault()).toLocalDateTime();
	}
	
	public int getNowToEpochSecond() {
		return (int) LocalDateTime.now().atZone(ZoneId.systemDefault()).toEpochSecond();
	}
	
	public long localDateTimeToEpochSecond(LocalDateTime ldt) {
		return ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
	}
	
	public long epochPlusDayWeekToEpochSecond(long time, int dayWeekCount) {
		return Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDateTime().plusWeeks(dayWeekCount).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
	}
	
	public LocalDateTime getCurrentDateTime() {
		return Instant.ofEpochMilli(System.currentTimeMillis()).atZone(ZoneId.systemDefault()).toLocalDateTime();
	}
}
