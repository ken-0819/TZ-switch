package com.tzswitch.zone;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.animation.OvershootInterpolator;

/* loaded from: classes.dex */
public final class AccentPicker {
    private AccentPicker() {
    }

    public static class SwatchView extends View {
        private int cachedH;
        private int cachedW;
        public int color;
        private final Paint fill;
        public boolean plus;
        private Shader rainbowShader;
        private final Paint symbol;

        public SwatchView(Context context) {
            super(context);
            this.color = 0;
            this.plus = true;
            this.fill = new Paint(1);
            Paint paint = new Paint(1);
            this.symbol = paint;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override // android.view.View
        protected void onSizeChanged(int i, int i2, int i3, int i4) {
            super.onSizeChanged(i, i2, i3, i4);
            if (i <= 0 || i2 <= 0) {
                return;
            }
            if (i == this.cachedW && i2 == this.cachedH) {
                return;
            }
            this.cachedW = i;
            this.cachedH = i2;
            this.rainbowShader = new SweepGradient(i / 2.0f, i2 / 2.0f, new int[]{-41121, -15038, -11870592, -13058568, -5796870, -41121}, (float[]) null);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float width = getWidth();
            float height = getHeight();
            if (width <= 0.0f || height <= 0.0f) {
                return;
            }
            float fMin = (Math.min(width, height) / 2.0f) - dp(1.0f);
            float f = width / 2.0f;
            float f2 = height / 2.0f;
            this.fill.setStyle(Paint.Style.FILL);
            int i = this.color;
            if (i == 0) {
                if (this.rainbowShader == null) {
                    this.rainbowShader = new SweepGradient(f, f2, new int[]{-41121, -15038, -11870592, -13058568, -5796870, -41121}, (float[]) null);
                }
                this.fill.setShader(this.rainbowShader);
                canvas.drawCircle(f, f2, fMin, this.fill);
                this.fill.setShader(null);
            } else {
                this.fill.setColor(i);
                canvas.drawCircle(f, f2, fMin, this.fill);
            }
            float f3 = fMin * 0.4f;
            this.symbol.setStrokeWidth(dp(3.6f));
            this.symbol.setColor(1711276032);
            drawSymbol(canvas, f, f2, f3);
            this.symbol.setStrokeWidth(dp(2.0f));
            this.symbol.setColor(-1);
            drawSymbol(canvas, f, f2, f3);
        }

        private void drawSymbol(Canvas canvas, float f, float f2, float f3) {
            canvas.drawLine(f - f3, f2, f + f3, f2, this.symbol);
            if (this.plus) {
                canvas.drawLine(f, f2 - f3, f, f2 + f3, this.symbol);
            }
        }

        private float dp(float f) {
            return f * getResources().getDisplayMetrics().density;
        }
    }

    public static class HsvView extends View {
        private float cachedShaderHue;
        private int cachedSvBottom;
        private int cachedW;
        private boolean dragHue;
        private boolean dragSv;
        private final float[] hsvBuf;
        private float hue;
        private Shader hueBarShader;
        private Listener listener;
        private final Paint paint;
        private final RectF rect;
        private float sat;
        private Shader svSatShader;
        private Shader svValShader;
        private ValueAnimator thumbAnim;
        private float thumbScale;
        private float val;

        public interface Listener {
            void onColor(int i);
        }

        private float clamp(float f) {
            if (f < 0.0f) {
                return 0.0f;
            }
            if (f > 1.0f) {
                return 1.0f;
            }
            return f;
        }

        public HsvView(Context context) {
            super(context);
            this.hue = 200.0f;
            this.sat = 0.72f;
            this.val = 0.95f;
            this.thumbScale = 1.0f;
            this.paint = new Paint(1);
            this.rect = new RectF();
            this.hsvBuf = new float[3];
            this.cachedW = -1;
            this.cachedSvBottom = -1;
            this.cachedShaderHue = -1.0f;
        }

        public void setListener(Listener listener) {
            this.listener = listener;
        }

        public void setColor(int i) {
            Color.colorToHSV(i, this.hsvBuf);
            float[] fArr = this.hsvBuf;
            this.hue = fArr[0];
            this.sat = fArr[1];
            this.val = fArr[2];
            this.cachedShaderHue = -1.0f;
            invalidate();
        }

        public int color() {
            float[] fArr = this.hsvBuf;
            fArr[0] = this.hue;
            fArr[1] = this.sat;
            fArr[2] = this.val;
            return Color.HSVToColor(fArr);
        }

        private int barHeight() {
            return Math.round(dp(24.0f));
        }

        private int svBottom() {
            return Math.max(Math.round(dp(40.0f)), (getHeight() - barHeight()) - Math.round(dp(10.0f)));
        }

        private void ensureShaders(int i, int i2) {
            if (i != this.cachedW || i2 != this.cachedSvBottom) {
                this.cachedW = i;
                this.cachedSvBottom = i2;
                this.cachedShaderHue = -1.0f;
                this.svValShader = new LinearGradient(0.0f, 0.0f, 0.0f, i2, 0, -16777216, Shader.TileMode.CLAMP);
                int[] iArr = new int[7];
                float[] fArr = {0.0f, 1.0f, 1.0f};
                for (int i3 = 0; i3 < 7; i3++) {
                    fArr[0] = i3 * 60.0f;
                    iArr[i3] = Color.HSVToColor(fArr);
                }
                this.hueBarShader = new LinearGradient(0.0f, 0.0f, i, 0.0f, iArr, (float[]) null, Shader.TileMode.CLAMP);
            }
            if (Math.abs(this.cachedShaderHue - this.hue) > 0.05f) {
                float f = this.hue;
                this.cachedShaderHue = f;
                float[] fArr2 = this.hsvBuf;
                fArr2[0] = f;
                fArr2[1] = 1.0f;
                fArr2[2] = 1.0f;
                this.svSatShader = new LinearGradient(0.0f, 0.0f, i, 0.0f, -1, Color.HSVToColor(this.hsvBuf), Shader.TileMode.CLAMP);
            }
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            int iSvBottom = svBottom();
            int iRound = Math.round(dp(10.0f)) + iSvBottom;
            ensureShaders(width, iSvBottom);
            float fDp = dp(12.0f);
            float f = width;
            float f2 = iSvBottom;
            this.rect.set(0.0f, 0.0f, f, f2);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setShader(this.svSatShader);
            canvas.drawRoundRect(this.rect, fDp, fDp, this.paint);
            this.paint.setShader(this.svValShader);
            canvas.drawRoundRect(this.rect, fDp, fDp, this.paint);
            this.paint.setShader(null);
            float f3 = this.sat * f;
            float f4 = (1.0f - this.val) * f2;
            float fDp2 = dp(7.5f) * this.thumbScale;
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(color());
            canvas.drawCircle(f3, f4, fDp2, this.paint);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(dp(3.2f));
            this.paint.setColor(-1728053248);
            canvas.drawCircle(f3, f4, fDp2, this.paint);
            this.paint.setStrokeWidth(dp(1.8f));
            this.paint.setColor(-1);
            canvas.drawCircle(f3, f4, fDp2, this.paint);
            float f5 = (height - iRound) / 2.0f;
            float f6 = iRound;
            float f7 = height;
            this.rect.set(0.0f, f6, f, f7);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setShader(this.hueBarShader);
            canvas.drawRoundRect(this.rect, f5, f5, this.paint);
            this.paint.setShader(null);
            float f8 = (this.hue / 360.0f) * f;
            float fDp3 = dp(3.5f);
            this.rect.set(f8 - fDp3, f6 - dp(1.0f), f8 + fDp3, f7 + dp(1.0f));
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(dp(2.2f));
            this.paint.setColor(-1);
            canvas.drawRoundRect(this.rect, dp(4.0f), dp(4.0f), this.paint);
        }

        private void animateThumb(float f) {
            ValueAnimator valueAnimator = this.thumbAnim;
            if (valueAnimator != null) {
                valueAnimator.cancel();
            }
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.thumbScale, f);
            this.thumbAnim = valueAnimatorOfFloat;
            valueAnimatorOfFloat.setDuration(160L);
            this.thumbAnim.setInterpolator(new OvershootInterpolator(1.6f));
            this.thumbAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tzswitch.zone.AccentPicker.HsvView.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    HsvView.this.thumbScale = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                    HsvView.this.invalidate();
                }
            });
            this.thumbAnim.start();
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            float x = motionEvent.getX();
            float y = motionEvent.getY();
            int iSvBottom = svBottom();
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                ViewParent parent = getParent();
                if (parent != null) {
                    parent.requestDisallowInterceptTouchEvent(true);
                }
                boolean z = y <= ((float) iSvBottom) + dp(4.0f);
                this.dragSv = z;
                this.dragHue = !z;
                if (z) {
                    animateThumb(1.32f);
                }
            } else {
                if (actionMasked == 1 || actionMasked == 3) {
                    if (this.dragSv) {
                        animateThumb(1.0f);
                    }
                    this.dragSv = false;
                    this.dragHue = false;
                    return true;
                }
                if (actionMasked != 2) {
                    return super.onTouchEvent(motionEvent);
                }
            }
            if (this.dragSv) {
                this.sat = clamp(x / Math.max(1.0f, getWidth()));
                this.val = clamp(1.0f - (y / Math.max(1.0f, iSvBottom)));
            } else if (this.dragHue) {
                this.hue = clamp(x / Math.max(1.0f, getWidth())) * 360.0f;
            }
            invalidate();
            Listener listener = this.listener;
            if (listener != null) {
                listener.onColor(color());
            }
            return true;
        }

        private float dp(float f) {
            return f * getResources().getDisplayMetrics().density;
        }
    }
}
