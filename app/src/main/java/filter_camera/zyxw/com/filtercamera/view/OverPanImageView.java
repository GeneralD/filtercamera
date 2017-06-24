/*
 * Created by Yumenosuke Koukata on 6/24/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.view;

import android.content.Context;
import android.support.annotation.FloatRange;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import net.protyposis.android.spectaculum.ImageView;
import net.protyposis.android.spectaculum.LibraryHelper;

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
	public boolean onTouchEvent(MotionEvent event) {
		boolean event1 = scaleGestureDetector.onTouchEvent(event);
		boolean event2 = gestureDetector.onTouchEvent(event);
		return event1 || event2;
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
