/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.axiom;

import com.mojang.blaze3d.platform.InputConstants;
import io.netty.buffer.Unpooled;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import kr.asmbl.quadautils.QuadaUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.Identifier;

/**
 * 팬텀 켜기/끄기 키 — 서버(AxiomPaper)가 플레이어마다 쥔 스위치에 켬 · 끔을 바로 보낸다.
 * 신호 이름과 꼴(참 · 거짓 하나)은 MIT 로 공개된 AxiomPaperPlugin 에서 왔다. Axiom 클래스는 부르지 않는다.
 * ⚠ Axiom 메뉴의 팬텀 버튼 표시는 안 바뀐다 · 메뉴 버튼과 섞어 쓰면 마지막에 보낸 쪽이 이긴다.
 */
public final class PhantomKey {
	private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("axiom", "set_no_physical_trigger");
	/** 분류를 빌려 올 Axiom 키. */
	private static final String SIBLING = "axiom.keybind.toggle_no_clip_cap";

	private static KeyMapping key;
	private static boolean on;
	private static WeakReference<ClientPacketListener> server = new WeakReference<>(null);

	private PhantomKey() {
	}

	/**
	 * 키 목록 끝에 더한다 — {@code options.txt} 를 읽기 직전 한 번.
	 * ⚠ 분류는 Axiom 키가 쥔 바로 그 객체여야 한다 — 키 지정 화면이 분류를 {@code ==} 로 묶는다.
	 */
	public static KeyMapping[] register(KeyMapping[] all) {
		if (key != null || !FabricLoader.getInstance().isModLoaded("axiom") || !QuadaUtils.config().axiomPhantomKey.enabled) return all;
		for (KeyMapping k : all) {
			if (!k.getName().equals(SIBLING)) continue;
			key = new KeyMapping(MenuLayout.PHANTOM_KEY, InputConstants.UNKNOWN.getValue(), k.getCategory());
			KeyMapping[] out = Arrays.copyOf(all, all.length + 1);
			out[all.length] = key;
			return out;
		}
		QuadaUtils.LOGGER.warn("Axiom 기능 키를 찾지 못해 팬텀 키를 넣지 않았다");
		return all;
	}

	/** 이 접속에서 이 키로 켜 두었나. */
	public static boolean isOn() {
		ClientPacketListener now = Minecraft.getInstance().getConnection();
		return on && now != null && server.get() == now;
	}

	public static void tick(Minecraft mc) {
		if (key == null) return;
		while (key.consumeClick()) {
			if (mc.player == null || mc.getConnection() == null || !QuadaUtils.config().axiomPhantomKey.enabled) continue;
			boolean want = !isOn();
			if (!send(mc.getConnection(), want)) {
				mc.player.sendOverlayMessage(Component.translatable("quadautils.axiom.phantom_failed").withStyle(ChatFormatting.RED));
				continue;
			}
			on = want;
			server = new WeakReference<>(mc.getConnection());
			mc.player.sendOverlayMessage(Component.translatable(want ? "quadautils.axiom.phantom_on" : "quadautils.axiom.phantom_off")
					.withStyle(want ? ChatFormatting.GREEN : ChatFormatting.RED));
		}
	}

	/**
	 * 그 신호 이름에 이미 등록된 규격으로 바이트를 읽어 패킷을 만든다 — 같은 이름에 우리 규격을 또 등록할 수 없다.
	 * ⚠ 등록이 없으면 {@code DiscardedPayload} 가 나온다. 그대로 보내면 빈 신호라 서버가 튕길 수 있어 보내지 않는다.
	 */
	private static boolean send(ClientPacketListener connection, boolean value) {
		RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), connection.registryAccess());
		try {
			buf.writeIdentifier(CHANNEL);
			buf.writeBoolean(value);
			ServerboundCustomPayloadPacket packet = ServerboundCustomPayloadPacket.STREAM_CODEC.decode(buf);
			if (packet.payload() instanceof DiscardedPayload) {
				QuadaUtils.LOGGER.warn("Axiom 팬텀 신호 규격이 등록돼 있지 않아 보내지 않았다");
				return false;
			}
			connection.send(packet);
			return true;
		} catch (RuntimeException e) {
			QuadaUtils.LOGGER.warn("Axiom 팬텀 신호를 만들지 못했다", e);
			return false;
		} finally {
			buf.release();
		}
	}
}
