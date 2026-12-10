package ru.dimaskama.webcam.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/**
 * Replacement for vanilla DynamicTexture (removed in 26.4).
 * Owns the {@link NativeImage} and the GPU texture, registered in TextureManager under the given id.
 * Must be used on the render thread.
 */
public class DynamicImageTexture implements AutoCloseable {

    private final Identifier id;
    private NativeImage pixels;
    private TextureResources resources;

    /**
     * Takes ownership of the image
     */
    public DynamicImageTexture(Identifier id, NativeImage pixels) {
        this.id = id;
        this.pixels = pixels;
        resources = createAndRegister();
    }

    private TextureResources createAndRegister() {
        TextureResources resources = TextureResources.from2dImage(id::getPath, pixels);
        // ExternalTextureProvider never closes the resources, so we close them ourselves
        Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(resources));
        return resources;
    }

    public NativeImage getPixels() {
        return pixels;
    }

    /**
     * Uploads current pixels to the GPU texture. Pixels size must not change
     */
    public void upload() {
        pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), resources.texture());
    }

    /**
     * Takes ownership of the image. Closes the old image (if it's another object) and recreates the GPU texture
     */
    public void setPixels(NativeImage newPixels) {
        if (newPixels != pixels) {
            pixels.close();
            pixels = newPixels;
        }
        TextureResources oldResources = resources;
        resources = createAndRegister();
        oldResources.close();
    }

    @Override
    public void close() {
        Minecraft.getInstance().getTextureManager().release(id);
        resources.close();
        pixels.close();
    }

}
