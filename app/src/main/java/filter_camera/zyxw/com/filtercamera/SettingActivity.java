/*
 * Created by Yumenosuke Koukata on 5/24/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera;

import android.content.Context;
import android.os.Bundle;
import android.support.annotation.IntRange;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

/**
 * @author yumenosuke-k
 * @since 2017/05/24
 */
public class SettingActivity extends AppCompatActivity {
	@BindView(R.id.settings_ip_edit_text)
	EditText ipEditText;
	@BindView(R.id.settings_focus_checkbox)
	CheckBox focusCheckbox;
	@BindView(R.id.settings_focus_seekber)
	SeekBar focusSeekber;
	@BindView(R.id.settings_exposure_checkbox)
	CheckBox exposureCheckbox;
	@BindView(R.id.settings_exposure_seekbar)
	SeekBar exposureSeekbar;
	@BindView(R.id.settings_color_checkbox)
	CheckBox colorCheckbox;
	@BindView(R.id.settings_red_seekbar)
	SeekBar redSeekbar;
	@BindView(R.id.settings_green_seekbar)
	SeekBar greenSeekbar;
	@BindView(R.id.settings_blue_seekbar)
	SeekBar blueSeekbar;

	@Override
	protected void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_settings);
		ButterKnife.bind(this);

		Settings settings = Settings.sharedSettings(this);
		ipEditText.setText(settings.ip, TextView.BufferType.EDITABLE);
		focusCheckbox.setChecked(settings.autoFocus);
		focusSeekber.setProgress(settings.focus);
		exposureCheckbox.setChecked(settings.autoExpose);
		exposureSeekbar.setProgress(settings.expose);
		colorCheckbox.setChecked(settings.autoColor);
		redSeekbar.setProgress(settings.red);
		greenSeekbar.setProgress(settings.green);
		blueSeekbar.setProgress(settings.blue);
	}

	@OnClick(R.id.settings_check_button)
	public void checkIP(View view) {
	}

	@OnClick(R.id.settings_ok_button)
	public void close(View view) {
		Settings settings = Settings.sharedSettings(this);
		settings.ip = ipEditText.getText().toString();
		settings.focus = focusSeekber.getProgress();
		settings.autoFocus = focusCheckbox.isChecked();
		settings.expose = exposureSeekbar.getProgress();
		settings.autoExpose = exposureCheckbox.isChecked();
		settings.red = redSeekbar.getProgress();
		settings.green = greenSeekbar.getProgress();
		settings.blue = blueSeekbar.getProgress();
		settings.autoColor = colorCheckbox.isChecked();
		settings.save(this);

		finish();
	}

	public static class Settings extends FileSerializableBase {
		private static Settings INSTANCE;

		public String ip = "192.268.10.1";
		public int focus;
		public boolean autoFocus = false;
		@IntRange(from = 0, to = 100)
		public int expose = 50;
		public boolean autoExpose = false;
		@IntRange(from = 0, to = 255)
		public int red = 255;
		@IntRange(from = 0, to = 255)
		public int green = 255;
		@IntRange(from = 0, to = 255)
		public int blue = 255;
		@IntRange(from = 0, to = 255)
		public int alpha = 255;
		public boolean autoColor = false;

		public static Settings sharedSettings(Context context) {
			if (INSTANCE == null) INSTANCE = (Settings) newInstance(context, Settings.class, "settings.dat");
			return INSTANCE;
		}

		@Override
		void loadAfter() {
		}
	}
}
