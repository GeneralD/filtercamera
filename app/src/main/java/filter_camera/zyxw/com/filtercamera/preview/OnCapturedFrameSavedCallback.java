/*
 * Created by Yumenosuke Koukata on 6/22/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.preview;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;

import com.github.devnied.bitmapTransform.BitmapTransform;

import net.protyposis.android.spectaculum.SpectaculumView;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import filter_camera.zyxw.com.filtercamera.R;
import filter_camera.zyxw.com.filtercamera.application.ApplicationProcess;

/**
 * An implementation of the OnFrameCapturedCallback that saves captured frames to png files.
 */
public class OnCapturedFrameSavedCallback implements SpectaculumView.OnFrameCapturedCallback {

	private Context mContext;
	private String mFileNamePrefix;
	private OnSavingImageCompletedListener onSavingImageCompletedListener;

	/**
	 * @param context
	 * @param fileNamePrefix result bitmap will be saved onto disk with this name, or null means no need to save.
	 */
	public OnCapturedFrameSavedCallback(Context context, String fileNamePrefix) {
		this(context, fileNamePrefix, null);
	}

	/**
	 * @param context
	 * @param fileNamePrefix result bitmap will be saved onto disk with this name, or null means no need to save.
	 */
	public OnCapturedFrameSavedCallback(Context context, String fileNamePrefix, OnSavingImageCompletedListener savingImageCompletedListener) {
		mContext = context;
		mFileNamePrefix = fileNamePrefix;
		onSavingImageCompletedListener = savingImageCompletedListener;
	}

	@Override
	public void onFrameCaptured(Bitmap bitmap) {
		final File targetFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
				mFileNamePrefix + System.currentTimeMillis() + ".png");
		final boolean result = saveBitmapToFile(bitmap, targetFile);
		if (result) Toast.makeText(mContext, "Saved frame to " + targetFile.getPath(), Toast.LENGTH_LONG).show();
		else Toast.makeText(mContext, "Failed saving frame", Toast.LENGTH_LONG).show();
		if (onSavingImageCompletedListener != null) onSavingImageCompletedListener.onCompleted(targetFile, result);
	}

	private boolean saveBitmapToFile(Bitmap bitmap, File file) {
		trim(bitmap);
		try {
			BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(file));
			bitmap.compress(Bitmap.CompressFormat.PNG, 90, bos);
			bos.close();
			return true;
		} catch (IOException e) {
			Log.e(getClass().getSimpleName(), "failed to save frame", e);
		}
		return false;
	}

	private void trim(Bitmap bitmap) {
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
		return BitmapFactory.decodeResource(mContext.getResources(), id);
	}

	public interface OnSavingImageCompletedListener {

		void onCompleted(File path, boolean success);
	}
}
