/*
 * Created by Yumenosuke Koukata on 6/26/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.view;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.hardware.Camera;
import android.os.Handler;
import android.support.annotation.FloatRange;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.View;
import android.view.WindowManager;

import com.annimon.stream.Stream;
import com.annimon.stream.function.Predicate;

import net.protyposis.android.spectaculum.InputSurfaceHolder;
import net.protyposis.android.spectaculum.SpectaculumView;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import filter_camera.zyxw.com.filtercamera.settings.Settings;

/**
 * @author yumenosuke-k
 * @since 2017/06/26
 */

public class MyCameraView extends SpectaculumView implements Camera.PictureCallback {

	private static final String TAG = MyCameraView.class.getSimpleName();
	private static final String DEFAULT_FOCUS_MODE = Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO;

	private Camera mCamera;
	private int mCameraId;
	private int cameraDisplayOrientation;
	private Settings settings;
	private boolean capturing = false;
	private float pictureSizeScaleBuffer = 1;
	private boolean zoomAndPanEnabled;
	private boolean touchFocusEnabled;

	public MyCameraView(Context context) {
		super(context);
		init(context);
	}

	public MyCameraView(Context context, AttributeSet attrs) {
		super(context, attrs);
		init(context);
	}

	private void init(Context context) {
		if (isInEditMode()) return;

		settings = Settings.sharedSettings(context);

		mCameraId = 0;
		if (!checkCameraHardware(context)) {
			Log.w(TAG, "no camera present");
		}
	}

	@Override
	public void onInputSurfaceCreated(InputSurfaceHolder inputSurfaceHolder) {
		startCamera();
	}

	@Override
	public void surfaceDestroyed(SurfaceHolder holder) {
		stopCamera();
		super.surfaceDestroyed(holder);
	}

	@Override
	public void onResume() {
		super.onResume();
		if (settings.autoRestoreZoom) forceRestoreZoom(5, 500);
	}

	@Override
	public void onPause() {
		if (settings.autoRestoreZoom) storeZoom();
		stopCamera();
		super.onPause();
	}

	private boolean blockAutoFocus;

	@Override
	public boolean onTouchEvent(final MotionEvent event) {
		if (zoomAndPanEnabled) super.onTouchEvent(event);
		if (touchFocusEnabled && !blockAutoFocus && event.getAction() == MotionEvent.ACTION_DOWN && mCamera != null) {
			blockAutoFocus = true;
			Camera.Parameters params = mCamera.getParameters();
			if (params.getMaxNumFocusAreas() > 0) {
				int x = (int) event.getY();
				int y = (int) (getWidth() - event.getX());
				int fx = x * 2000 / params.getPreviewSize().width - 1000;
				int fy = y * 2000 / params.getPreviewSize().width - 1000;
				if (fx < -950) fx = -950;
				if (fx > 950) fx = 950;
				if (fy < -950) fy = -950;
				if (fy > 950) fy = 950;
				List<Camera.Area> area = new ArrayList<>();
				area.add(new Camera.Area(new Rect(fx - 50, fy - 50, fx + 50, fy + 50), 1));
				params.setFocusAreas(area);
				params.setFocusMode(Camera.Parameters.FOCUS_MODE_AUTO);
				mCamera.setParameters(params);
				mCamera.autoFocus(new Camera.AutoFocusCallback() {
					@Override
					public void onAutoFocus(boolean success, Camera camera) {
						blockAutoFocus = false;
					}
				});
			}
		}
		return true;
	}

	@Override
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

	@Override
	public void captureFrame() {
		if (capturing) return;
		capturing = true;
		mCamera.takePicture(null, null, this);
	}

	@Override
	public void onPictureTaken(byte[] data, Camera camera) {
		Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
		Matrix matrix = new Matrix();
		matrix.postRotate(cameraDisplayOrientation);
		Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
		bitmap.recycle();
		OnFrameCapturedCallback frameCapturedCallback = getOnFrameCapturedCallback();
		assert frameCapturedCallback != null;
		frameCapturedCallback.onFrameCaptured(rotated);
		capturing = false;
	}

	public boolean supportsCameraSwitch() {
		return Camera.getNumberOfCameras() > 1;
	}

	public void switchCamera() {
		mCameraId = ((mCameraId + 1) % Camera.getNumberOfCameras());
		stopCamera();
		startCamera();
	}

	public void setPictureSizeScaleBuffer(@FloatRange(from = 1f, to = 2f) float pictureSizeScaleBuffer) {
		this.pictureSizeScaleBuffer = pictureSizeScaleBuffer;
	}

	private void startCamera() {
		try {
			if (mCamera == null) {
				mCamera = Camera.open(mCameraId);

				// enable autofocus if available
				List<String> supportedFocusModes = mCamera.getParameters().getSupportedFocusModes();
				final Camera.Parameters params = mCamera.getParameters();
				if (supportedFocusModes != null && supportedFocusModes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO))
					params.setFocusMode(DEFAULT_FOCUS_MODE);
				adjustPreviewSizeAndPictureSize(params);
				mCamera.setParameters(params);

				// set orientation
				Camera.CameraInfo info = new Camera.CameraInfo();
				Camera.getCameraInfo(mCameraId, info);
				WindowManager windowManager = (WindowManager) getContext().getSystemService(Context.WINDOW_SERVICE);
				int rotation = windowManager.getDefaultDisplay().getRotation();
				int degrees = 0;
				switch (rotation) {
					case Surface.ROTATION_0:
						degrees = 0;
						break;
					case Surface.ROTATION_90:
						degrees = 90;
						break;
					case Surface.ROTATION_180:
						degrees = 180;
						break;
					case Surface.ROTATION_270:
						degrees = 270;
						break;
				}
				int result;
				if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
					result = (info.orientation + degrees) % 360;
					result = (360 - result) % 360;
				} else {
					result = (info.orientation - degrees + 360) % 360;
				}
				mCamera.setDisplayOrientation(result);
				cameraDisplayOrientation = result;

				// setup preview
				mCamera.setPreviewTexture(getInputHolder().getSurfaceTexture());
				mCamera.startPreview();

				int width, height;
				if (result == 0 || result == 180) {
					width = mCamera.getParameters().getPreviewSize().width;
					height = mCamera.getParameters().getPreviewSize().height;
				} else {
					// swap width/height in portrait mode for a correct aspect ratio
					height = mCamera.getParameters().getPreviewSize().width;
					width = mCamera.getParameters().getPreviewSize().height;
				}

				updateResolution(width, height);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/*
	private void adjustPreviewSizeAndPictureSize(Camera.Parameters params) {
		// set picture size and preview size
		final Stream<Camera.Size> picSizes = Stream.of(params.getSupportedPictureSizes());
		final Stream<Camera.Size> preSizes = Stream.of(params.getSupportedPreviewSizes());
		Comparator<? super Camera.Size> maxComp = new Comparator<Camera.Size>() {
			@Override
			public int compare(Camera.Size o1, Camera.Size o2) {
				return o1.width * o1.height - o2.width * o2.height;
			}
		};
		Camera.Size pic = picSizes.max(maxComp).get();
		Camera.Size pre = preSizes.max(maxComp).get();
		params.setPictureSize(pic.width, pic.height);
		params.setPreviewSize(pre.width, pre.height);

		Log.i(TAG, String.format("picture size: %dx%d, preview size: %dx%d", pic.width, pic.height, pre.width, pre.height));
	}
	/*/
	private void adjustPreviewSizeAndPictureSize(Camera.Parameters params) {

		DisplayMetrics displayMetrics = new DisplayMetrics();
		((Activity) getContext()).getWindowManager().getDefaultDisplay().getMetrics(displayMetrics); // exclude software buttons area but include top-bar
		int screenWidth = displayMetrics.widthPixels;
		int screenHeight = displayMetrics.heightPixels;
		final float screenAspect = calculateAspect(screenWidth, screenHeight);

		Log.i(TAG, String.format("display size: %dx%d, aspect: %f", screenWidth, screenHeight, screenAspect));

		// set picture size and preview size
		final Stream<Camera.Size> picSizes = Stream.of(params.getSupportedPictureSizes());
		final Stream<Camera.Size> preSizes = Stream.of(params.getSupportedPreviewSizes());

		final Camera.Size pic = picSizes.filter(new Predicate<Camera.Size>() {
			@Override
			public boolean test(Camera.Size value) {
				float asp = calculateAspect(value);
				return screenAspect <= asp;
			}
		}).filter(new Predicate<Camera.Size>() {
			final int minRequiredPicSize = (int) ((float) settings.imageWidth * pictureSizeScaleBuffer);

			@Override
			public boolean test(Camera.Size value) {
				return Math.min(value.width, value.height) >= minRequiredPicSize;
			}
		}).min(new Comparator<Camera.Size>() {
			@Override
			public int compare(Camera.Size o1, Camera.Size o2) {
				return o1.width - o2.width;
			}
		}).get();

		final float pictureAspect = calculateAspect(pic);

		// select preview size whose aspect is same as picture's.
		final Camera.Size pre = preSizes.filter(new Predicate<Camera.Size>() {
			@Override
			public boolean test(Camera.Size value) {
				float asp = calculateAspect(value);
				return Math.abs(asp - pictureAspect) < .02f;
			}
		}).max(new Comparator<Camera.Size>() {
			@Override
			public int compare(Camera.Size o1, Camera.Size o2) {
				return o1.width - o2.width;
			}
		}).get();

		final float previewAspect = calculateAspect(pre);

		params.setPictureSize(pic.width, pic.height);
		params.setPreviewSize(pre.width, pre.height);

		Log.i(TAG, String.format("picture size: %dx%d, aspect: %f", pic.width, pic.height, pictureAspect));
		Log.i(TAG, String.format("preview size: %dx%d, aspect: %f", pre.width, pre.height, previewAspect));
	}

	private float calculateAspect(int w, int h) {
		return (float) Math.min(w, h) / (float) Math.max(w, h);
	}

	private float calculateAspect(Camera.Size size) {
		return calculateAspect(size.width, size.height);
	}

	//*/

	private void stopCamera() {
		if (mCamera != null) {
			mCamera.stopPreview();
			mCamera.release();
			mCamera = null;
		}
	}

	/**
	 * Check if this device has a camera
	 */
	private boolean checkCameraHardware(Context context) {
		if (isInEditMode()) {
			// there's no camera in the layout editor available
			return false;
		}
		if (context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA)) {
			// this device has a camera
			return true;
		} else {
			// no camera on this device
			return false;
		}
	}

	private OnFrameCapturedCallback getOnFrameCapturedCallback() {
		try {
			Field field = SpectaculumView.class.getDeclaredField("mOnFrameCapturedCallback");
			field.setAccessible(true);
			Object value = field.get(this);
			field.setAccessible(false);
			if (value == null) return null;
			if (OnFrameCapturedCallback.class.isAssignableFrom(value.getClass()))
				return (OnFrameCapturedCallback) value;
//			throw new RuntimeException("Wrong Value");
		} catch (NoSuchFieldException | IllegalAccessException e) {
			e.printStackTrace();
		}
		return null;
	}

	private void storeZoom() {
		float zoom = getZoomLevel();
		settings.zoomLevel = zoom;
		settings.save(getContext());
	}

	private void restoreZoom() {
		float zoom = Math.max(.25f, Math.min(settings.zoomLevel, 4f));
		setZoom(zoom);

	}

	private void forceRestoreZoom(final int times, final long interval) {
		if (times == 0) {
			Log.v(getClass().getSimpleName(), "pulsing to request zoom ended.");
			return;
		}
		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				restoreZoom();
				forceRestoreZoom(times - 1, interval);
			}
		}, interval);
	}

	/**
	 * Sets zooming and panning enabled.
	 *
	 * @param enabled the enabled
	 */
	public void setZoomAndPanEnabled(boolean enabled) {
		if (this.zoomAndPanEnabled = enabled) setTouchEnabled(true);
	}

	/**
	 * Is zooming and panning enabled.
	 *
	 * @return the boolean
	 */
	public boolean isZoomAndPanEnabled() {
		return zoomAndPanEnabled;
	}

	/**
	 * Sets touch-focus enabled.
	 *
	 * @param enabled the enabled
	 */
	public void setTouchFocusEnabled(boolean enabled) {
		if (this.touchFocusEnabled = enabled) setTouchEnabled(true);
	}

	/**
	 * Is touch-focus enabled.
	 *
	 * @return the boolean
	 */
	public boolean isTouchFocusEnabled() {
		return touchFocusEnabled;
	}

}
