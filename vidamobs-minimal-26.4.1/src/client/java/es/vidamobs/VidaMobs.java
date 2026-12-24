package es.vidamobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class VidaMobs implements ClientModInitializer {
	private static final double DISTANCIA = 24;
	private static final float TAMANO = 0.6f;

	@Override
	public void onInitializeClient() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.level == null || mc.player == null || mc.gui.hud.isHidden()) return;

			var camara = context.levelState().cameraRenderState;
			PoseStack pose = context.poseStack();
			float parcial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);

			for (Entity entidad : mc.level.entitiesForRendering()) {
				if (!(entidad instanceof LivingEntity mob) || mob instanceof Player || mob instanceof ArmorStand) continue;
				if (!mob.isAlive() || mob.isInvisible() || mob.distanceTo(mc.player) > DISTANCIA) continue;
				// Nada de verlos a través de las paredes
				if (!mc.player.hasLineOfSight(mob)) continue;

				Vec3 pos = mob.getPosition(parcial).subtract(camara.pos);
				double altura = mob.getBbHeight() + (mob.hasCustomName() ? 0.3 : 0);

				pose.pushPose();
				pose.translate(pos.x, pos.y + altura, pos.z);
				pose.scale(TAMANO, TAMANO, TAMANO);
				context.submitNodeCollector().order(0).submitNameTag(pose, Vec3.ZERO, 0,
						corazones(mob), true, LightCoordsUtil.FULL_BRIGHT, camara);
				pose.popPose();
			}
		});
	}

	private static Component corazones(LivingEntity mob) {
		int vida = (int) Math.ceil(mob.getHealth());
		int maxima = (int) Math.ceil(mob.getMaxHealth());

		// Mobs grandes: un corazón y el número, para que no ocupe tanto
		if (maxima > 20) {
			return Component.literal("❤ ").withStyle(ChatFormatting.RED)
					.append(Component.literal(String.valueOf(vida)).withStyle(ChatFormatting.WHITE));
		}

		// 1 corazón = 2 puntos de vida
		int total = (maxima + 1) / 2;
		int llenos = Math.min(vida / 2, total);
		int medio = vida % 2 == 1 && llenos < total ? 1 : 0;

		return Component.literal("❤".repeat(llenos)).withStyle(ChatFormatting.RED)
				.append(Component.literal("❤".repeat(medio)).withStyle(ChatFormatting.LIGHT_PURPLE))
				.append(Component.literal("❤".repeat(total - llenos - medio)).withStyle(ChatFormatting.DARK_GRAY));
	}
}
