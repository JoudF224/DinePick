package com.example.dinepick;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import java.util.ArrayList;
import java.util.List;

public class SpinWheelView extends View {
    private Paint slicePaint;
    private List<String> restaurants = new ArrayList<>();
    private int[] sliceColors;
    private RectF wheelBox;
    private Paint dividerPaint;
    private Paint textPaint;
    private int lightText;
    private int darkText;


    public SpinWheelView(Context context) {
        super(context);
        init();
    }

    public SpinWheelView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init();
    }

    private void init() {
        slicePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        slicePaint.setStyle(Paint.Style.FILL);
        sliceColors = new int[] {
                ContextCompat.getColor(getContext(), R.color.wheel_1),
                ContextCompat.getColor(getContext(), R.color.wheel_2),
                ContextCompat.getColor(getContext(), R.color.wheel_3),
                ContextCompat.getColor(getContext(), R.color.wheel_4),
                ContextCompat.getColor(getContext(), R.color.wheel_5),
                ContextCompat.getColor(getContext(), R.color.wheel_6)
        };
        wheelBox = new RectF();

        float density = getResources().getDisplayMetrics().density;

        dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dividerPaint.setStyle(Paint.Style.STROKE);
        dividerPaint.setStrokeWidth(2 * density);
        dividerPaint.setColor(ContextCompat.getColor(getContext(), R.color.white));

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 12, getResources().getDisplayMetrics()));
        textPaint.setTypeface(ResourcesCompat.getFont(getContext(), R.font.poppins_semibold));
        textPaint.setTextAlign(Paint.Align.CENTER);

        lightText = ContextCompat.getColor(getContext(), R.color.white);
        darkText  = ContextCompat.getColor(getContext(), R.color.text_primary);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas){
        super.onDraw(canvas);
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(centerX, centerY);

        if (restaurants.isEmpty()) {
            return;
        }

        wheelBox.set(centerX - radius, centerY - radius,centerX + radius, centerY + radius);
        float sweep = 360f / restaurants.size();

        for (int i = 0; i < restaurants.size(); i++) {
            float startAngle = -90 - sweep / 2 + i * sweep;
            slicePaint.setColor(sliceColors[i % 6]);
            canvas.drawArc(wheelBox, startAngle, sweep, true, slicePaint);
            canvas.drawArc(wheelBox, startAngle, sweep, true, dividerPaint);

            // get slice middle point
            float midAngle = startAngle + sweep / 2;
            double rad = Math.toRadians(midAngle);
            float textX = centerX + (float) (radius * 0.62 * Math.cos(rad));
            float textY = centerY + (float) (radius * 0.62 * Math.sin(rad));

            String label = restaurants.get(i);
            if (label.length() > 12) {
                label = label.substring(0, 12) + "…";
            }

            int colorIndex = i % 6;
            textPaint.setColor((colorIndex == 0 || colorIndex == 3) ? lightText : darkText);

            float rotation = midAngle;
            float normalized = (midAngle + 360) % 360;
            if (normalized > 90 && normalized < 270) {
                rotation += 180;
            }

            canvas.save();
            canvas.rotate(rotation, textX, textY);
            float centerOffset = (textPaint.descent() + textPaint.ascent()) / 2;
            canvas.drawText(label, textX, textY - centerOffset, textPaint);
            canvas.restore();
        }

        slicePaint.setColor(ContextCompat.getColor(getContext(), R.color.wheel_1));
    }

    public void setItems(List<String> names) {
        restaurants = names;
        invalidate();
    }

    public void spinTo(int index, Runnable onEnd) {
        float sweep = 360f / restaurants.size();
        float from = getRotation();
        float to = 5 * 360 + (360 - index * sweep);

        ObjectAnimator animator = ObjectAnimator.ofFloat(this, "rotation", from, to);
        animator.setDuration(3500);
        animator.setInterpolator(new DecelerateInterpolator(2f));
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                setRotation(to % 360);
                if (onEnd != null) {
                    onEnd.run();
                }
            }
        });
        animator.start();
    }

    public int getSliceColor(int index) {
        return sliceColors[index % 6];
    }
}
