/*
 * Created by Yumenosuke Koukata on 6/26/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import net.protyposis.android.spectaculum.CameraView;

/**
 * @author yumenosuke-k
 * @since 2017/06/26
 */

public class ForceScaleCameraView extends CameraView {

	public ForceScaleCameraView(Context context) {
		super(context);
	}

	public ForceScaleCameraView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		int width = getDefaultSize(mImageWidth, widthMeasureSpec);
		int height = getDefaultSize(mImageHeight, heightMeasureSpec);
		if (mImageWidth > 0 && mImageHeight > 0) {

			int widthSpecMode = MeasureSpec.getMode(widthMeasureSpec);
			int widthSpecSize = MeasureSpec.getSize(widthMeasureSpec);
			int heightSpecMode = MeasureSpec.getMode(heightMeasureSpec);
			int heightSpecSize = MeasureSpec.getSize(heightMeasureSpec);

			if (widthSpecMode == MeasureSpec.EXACTLY && heightSpecMode == MeasureSpec.EXACTLY) {
				// the size is fixed
				width = widthSpecSize;
				height = heightSpecSize;

				// for compatibility, we adjust size based on aspect ratio
				if (mImageWidth * height < width * mImageHeight) {
					//Log.i("@@@", "image too wide, correcting");
					width = height * mImageWidth / mImageHeight;
				} else if (mImageWidth * height > width * mImageHeight) {
					//Log.i("@@@", "image too tall, correcting");
					height = width * mImageHeight / mImageWidth;
				}
			} else if (widthSpecMode == MeasureSpec.EXACTLY) {
				// only the width is fixed, adjust the height to match aspect ratio if possible
				width = widthSpecSize;
				height = width * mImageHeight / mImageWidth;
				if (heightSpecMode == MeasureSpec.AT_MOST && height > heightSpecSize) {
					// couldn't match aspect ratio within the constraints
					height = heightSpecSize;
				}
			} else if (heightSpecMode == MeasureSpec.EXACTLY) {
				// only the height is fixed, adjust the width to match aspect ratio if possible
				height = heightSpecSize;
				width = height * mImageWidth / mImageHeight;
				if (widthSpecMode == MeasureSpec.AT_MOST && width > widthSpecSize) {
					// couldn't match aspect ratio within the constraints
					width = widthSpecSize;
				}
			} else {
				// neither the width nor the height are fixed, try to use actual video size
				width = mImageWidth;
				height = mImageHeight;
				if (heightSpecMode == MeasureSpec.AT_MOST && height > heightSpecSize) {
					// too tall, decrease both width and height
					height = heightSpecSize;
					width = height * mImageWidth / mImageHeight;
				}
				if (widthSpecMode == MeasureSpec.AT_MOST && width > widthSpecSize) {
					// too wide, decrease both width and height
					width = widthSpecSize;
					height = width * mImageHeight / mImageWidth;
				}
			}
		} else {
			// no size yet, just adopt the given spec sizes
		}

		// added codes
		View parent = (View) getParent();
		final float pw = parent.getWidth();
		final float ph = parent.getHeight();
		final float pAsp = pw / ph;
		final float asp = (float) width / (float) height;

		float w, h;
		if (asp > pAsp) {
			w = pw;
			h = (pw / asp);
		} else {
			w = (asp * ph);
			h = ph;
		}

		setMeasuredDimension((int) w, (int) h);
	}
}
