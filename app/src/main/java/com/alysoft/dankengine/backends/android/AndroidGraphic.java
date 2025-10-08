package com.alysoft.dankengine.backends.android;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.Log;
import com.alysoft.dankengine.backends.base.GraphicsBackend;
import com.alysoft.dankengine.renderer.DankColor;
import com.alysoft.dankengine.renderer.DankFont;
import com.alysoft.dankengine.renderer.DankGraphic;

import java.text.AttributedCharacterIterator;
import java.text.AttributedString;

public class AndroidGraphic extends DankGraphic {
    private Bitmap image;
    private Canvas canvas;

    public AndroidGraphic(Bitmap b){
        this.image = b;
    }
    public AndroidGraphic(int height, int width, boolean trans){
        super(height, width, trans);
        if (trans){
            this.image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        } else {
            this.image = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        }
    }
    @Override
    public void drawGraphic(int x, int y, GraphicsBackend gfx) {
        // check to make sure we have the right type of backend
        if (!(gfx.getRawGraphicsAPI() instanceof Canvas)) throw new IllegalStateException("ERROR: Raw graphics API is not the expected type!");
        // get our actual thing
        Canvas canvas = (Canvas) gfx.getRawGraphicsAPI();
        // setup some options
        Paint paint = new Paint();
        paint.setAntiAlias(false);
        paint.setFilterBitmap(false);
        paint.setDither(false);
        // draw the bitmap
        canvas.drawBitmap(this.image, x, y, paint);
    }

    @Override
    public GraphicsBackend getDrawable() {
        this.canvas = new Canvas(this.image);
        return new AndroidGraphicDrawable();
    }

    @Override
    public void flush() {
        // recycle shit
        this.image.recycle();
    }

    class AndroidGraphicDrawable implements GraphicsBackend {

        @Override
        public void drawRectangleFilled(int x, int y, int width, int height, DankColor color) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void drawRectangle(int x, int y, int width, int height, DankColor color) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void drawTextSimple(int x, int y, DankFont font, DankColor color, String text) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void drawTextAdvanced(int x, float y, AttributedCharacterIterator iterator, int breakwidth) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void drawPolygon(int[] x, int[] y, int points, DankColor color) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void drawPolygonFilled(int[] x, int[] y, int points, DankColor color) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void drawCircle(int x, int y, int radius, DankColor Color) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void drawCircleFilled(int x, int y, int radius, DankColor Color) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void setColor(DankColor color) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void renderFrame() {
            throw new RuntimeException("STUB");
        }

        @Override
        public void createEmptyFrame(int height, int width) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void cleanupGraphics() {
            Log.d("AndroidGraphic", "Something tried to clean up when we probably shouldnt yet");
        }

        @Override
        public void flushFrame() {
            throw new RuntimeException("STUB");
        }

        @Override
        public AttributedString makeAttributeString(String content, DankFont font) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void setupDrawString(DankFont font, DankColor color) {
            throw new RuntimeException("STUB");
        }

        @Override
        public void drawString(String text, int x, int y) {
            throw new RuntimeException("STUB");
        }

        @Override
        public Object getRawGraphicsAPI() {
            return canvas;
        }
    }
}
