// Teman starting here: Added ScreenshotHelper to capture in-game backbuffer frames to PNG files
package com.pihu.hillclimb.util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.ScreenUtils;

public final class ScreenshotHelper {

    private ScreenshotHelper() {}

    /**
     * Captures the current backbuffer to a PNG file at the given absolute path.
     */
    public static boolean capture(String absoluteFilePath) {
        try {
            int w = Gdx.graphics.getBackBufferWidth();
            int h = Gdx.graphics.getBackBufferHeight();
            byte[] pixels = ScreenUtils.getFrameBufferPixels(0, 0, w, h, true);
            Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
            BufferUtils.copy(pixels, 0, pixmap.getPixels(), pixels.length);

            FileHandle file = Gdx.files.absolute(absoluteFilePath);
            file.parent().mkdirs();
            PixmapIO.writePNG(file, pixmap);
            pixmap.dispose();
            System.out.println("[ScreenshotHelper] Saved screenshot to: " + absoluteFilePath);
            return true;
        } catch (Exception e) {
            System.err.println("[ScreenshotHelper] Capture failed: " + e.getMessage());
            return false;
        }
    }
}
