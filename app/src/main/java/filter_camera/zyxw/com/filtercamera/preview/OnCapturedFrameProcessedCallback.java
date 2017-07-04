/*
 * Created by Yumenosuke Koukata on 6/24/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.preview;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;

import com.github.devnied.bitmapTransform.BitmapTransform;

import filter_camera.zyxw.com.filtercamera.R;
import filter_camera.zyxw.com.filtercamera.application.ApplicationProcess;
import filter_camera.zyxw.com.filtercamera.settings.Settings;

/**
 * @author yumenosuke-k
 * @since 2017/06/24
 */

class OnCapturedFrameProcessedCallback extends OnCapturedFrameSavedCallback {
	private static final float CROP_FACTOR = 2f / 3f;
	private final Settings settings;

	public OnCapturedFrameProcessedCallback(Context context, String fileNamePrefix) {
		super(context, fileNamePrefix);
		settings = Settings.sharedSettings(context);
	}

	public OnCapturedFrameProcessedCallback(Context context, String fileNamePrefix, OnSavingImageCompletedListener savingImageCompletedListener) {
		super(context, fileNamePrefix, savingImageCompletedListener);
		settings = Settings.sharedSettings(context);
	}

	@Override
	public void onFrameCaptured(Bitmap bitmap) {
		mask(bitmap);
		int width = settings.imageWidth;
		Bitmap cropped = cropSquare(bitmap, width, CROP_FACTOR);
		bitmap.recycle();
		super.onFrameCaptured(cropped);
	}

	private Bitmap cropSquare(Bitmap bitmap, int width, float cropFactor) {
		int w = bitmap.getWidth() > bitmap.getHeight() ? (int) ((float) bitmap.getHeight() * cropFactor) : (int) ((float) bitmap.getWidth() * cropFactor);
		int x = (bitmap.getWidth() - w) / 2;
		int y = (bitmap.getHeight() - w) / 2;
		Bitmap centerCropped = Bitmap.createBitmap(bitmap, x, y, w, w);
		Bitmap scaled = Bitmap.createScaledBitmap(centerCropped, width, width, true);
		centerCropped.recycle();
		return scaled;
	}

	private void mask(Bitmap bitmap) {
		Bitmap mask = getFillMaskBitmap(bitmap);
		BitmapTransform.createBitmap(bitmap, mask, PorterDuff.Mode.DST_IN, false, false);
		assert mask != null;
		mask.recycle();
	}

	private Bitmap getFillMaskBitmap(Bitmap target) {
		Bitmap mask = getMaskBitmap();
		if (mask == null) return null;

		Bitmap fillMask = Bitmap.createBitmap(target.getWidth(), target.getHeight(), Bitmap.Config.ARGB_8888);

		float fillMaskAspect = (float) fillMask.getWidth() / (float) fillMask.getHeight();
		float maskAspect = (float) mask.getWidth() / (float) mask.getHeight();

		Canvas canvas = new Canvas(fillMask);
		float l, t, r, b;
		if (fillMaskAspect < maskAspect) {
			float w = fillMask.getWidth();
			float h = w / maskAspect;
			float margin = (fillMask.getHeight() - h) / 2f;
			l = 0;
			r = w;
			t = margin;
			b = t + h;
		} else {
			float h = fillMask.getHeight();
			float w = maskAspect * h;
			float margin = (fillMask.getWidth() - w) / 2f;
			t = 0;
			b = fillMask.getHeight();
			l = margin;
			r = l + w;
		}
		canvas.drawBitmap(mask, new Rect(0, 0, mask.getWidth(), mask.getHeight()), new RectF(l, t, r, b), null);
		mask.recycle();

		return fillMask;
	}

	public Bitmap getMaskBitmap() {
		ApplicationProcess appProcess = ApplicationProcess.sharedProcess();
		int id = 0;
		switch (appProcess.getGeneration()) {
			case Adult:
				switch (appProcess.getGender()) {
					case Man:
						id = R.drawable.mask_adult_boy;
						break;
					case Woman:
						id = R.drawable.mask_adult_girl;
						break;
					default:
						return null;
				}
				break;
			case Child:
				switch (appProcess.getGender()) {
					case Man:
						id = R.drawable.mask_child_boy;
						break;
					case Woman:
						id = R.drawable.mask_child_girl;
						break;
					default:
						return null;
				}
				break;
		}
//		return BitmapFactory.decodeResource(mContext.getResources(), id);
		return BitmapTransform.getBitmapResources(mContext, id);
	}
}
