/*
 * Created by Yumenosuke Koukata on 6/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;

import butterknife.ButterKnife;
import butterknife.OnClick;
import filter_camera.zyxw.com.filtercamera.settings.SettingActivity;

public class CompletedActivity extends AppCompatActivity {

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_completed);
		ButterKnife.bind(this);
	}

	@OnClick(R.id.completed_setting_button)
	public void onCompletedSettingButtonClicked() {
		Intent intent = new Intent(this, SettingActivity.class);
		startActivity(intent);
	}

	@OnClick(R.id.next_shot_button)
	public void onNextShotButtonClicked() {
	}
}
