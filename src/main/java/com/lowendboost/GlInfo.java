package com.lowendboost;

import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLCapabilities;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Logs what your GPU/driver really supports, once, on the first rendered frame.
 * The result is also saved to .minecraft/lowendboost/glinfo.txt so you can paste it to me.
 */
public final class GlInfo {
    private static boolean done = false;

    public static void logOnce() {
        if (done) return;
        done = true;
        try {
            GLCapabilities caps = GL.getCapabilities();
            StringBuilder sb = new StringBuilder();
            sb.append("GL_VERSION:  ").append(GL11.glGetString(GL11.GL_VERSION)).append('\n');
            sb.append("GL_RENDERER: ").append(GL11.glGetString(GL11.GL_RENDERER)).append('\n');
            sb.append("GL_VENDOR:   ").append(GL11.glGetString(GL11.GL_VENDOR)).append('\n');
            sb.append("GLSL:        ").append(GL20.glGetString(GL20.GL_SHADING_LANGUAGE_VERSION)).append('\n');
            sb.append("OpenGL 3.3:  ").append(caps.OpenGL33).append('\n');
            sb.append("OpenGL 4.0:  ").append(caps.OpenGL40).append('\n');
            sb.append("OpenGL 4.1:  ").append(caps.OpenGL41).append('\n');
            sb.append("OpenGL 4.2:  ").append(caps.OpenGL42).append('\n');
            sb.append("OpenGL 4.3:  ").append(caps.OpenGL43).append('\n');
            sb.append("OpenGL 4.4:  ").append(caps.OpenGL44).append('\n');
            sb.append("OpenGL 4.5:  ").append(caps.OpenGL45).append('\n');
            sb.append("ARB_buffer_storage (persistent buffers): ").append(caps.GL_ARB_buffer_storage).append('\n');
            sb.append("ARB_multi_draw_indirect:                 ").append(caps.GL_ARB_multi_draw_indirect).append('\n');
            sb.append("ARB_direct_state_access:                 ").append(caps.GL_ARB_direct_state_access).append('\n');
            sb.append("ARB_texture_storage:                     ").append(caps.GL_ARB_texture_storage).append('\n');

            String text = sb.toString();
            LowEndBoostClient.LOGGER.info("OpenGL info:\n{}", text);

            Path dir = FabricLoader.getInstance().getGameDir().resolve("lowendboost");
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("glinfo.txt"), text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LowEndBoostClient.LOGGER.warn("Could not write glinfo.txt", e);
        } catch (Throwable t) {
            LowEndBoostClient.LOGGER.warn("Could not read OpenGL info", t);
        }
    }

    private GlInfo() {}
}
