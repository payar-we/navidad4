package com.axiomstudio.navidad.client;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector3f;

public class AxiomNavidadClient implements ClientModInitializer {

    // Volumen de la música (0.0 - 1.0). Bajo para que no moleste.
    private static final float VOLUMEN_MUSICA = 0.12f;
    private static final int COLOR_AZUL = 0xFF55AAFF;
    private static final int FRAMES_MUERTE = 4;
    private static final long MS_POR_FRAME = 250L;
    private static final long DURACION_MUERTE_MS = 5000L;

    private static final Vector3f[] COLORES_LUCES = {
            new Vector3f(1.0f, 0.2f, 0.2f),
            new Vector3f(0.2f, 1.0f, 0.2f),
            new Vector3f(1.0f, 0.9f, 0.3f),
            new Vector3f(0.3f, 0.6f, 1.0f)
    };

    private static boolean eventoActivo = false;
    private static SoundInstance musicaActual = null;

    private static boolean estabaVivo = true;
    private static long muerteInicio = -1L;
    private static String nombreMuerto = "";
    private static String causaMuerte = "";

    public static boolean eventoNavidadActivo() {
        return eventoActivo;
    }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderMuerte(context));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(literal("axiom")
                        .then(literal("navidad")
                                .executes(ctx -> {
                                    eventoActivo = true;
                                    mensaje(ctx.getSource(), "Evento navideño activado. ❄");
                                    return 1;
                                })
                                .then(literal("parar")
                                        .executes(ctx -> {
                                            eventoActivo = false;
                                            detenerMusica();
                                            mensaje(ctx.getSource(), "Evento navideño apagado.");
                                            return 1;
                                        })))
                        .then(literal("sonido")
                                .then(argument("cancion", StringArgumentType.word())
                                        .executes(ctx -> {
                                            reproducirMusica(StringArgumentType.getString(ctx, "cancion"));
                                            return 1;
                                        })
                                        .then(literal("false")
                                                .executes(ctx -> {
                                                    detenerMusica();
                                                    return 1;
                                                })))))
        );
    }

    private static void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) controlarMuerte(client);

        if (!eventoActivo) return;
        ClientWorld world = client.world;
        if (world == null || client.player == null) return;

        ThreadLocalRandom r = ThreadLocalRandom.current();
        double px = client.player.getX();
        double py = client.player.getY();
        double pz = client.player.getZ();
        BlockPos centro = client.player.getBlockPos();

        // Nieve normal: pocas partículas por tick, solo alrededor del jugador
        for (int i = 0; i < 20; i++) {
            double x = px + (r.nextDouble() - 0.5) * 32;
            double y = py + 3 + r.nextDouble() * 12;
            double z = pz + (r.nextDouble() - 0.5) * 32;
            world.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0, -0.08, 0);
        }

        // Hojas: brillitos y luces navideñas, muestreo aleatorio para no sobrecargar
        for (int i = 0; i < 30; i++) {
            BlockPos pos = centro.add(r.nextInt(33) - 16, r.nextInt(17) - 8, r.nextInt(33) - 16);
            if (!world.getBlockState(pos).isIn(BlockTags.LEAVES)) continue;

            double x = pos.getX() + r.nextDouble();
            double y = pos.getY() + r.nextDouble();
            double z = pos.getZ() + r.nextDouble();

            if (r.nextInt(3) == 0) {
                world.addParticle(ParticleTypes.END_ROD, x, y, z, 0, 0.01, 0);
            } else {
                Vector3f color = COLORES_LUCES[r.nextInt(COLORES_LUCES.length)];
                world.addParticle(new DustParticleEffect(color, 0.9f), x, y, z, 0, 0, 0);
            }
        }
    }

    private static void controlarMuerte(MinecraftClient client) {
        boolean vivo = client.player.getHealth() > 0f;
        if (estabaVivo && !vivo) {
            muerteInicio = System.currentTimeMillis();
            nombreMuerto = client.player.getName().getString();
            causaMuerte = client.player.getDamageTracker().getDeathMessage().getString();
            client.getSoundManager().play(PositionedSoundInstance.master(
                    SoundEvent.of(Identifier.of("axiomnavidad", "muerte_navidad")), 1.0f, 0.8f));
        }
        estabaVivo = vivo;
    }

    private static void renderMuerte(DrawContext context) {
        if (muerteInicio < 0) return;
        long transcurrido = System.currentTimeMillis() - muerteInicio;
        if (transcurrido > DURACION_MUERTE_MS) {
            muerteInicio = -1L;
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        int ancho = context.getScaledWindowWidth();
        int alto = context.getScaledWindowHeight();
        int frame = (int) ((transcurrido / MS_POR_FRAME) % FRAMES_MUERTE);
        Identifier textura = Identifier.of("axiomnavidad", "textures/gui/muerte_" + frame + ".png");

        context.drawTexture(textura, 0, 0, ancho, alto, 0, 0, 512, 288, 512, 288);

        int cx = ancho / 2;
        int y = alto / 2 + 70;
        context.drawCenteredTextWithShadow(client.textRenderer,
                Text.literal(nombreMuerto + " ha muerto"), cx, y, COLOR_AZUL);
        context.drawCenteredTextWithShadow(client.textRenderer,
                Text.literal(causaMuerte), cx, y + 12, COLOR_AZUL);
    }

    private static void reproducirMusica(String cancion) {
        MinecraftClient client = MinecraftClient.getInstance();
        detenerMusica();
        Identifier id = Identifier.of("axiomnavidad", cancion);
        // Sin mensaje en el chat; se repite hasta /axiom sonido <nombre> false
        musicaActual = new PositionedSoundInstance(id, SoundCategory.MASTER, VOLUMEN_MUSICA, 1.0f,
                Random.create(), true, 0, SoundInstance.AttenuationType.NONE, 0.0, 0.0, 0.0, true);
        client.getSoundManager().play(musicaActual);
    }

    private static void detenerMusica() {
        if (musicaActual != null) {
            MinecraftClient.getInstance().getSoundManager().stop(musicaActual);
            musicaActual = null;
        }
    }

    private static void mensaje(FabricClientCommandSource source, String texto) {
        source.sendFeedback(Text.literal(texto));
    }
}
