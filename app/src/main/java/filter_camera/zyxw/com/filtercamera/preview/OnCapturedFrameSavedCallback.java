/*
 * Created by Yumenosuke Koukata on 6/22/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.preview;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Environment;
import android.os.Handler;
import android.util.Log;
import android.widget.Toast;

import net.protyposis.android.spectaculum.SpectaculumView;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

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
		if (onSavingImageCompletedListener != null) {
			if (handler != null) handler.post(new Runnable() {
				@Override
				public void run() {
					onSavingImageCompletedListener.onCompleted(targetFile, result);
				}
			});
			else onSavingImageCompletedListener.onCompleted(targetFile, result);
		}
	}

	private boolean saveBitmapToFile(Bitmap bitmap, File file) {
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

	private Handler handler;

	public void setHandler(Handler handler) {
		this.handler = handler;
	}

	public interface OnSavingImageCompletedListener {

		void onCompleted(File path, boolean success);
	}
}
