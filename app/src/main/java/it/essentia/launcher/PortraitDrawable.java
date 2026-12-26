// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Circular contact avatar: one uniform center-crop scale, or a native placeholder. */
final class PortraitDrawable extends Drawable {
    private final Bitmap bitmap;
    private final BitmapShader shader;
    private final Drawable placeholder;
    private final int background;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Matrix matrix = new Matrix();
    private float radius, centerX, centerY;
    private int alpha = 255;

    PortraitDrawable(Bitmap bitmap) {
        this.bitmap = bitmap;
        shader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        placeholder = null;
        background = Color.TRANSPARENT;
    }

    PortraitDrawable(Drawable placeholder, int background) {
        bitmap = null;
        shader = null;
        this.placeholder = placeholder;
        this.background = background;
    }

    @Override protected void onBoundsChange(Rect bounds) {
        radius = Math.min(bounds.width(), bounds.height()) / 2f;
        centerX = bounds.exactCenterX();
        centerY = bounds.exactCenterY();
        if (radius <= 0) return;
        if (bitmap != null) {
            float scale = 2 * radius / Math.min(bitmap.getWidth(), bitmap.getHeight());
            matrix.setScale(scale, scale);
            matrix.postTranslate(centerX - bitmap.getWidth() * scale / 2,
                    centerY - bitmap.getHeight() * scale / 2);
            shader.setLocalMatrix(matrix);
        } else {
            float insetRadius = radius * .62f;
            placeholder.setBounds(Math.round(centerX - insetRadius), Math.round(centerY - insetRadius),
                    Math.round(centerX + insetRadius), Math.round(centerY + insetRadius));
        }
    }

    @Override public void draw(Canvas canvas) {
        if (radius <= 0) return;
        paint.setStyle(Paint.Style.FILL);
        if (shader != null) {
            paint.setShader(shader);
            paint.setColor(Color.WHITE);
            paint.setAlpha(alpha);
            canvas.drawCircle(centerX, centerY, radius, paint);
            paint.setShader(null);
            // Preserve the established thin outline of Home favorite photos.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1, radius * .06f));
            canvas.drawCircle(centerX, centerY, radius - paint.getStrokeWidth() / 2, paint);
            paint.setStyle(Paint.Style.FILL);
        } else {
            paint.setColor(background);
            paint.setAlpha(alpha * Color.alpha(background) / 255);
            canvas.drawCircle(centerX, centerY, radius, paint);
            placeholder.draw(canvas);
        }
    }

    @Override public void setAlpha(int alpha) {
        this.alpha = alpha;
        if (placeholder != null) placeholder.setAlpha(alpha);
        invalidateSelf();
    }

    @Override public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
        if (placeholder != null) placeholder.setColorFilter(filter);
        invalidateSelf();
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
