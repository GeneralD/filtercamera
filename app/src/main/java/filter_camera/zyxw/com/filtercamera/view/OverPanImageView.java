/*
 * Created by Yumenosuke Koukata on 6/24/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.view;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.support.annotation.FloatRange;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import net.protyposis.android.spectaculum.ImageView;
import net.protyposis.android.spectaculum.LibraryHelper;
import net.protyposis.android.spectaculum.gles.GLRenderer;

/**
 * @author yumenosuke-k
 * @since 2017/06/23
 */

public class OverPanImageView extends ImageView {
	private ScaleGestureDetector scaleGestureDetector;
	private GestureDetector gestureDetector;

	private float minZoomLevel = 1f;
	private float overPanFactor = 1f;
	private boolean capturingFrame = false;

	private Bitmap mBitmap;

	public OverPanImageView(Context context) {
		super(context);
		init();
	}

	public OverPanImageView(Context context, AttributeSet attrs) {
		super(context, attrs);
		init();
	}

	private void init() {
		if (isInEditMode()) return;

		scaleGestureDetector = new ScaleGestureDetector(getContext(), new ScaleGestureDetector.SimpleOnScaleGestureListener() {
			@Override
			public boolean onScale(ScaleGestureDetector detector) {
				final float snappingRange = 0.02f;

				float zoomLevel = getZoomLevel();

				zoomLevel *= detector.getScaleFactor();

				if (LibraryHelper.isBetween(zoomLevel, 1 - snappingRange, 1 + snappingRange)) {
					zoomLevel = 1.0f;
				}

				// limit zooming to magnification zooms (zoom-ins)
				if (zoomLevel < minZoomLevel) {
					zoomLevel = minZoomLevel;
				}

				setZoom(zoomLevel);
				return true;
			}
		});

		gestureDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
			@Override
			public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
				final float snappingRange = 0.02f;

				float panX = getPanX();
				float panY = getPanY();
				float zoomLevel = getZoomLevel();
				// divide by zoom level to adjust panning speed to zoomed picture size
				// multiply by fixed scaling factor to compensate for panning lag
				panX += distanceX / getWidth() / zoomLevel * 1.2f;
				panY += distanceY / getHeight() / zoomLevel * 1.2f;

				float panSnappingRange = snappingRange / zoomLevel;
				if (LibraryHelper.isBetween(panX, -panSnappingRange, +panSnappingRange)) {
					panX = 0;
				}
				if (LibraryHelper.isBetween(panY, -panSnappingRange, +panSnappingRange)) {
					panY = 0;
				}

				float z = zoomLevel * overPanFactor;
				float maxPanX = Math.abs((1.0f / z) - 1.0f);
				float maxPanY = Math.abs((1.0f / z) - 1.0f);
				panX = LibraryHelper.clamp(panX, -maxPanX, maxPanX);
				panY = LibraryHelper.clamp(panY, -maxPanY, maxPanY);

				setPan(panX, panY);
				return true;
			}

			@Override
			public boolean onDoubleTap(MotionEvent e) {
				setZoom(1f);
				setPan(0, 0);
				return true;
			}
		});

		setTouchEnabled(true);
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		DisplayMetrics displayMetrics = new DisplayMetrics();
		((Activity) getContext()).getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
		int displayHeight = displayMetrics.heightPixels;
		int displayWidth = displayMetrics.widthPixels;
		float displayAspect = (float) displayWidth / (float) displayHeight;
		float imageAspect = (float) mImageWidth / (float) mImageHeight;
		if (displayAspect < imageAspect) setMeasuredDimension(displayWidth, (int) ((float) displayWidth / imageAspect));
		else setMeasuredDimension((int) (imageAspect * (float) displayHeight), displayHeight);
	}

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		boolean event1 = scaleGestureDetector.onTouchEvent(event);
		boolean event2 = gestureDetector.onTouchEvent(event);
		return event1 || event2;
	}

	/**
	 * See: {@link #captureFrame()}
	 */
	@Override
	public void setImageBitmap(Bitmap bitmap) {
		super.setImageBitmap(bitmap);
		mBitmap = bitmap;
	}

	/**
	 * {@link #captureFrame()} and {@link #setImageBitmap(Bitmap)} are overridden to fix a bug.<br>
	 * about the bug:<br>
	 * If activity has an instance of view extends {@link #SpectaculumView} have not been destroyed and {@link #setImageBitmap(Bitmap)} is called in next activity's onCreate methods,
	 * and {@link #captureFrame()} is called without calling {@link #setPan(float, float)} or {@link #setZoom(float)} by any user touch, captured bitmap will be black.<br>
	 * Memo:<br>
	 * I tried to call {@link #setPan(float, float)}, {@link #setZoom(float)} or {@link #requestRender(GLRenderer.RenderRequest)} before calling {@link #captureFrame()}, but not effective.<br>
	 * I also tried to occur touch event programmatically, but...<br>
	 * TODO Fix this problem
	 */
	@Override
	public void captureFrame() {
		float x = getPanX();
		float y = getPanY();
		setImageBitmap(mBitmap);
		setPan(x, y);

		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				OverPanImageView.super.captureFrame();
			}
		}, 1000);

	}

	@FloatRange(from = 0f, to = 1f, fromInclusive = false)
	public float getMinZoomLevel() {
		return minZoomLevel;
	}

	public void setMinZoomLevel(@FloatRange(from = 0f, to = 1f, fromInclusive = false) float minZoomLevel) {
		this.minZoomLevel = minZoomLevel;
	}

	@FloatRange(from = 1f, to = 2f)
	public float getOverPanFactor() {
		return overPanFactor;
	}

	public void setOverPanFactor(@FloatRange(from = 1f, to = 2f) float overPanFactor) {
		this.overPanFactor = overPanFactor;
	}

}
