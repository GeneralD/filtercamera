/*
 * Created by Yumenosuke Koukata on 5/24/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */
package filter_camera.zyxw.com.filtercamera;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.view.TextureView;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

/**
 * The type Camera activity.
 */
public class CameraActivity extends AppCompatActivity {
	private static final int REQUEST_CAMERA_PERMISSION = 101;

	@BindView(R.id.camera_texture_view)
	TextureView textureView;
	@BindView(R.id.completed_background_image_view)
	ImageView bgImageView;

	private CameraRenderer renderer;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_camera);
		ButterKnife.bind(this);

		// Should we show an explanation?
		if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
			if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA))
				Toast.makeText(this, "Camera access is required.", Toast.LENGTH_SHORT).show();
			else ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA},
					REQUEST_CAMERA_PERMISSION);
		else setupCameraPreviewView();
	}

	@Override
	public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
		switch (requestCode) {
			case REQUEST_CAMERA_PERMISSION: {
				if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
					setupCameraPreviewView();
			}
		}
	}

	/**
	 * Sets camera preview view.
	 */
	void setupCameraPreviewView() {
		renderer = new CameraRenderer(this);
		renderer.setSelectedFilter(R.id.filter21);
		assert textureView != null;
		textureView.setSurfaceTextureListener(renderer);
		textureView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
			@Override
			public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
				renderer.onSurfaceTextureSizeChanged(null, v.getWidth(), v.getHeight());
			}
		});
	}

	@OnClick(R.id.camera_capture_button)
	public void capture() {
		String mPath = genSaveFileName(getTitle().toString() + "_", ".png");
		File imageFile = new File(mPath);
		if (imageFile.exists()) imageFile.delete();

		// create bitmap screen capture
		Bitmap bitmap = textureView.getBitmap();
		OutputStream outputStream;

		try {
			outputStream = new FileOutputStream(imageFile);
			bitmap.compress(Bitmap.CompressFormat.PNG, 90, outputStream);
			outputStream.flush();
			outputStream.close();

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private String genSaveFileName(String prefix, String suffix) {
		Date date = new Date();
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_hhmmss");
		String timeString = dateFormat.format(date);
		String externalPath = Environment.getExternalStorageDirectory().toString();
		return externalPath + "/" + prefix + timeString + suffix;
	}

	@OnClick(R.id.camera_setting_button)
	public void openSetting(View view) {
		Intent intent = new Intent(CameraActivity.this, SettingActivity.class);
		startActivity(intent);
	}
}
