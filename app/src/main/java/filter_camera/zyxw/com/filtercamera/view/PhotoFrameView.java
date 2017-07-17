/*
 * Created by Yumenosuke Koukata on 6/24/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.support.annotation.ColorInt;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.util.Log;

import java.util.Random;

import filter_camera.zyxw.com.filtercamera.BuildConfig;
import filter_camera.zyxw.com.filtercamera.R;
import filter_camera.zyxw.com.filtercamera.application.ApplicationProcess;
import filter_camera.zyxw.com.filtercamera.application.Gender;
import filter_camera.zyxw.com.filtercamera.application.Generation;

/**
 * @author yumenosuke-k
 * @since 2017/06/23
 */

public class PhotoFrameView extends android.support.v7.widget.AppCompatImageView {

	private Rect rect = new Rect();
	private Paint paint = new Paint();
	private float imageAspect = 1;

	public PhotoFrameView(Context context) {
		super(context);
		init();
	}

	public PhotoFrameView(Context context, AttributeSet attrs) {
		super(context, attrs);
		init();
	}

	public PhotoFrameView(Context context, AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		init();
	}

	private void init() {
		setScaleType(ScaleType.FIT_CENTER);
		paint.setColor(Color.BLACK);

		if (isInEditMode()) {
			setRandomImage();
		} else {
			updateImage();
		}
	}

	@Override
	public void setImageDrawable(@Nullable Drawable drawable) {
		BitmapDrawable bd = (BitmapDrawable) drawable;
		if (bd != null) {
			imageAspect = (float) bd.getBitmap().getWidth() / (float) bd.getBitmap().getHeight();
		}
		super.setImageDrawable(drawable);
	}

	public void updateImage() {
		ApplicationProcess applicationProcess = ApplicationProcess.sharedProcess();
		setImage(applicationProcess.getGender(), applicationProcess.getGeneration());
	}

	private void setRandomImage() {
		if (BuildConfig.FLAVOR.equals("okasan")) {
			setImage(Gender.Man, Generation.Adult);
			return;
		}

		Random r = new Random();
		setImage(r.nextBoolean() ? Gender.Man : Gender.Woman, r.nextBoolean() ? Generation.Adult : Generation.Child);
	}

	private void setImage(Gender gender, Generation generation) {
		setVisibility(VISIBLE);
		switch (gender) {
			case Man:
				switch (generation) {
					case Adult:
						setImageResource(R.drawable.adult_boy);
						break;
					case Child:
						setImageResource(R.drawable.child_boy);
						break;
					default:
						Log.e(getClass().getSimpleName(), "no generation selected.");
						setVisibility(INVISIBLE);
						break;
				}
				break;
			case Woman:
				switch (generation) {
					case Adult:
						setImageResource(R.drawable.adult_girl);
						break;
					case Child:
						setImageResource(R.drawable.child_girl);
						break;
					default:
						Log.e(getClass().getSimpleName(), "no generation selected.");
						setVisibility(INVISIBLE);
						break;
				}
				break;
			default:
				Log.e(getClass().getSimpleName(), "no gender selected.");
				setVisibility(INVISIBLE);
				break;
		}
	}

	@Override
	protected void onDraw(Canvas canvas) {
		if (BuildConfig.FLAVOR.equals("okasan")) {
			super.onDraw(canvas);
			return;
		}

		if (getWidth() / imageAspect < getHeight()) {
			int offset = (getHeight() - (int) (getWidth() / imageAspect)) / 2;
			rect.set(0, 0, getWidth(), offset);
			canvas.drawRect(rect, paint);
			rect.set(0, getHeight() - offset, getWidth(), getHeight());
			canvas.drawRect(rect, paint);
		} else {
			int offset = (getWidth() - (int) (getHeight() * imageAspect)) / 2;
			rect.set(0, 0, offset, getHeight());
			canvas.drawRect(rect, paint);
			rect.set(getWidth() - offset, 0, getWidth(), getHeight());
			canvas.drawRect(rect, paint);
		}

		super.onDraw(canvas);
	}

	public void setMaskingColor(@ColorInt int color) {
		paint.setColor(color);
	}

	@ColorInt
	public int getMaskingColor() {
		return paint.getColor();
	}

}
