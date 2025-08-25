package com.example.myapp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Movie;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import java.io.InputStream;

public class GifImageView extends View {

    private Movie movie;
    private long movieStart;

    public GifImageView(Context context) {
        super(context);
        initialize(context);
    }

    public GifImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    public GifImageView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        initialize(context);
    }

    private void initialize(Context context) {
        @SuppressLint("ResourceType") InputStream is = context.getResources().openRawResource(R.drawable.valert);
        movie = Movie.decodeStream(is);
        if (movie == null) {
            // Fallback or log error if GIF decoding fails
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (movie != null) {
            long now = SystemClock.uptimeMillis();
            if (movieStart == 0) {
                movieStart = now;
            }
            int duration = movie.duration();
            if (duration == 0) {
                duration = 1000; // Default duration if not set
            }
            int relTime = (int) ((now - movieStart) % duration);
            movie.setTime(relTime);
            movie.draw(canvas, 0, 0);
            invalidate();
        }
    }

    public void setGifResource(int resId) {
        InputStream is = getContext().getResources().openRawResource(resId);
        movie = Movie.decodeStream(is);
        movieStart = 0;
        invalidate();
    }
}