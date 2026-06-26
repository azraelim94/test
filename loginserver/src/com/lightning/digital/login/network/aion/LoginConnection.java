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
package com.lightning.digital.login.network.aion;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.security.interfaces.RSAPrivateKey;
import java.util.ArrayDeque;
import java.util.Deque;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.controller.AccountController;
import com.lightning.digital.login.controller.AccountTimeController;
import com.lightning.digital.login.model.Account;
import com.lightning.digital.login.network.aion.serverpackets.SM_INIT;
import com.lightning.digital.login.network.factories.AionPacketHandlerFactory;
import com.lightning.digital.sdk.models.ConnectionState;
import com.lightning.digital.sdk.network.AConnection;
import com.lightning.digital.sdk.network.Dispatcher;
import com.lightning.digital.sdk.network.PacketProcessor;
import com.lightning.digital.sdk.utils.ncrypt.CryptEngine;
import com.lightning.digital.sdk.utils.ncrypt.EncryptedRSAKeyPair;
import com.lightning.digital.sdk.utils.ncrypt.KeyGen;

/**
 * Object representing connection between LoginServer and Aion Client.
 * 
 * @author -Nemesiss-
 */
public class LoginConnection extends AConnection {

	private static final Logger log = LoggerFactory.getLogger(LoginConnection.class);
	private final static PacketProcessor<LoginConnection> processor = new PacketProcessor<LoginConnection>(1, 8, 50, 3);
	private final Deque<AionServerPacket> sendMsgQueue = new ArrayDeque<AionServerPacket>();
	private int sessionId = hashCode();
	private Account account;
	private CryptEngine cryptEngine;
	private boolean joinedGs;
	private EncryptedRSAKeyPair encryptedRSAKeyPair;
	private SessionKey sessionKey;
	private ConnectionState state;

	public LoginConnection(SocketChannel sc, Dispatcher d) throws IOException {
		super(sc, d, 8192*2, 8192*2);

	}

	@Override
	protected final boolean processData(ByteBuffer data) {
		if (!decrypt(data)) {
			return false;
		}

		AionClientPacket pck = AionPacketHandlerFactory.handle(data, this);

		/**
		 * Execute packet only if packet exist (!= null) and read was ok.
		 */
		if ((pck != null) && pck.read())
			processor.executePacket(pck);

		return true;
	}

	@Override
	protected final synchronized boolean writeData(ByteBuffer data) {
		AionServerPacket packet = sendMsgQueue.pollFirst();

		if (packet == null) {
			return false;
		}

		packet.setBuf(data);
		packet.write(this);

		return true;
	}

	@Override
	protected final long getDisconnectionDelay() {
		return 0;
	}

	@Override
	protected final void onDisconnect() {
		/**
		 * Remove account only if not joined GameServer yet.
		 */
		if ((account != null) && !joinedGs) {
			AccountController.getInstance().removeAccountOnLS(account);
			AccountTimeController.updateOnLogout(account);
		}
	}

	@Override
	protected final void onServerClose() {
		// TODO mb some packet should be send to client before closing?
		close( /* packet, */true);
	}

	private boolean decrypt(ByteBuffer buf) {
		int size = buf.remaining();
		final int offset = buf.arrayOffset() + buf.position();
		boolean ret = cryptEngine.decrypt(buf.array(), offset, size);

		if (!ret) {
			log.warn("Wrong checksum from client: " + this);
		}

		return ret;
	}

	public final int encrypt(ByteBuffer buf) {
		int size = buf.limit() - 2;
		final int offset = buf.arrayOffset() + buf.position();

		size = cryptEngine.encrypt(buf.array(), offset, size);

		return size;
	}

	public final synchronized void sendPacket(AionServerPacket bp) {
		/**
		 * Connection is already closed or waiting for last (close packet) to be sent
		 */
		if (isWriteDisabled()) {
			return;
		}

		log.debug("sending packet: " + bp);
		sendMsgQueue.addLast(bp);
		enableWriteInterest();
	}

	public final synchronized void close(AionServerPacket closePacket, boolean forced) {
		if (isWriteDisabled()) {
			return;
		}

		log.info("sending packet: " + closePacket + " and closing connection after that.");

		pendingClose = true;
		isForcedClosing = forced;
		sendMsgQueue.clear();
		sendMsgQueue.addLast(closePacket);
		enableWriteInterest();
	}

	public final byte[] getEncryptedModulus() {
		return encryptedRSAKeyPair.getEncryptedModulus();
	}

	public final RSAPrivateKey getRSAPrivateKey() {
		return (RSAPrivateKey) encryptedRSAKeyPair.getRSAKeyPair().getPrivate();
	}

	public final int getSessionId() {
		return sessionId;
	}

	public final ConnectionState getState() {
		return state;
	}

	public final void setState(ConnectionState state) {
		this.state = state;
	}

	public final Account getAccount() {
		return account;
	}

	public final void setAccount(Account account) {
		this.account = account;
	}

	public final SessionKey getSessionKey() {
		return sessionKey;
	}

	public final void setSessionKey(SessionKey sessionKey) {
		this.sessionKey = sessionKey;
	}

	public final void setJoinedGs() {
		joinedGs = true;
	}

	@Override
	public String toString() {
		return (account != null) ? account + " " + getIP() : "not loged " + getIP();
	}

	@Override
	public int hashCode() {
		return super.hashCode();
	}

	public void closeNow() {
		this.close(false);
	}

	@Override
	protected void initialized() {
		// TODO Auto-generated method stub
		state = ConnectionState.CONNECTED;
		log.info("Connection attemp from: " + getIP());
		encryptedRSAKeyPair = KeyGen.getEncryptedRSAKeyPair();
		SecretKey blowfishKey = KeyGen.generateBlowfishKey();

		cryptEngine = new CryptEngine();
		cryptEngine.updateKey(blowfishKey.getEncoded());

		/** Send Init packet */
		sendPacket(new SM_INIT(this, blowfishKey));
	}
}
