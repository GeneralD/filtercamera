/*
 * Created by Yumenosuke Koukata on 6/22/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.preview;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;

import net.protyposis.android.spectaculum.SpectaculumView;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * An implementation of the OnFrameCapturedCallback that saves captured frames to png files.
 */
public class OnCapturedFrameSavedCallback implements SpectaculumView.OnFrameCapturedCallback {

	protected Context mContext;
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
		String name = mFileNamePrefix + System.currentTimeMillis() + ".png";
		final boolean result = saveBitmapToFile(bitmap, name);
		File path = mContext.getFileStreamPath(name);
		if (result)
			Log.i(getClass().getSimpleName(), String.format("a bitmap(%dx%d) has saved to %s", bitmap.getWidth(), bitmap.getHeight(), path));
		if (onSavingImageCompletedListener != null) onSavingImageCompletedListener.onCompleted(path, result);
	}

	private boolean saveBitmapToFile(Bitmap bitmap, String name) {
		try {
			FileOutputStream fos = mContext.openFileOutput(name, Context.MODE_PRIVATE);
			BufferedOutputStream bos = new BufferedOutputStream(fos);
			bitmap.compress(Bitmap.CompressFormat.PNG, 90, bos);
			bos.close();
			return true;
		} catch (IOException e) {
			Log.e(getClass().getSimpleName(), "failed to save frame", e);
		}
		return false;
	}

	public interface OnSavingImageCompletedListener {

		void onCompleted(File path, boolean success);
	}
}
