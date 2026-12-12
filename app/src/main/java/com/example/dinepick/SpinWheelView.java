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

// Custom view that draws the spin wheel and animates the spin
public class SpinWheelView extends View {
    private Paint slicePaint;                              // fills each slice
    private List<String> restaurants = new ArrayList<>(); // names shown on the slices
    private int[] sliceColors;                             // the 6 wheel colors, repeated
    private RectF wheelBox;                                // square the wheel is drawn in
    private Paint dividerPaint;                            // white lines between slices
    private Paint textPaint;                               // restaurant names
    private int lightText;                                 // white text for dark slices
    private int darkText;                                  // dark text for light slices


    // Constructor used when the view is created in code
    public SpinWheelView(Context context) {
        super(context);
        init();
    }

    // Constructor used when the view is created from the XML layout
    public SpinWheelView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init();
    }

    // Set up colors and paints once, so onDraw doesn't create new objects every frame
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

        // Converts dp to pixels for this screen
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

    // Draws the wheel: one colored slice with a name for each restaurant
    @Override
    protected void onDraw(@NonNull Canvas canvas){
        super.onDraw(canvas);
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(centerX, centerY);

        // Nothing to draw if there are no restaurants
        if (restaurants.isEmpty()) {
            return;
        }

        wheelBox.set(centerX - radius, centerY - radius,centerX + radius, centerY + radius);
        float sweep = 360f / restaurants.size(); // angle of each slice

        for (int i = 0; i < restaurants.size(); i++) {
            // Slice 0 is centered at the top (-90°), under the pointer
            float startAngle = -90 - sweep / 2 + i * sweep;
            slicePaint.setColor(sliceColors[i % 6]);
            canvas.drawArc(wheelBox, startAngle, sweep, true, slicePaint);
            canvas.drawArc(wheelBox, startAngle, sweep, true, dividerPaint);

            // get slice middle point
            float midAngle = startAngle + sweep / 2;
            double rad = Math.toRadians(midAngle);
            float textX = centerX + (float) (radius * 0.62 * Math.cos(rad));
            float textY = centerY + (float) (radius * 0.62 * Math.sin(rad));

            // Shorten long names so they fit inside the slice
            String label = restaurants.get(i);
            if (label.length() > 12) {
                label = label.substring(0, 12) + "…";
            }

            // White text on the darker colors (1 and 4), dark text on the rest
            int colorIndex = i % 6;
            textPaint.setColor((colorIndex == 0 || colorIndex == 3) ? lightText : darkText);

            // Rotate the text along the slice, flipping it on the left half
            // so it is never upside down
            float rotation = midAngle;
            float normalized = (midAngle + 360) % 360;
            if (normalized > 90 && normalized < 270) {
                rotation += 180;
            }

            canvas.save();
            canvas.rotate(rotation, textX, textY);
            float centerOffset = (textPaint.descent() + textPaint.ascent()) / 2; // centers text vertically
            canvas.drawText(label, textX, textY - centerOffset, textPaint);
            canvas.restore();
        }

        slicePaint.setColor(ContextCompat.getColor(getContext(), R.color.wheel_1));
    }

    // Gives the wheel its restaurant names and redraws it
    public void setItems(List<String> names) {
        restaurants = names;
        invalidate();
    }

    // Spins the wheel so it stops with slice "index" under the pointer,
    // then runs onEnd (used to open the Winner screen)
    public void spinTo(int index, Runnable onEnd) {
        float sweep = 360f / restaurants.size();
        float from = getRotation();
        // 5 full turns, then the extra angle that brings the winner to the top
        float to = 5 * 360 + (360 - index * sweep);

        ObjectAnimator animator = ObjectAnimator.ofFloat(this, "rotation", from, to);
        animator.setDuration(3500);                                // 3.5 seconds
        animator.setInterpolator(new DecelerateInterpolator(2f)); // starts fast, slows down
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                setRotation(to % 360); // keep the angle small for the next spin
                if (onEnd != null) {
                    onEnd.run();
                }
            }
        });
        animator.start();
    }

    // Color of a slice, used for the matching dot in the legend chips
    public int getSliceColor(int index) {
        return sliceColors[index % 6];
    }
}