/*
 * Created by Yumenosuke Koukata on 6/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseAndStringRequestListener;
import com.androidnetworking.interfaces.UploadProgressListener;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import filter_camera.zyxw.com.filtercamera.settings.Settings;
import filter_camera.zyxw.com.filtercamera.spectaculum.MyOnFrameCapturedCallback;
import filter_camera.zyxw.com.filtercamera.spectaculum.SpectaculumActivity;
import okhttp3.Response;

/**
 * @author yumenosuke-k
 * @since 2017/06/13
 */

public class PreviewActivity extends Activity implements MyOnFrameCapturedCallback.OnSavingImageCompletedListener {

	public static final String INTENT_EXTRA_NAME_FINISHED_PHOTO_PATH = "finished photo path";

	@BindView(R.id.preview_result_image_view)
	net.protyposis.android.spectaculum.ImageView resultImageView;
	@BindView(R.id.preview_background_image_view)
	ImageView backgroundImageView;
	@BindView(R.id.preview_man_button)
	ImageButton previewManButton;
	@BindView(R.id.preview_woman_button)
	ImageButton previewWomanButton;
	@BindView(R.id.preview_send_to_server_button)
	Button previewSendToServerButton;

	private enum Gender {None, Man, Woman}

	private Gender gender = Gender.None;

	@Override
	protected void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_preview);
		ButterKnife.bind(this);

		resultImageView.setTouchEnabled(true);
		// set image of a photo
		Intent intent = getIntent();
		File file = (File) intent.getSerializableExtra(SpectaculumActivity.INTENT_EXTRA_NAME_PHOTO_PATH);
		try {
			BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file));
			Bitmap bitmap = BitmapFactory.decodeStream(bis);
			resultImageView.setImageBitmap(bitmap);
			bis.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		resultImageView.setOnFrameCapturedCallback(new MyOnFrameCapturedCallback(this, "temp2", this));
	}

	@OnClick(R.id.preview_retry_button)
	public void onPreviewRetryButtonClicked() {
		finish();
	}

	@OnClick(R.id.preview_man_button)
	public void onPreviewManButtonClicked() {
		previewManButton.setEnabled(false);
		previewWomanButton.setEnabled(true);
		gender = Gender.Man;
	}

	@OnClick(R.id.preview_woman_button)
	public void onPreviewWomanButtonClicked() {
		previewManButton.setEnabled(true);
		previewWomanButton.setEnabled(false);
		gender = Gender.Woman;
	}

	@OnClick(R.id.preview_send_to_server_button)
	public void onPreviewSendToServerButtonClicked() {
		if (gender == Gender.None) {
			Toast.makeText(this, R.string.message_tell_gender, Toast.LENGTH_LONG).show();
			return;
		}
		resultImageView.captureFrame();
	}

	@Override
	public void onCompleted(final File path, boolean success) {
		final Context context = this;
		final Settings settings = Settings.sharedSettings(this);
		final String url = String.format("http://%s/add_photo.php", settings.ip);
		// TODO show HUD
		AndroidNetworking.upload(url)
				.addMultipartFile("image", path) // TODO
				.addMultipartParameter("gender", "") // TODO
				.build()
				.setUploadProgressListener(new UploadProgressListener() {
					@Override
					public void onProgress(long bytesUploaded, long totalBytes) {
						Log.v(getClass().getSimpleName(), String.format("upload progress: %d/%d (%d%%)", bytesUploaded, totalBytes, 100 * bytesUploaded / totalBytes));
						// TODO display progress on HUD
					}
				}).getAsOkHttpResponseAndString(new OkHttpResponseAndStringRequestListener() {
			@Override
			public void onResponse(Response okHttpResponse, String response) {
				// TODO dismiss HUD
				Intent intent = new Intent(context, CompletedActivity.class).putExtra(INTENT_EXTRA_NAME_FINISHED_PHOTO_PATH, path);
				startActivity(intent);
			}

			@Override
			public void onError(ANError anError) {
				anError.printStackTrace();
				Toast.makeText(context, anError.getMessage(), Toast.LENGTH_LONG).show();
			}
		});

	}
}

