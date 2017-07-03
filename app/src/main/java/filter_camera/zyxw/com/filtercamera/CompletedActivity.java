/*
 * Created by Yumenosuke Koukata on 6/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnCheckedChanged;
import butterknife.OnClick;
import filter_camera.zyxw.com.filtercamera.application.ApplicationProcess;
import filter_camera.zyxw.com.filtercamera.application.Gender;
import filter_camera.zyxw.com.filtercamera.application.Generation;
import filter_camera.zyxw.com.filtercamera.application.Group;
import filter_camera.zyxw.com.filtercamera.settings.SettingActivity;
import filter_camera.zyxw.com.filtercamera.spectaculum.SpectaculumActivity;

public class CompletedActivity extends AppCompatActivity {

	private static final int PERMISSIONS_REQUEST_CAMERA = 0;

	@BindView(R.id.completed_ok_label)
	TextView completedOkLabel;
	@BindView(R.id.completed_next_shot_label)
	TextView completedNextShotLabel;

	@BindView(R.id.complete_gender_radio_group)
	RadioGroup completeGenderRadioGroup;
	@BindView(R.id.complete_male_radio_button)
	RadioButton completeMaleRadioButton;
	@BindView(R.id.complete_female_radio_button)
	RadioButton completeFemaleRadioButton;

	@BindView(R.id.complete_generation_radio_group)
	RadioGroup completeGenerationRadioGroup;
	@BindView(R.id.complete_adult_radio_button)
	RadioButton completeAdultRadioButton;
	@BindView(R.id.complete_child_radio_button)
	RadioButton completeChildRadioButton;

	@BindView(R.id.complete_group_radio_group)
	RadioGroup completeGroupRadioGroup;
	@BindView(R.id.complete_group1_radio_button)
	RadioButton completeGroup1RadioButton;
	@BindView(R.id.complete_group2_radio_button)
	RadioButton completeGroup2RadioButton;

	private ApplicationProcess applicationProcess;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_completed);
		ButterKnife.bind(this);

		completedOkLabel.setVisibility(View.INVISIBLE);

		// blinking animation
		Animation anim = new AlphaAnimation(1f, .2f);
		anim.setDuration(800);
		anim.setRepeatCount(Animation.INFINITE);
		anim.setRepeatMode(Animation.REVERSE);
		completedNextShotLabel.startAnimation(anim);

		applicationProcess = ApplicationProcess.sharedProcess();

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
			if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
				requestPermissions(new String[]{Manifest.permission.CAMERA}, PERMISSIONS_REQUEST_CAMERA);
		}

		if (BuildConfig.FLAVOR.equals("okasan")) {
//			completeGroupRadioGroup.setVisibility(View.GONE);
			completeGenderRadioGroup.setVisibility(View.GONE);
			completeGenerationRadioGroup.setVisibility(View.GONE);
		}
	}

	@Override
	public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults);
		switch (requestCode) {
			case PERMISSIONS_REQUEST_CAMERA:
				if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
						requestPermissions(new String[]{Manifest.permission.CAMERA}, PERMISSIONS_REQUEST_CAMERA);
					}
				}
				break;
		}
	}

	@Override
	protected void onResume() {
		super.onResume();

		// avoid enum 'None'
		if (applicationProcess.getGender() == Gender.None) applicationProcess.setGender(Gender.Man);
		if (applicationProcess.getGeneration() == Generation.None) applicationProcess.setGeneration(Generation.Adult);
		if (applicationProcess.getGroup() == Group.None) applicationProcess.setGroup(Group.Group1);

		// apply app-shared data to UI
		switch (applicationProcess.getGender()) {
			case Man:
				completeMaleRadioButton.setChecked(true);
				break;
			case Woman:
				completeFemaleRadioButton.setChecked(true);
				break;
		}
		switch (applicationProcess.getGeneration()) {
			case Adult:
				completeAdultRadioButton.setChecked(true);
				break;
			case Child:
				completeChildRadioButton.setChecked(true);
				break;
		}
		switch ((applicationProcess.getGroup())) {
			case Group1:
				completeGroup1RadioButton.setChecked(true);
				break;
			case Group2:
				completeGroup2RadioButton.setChecked(true);
				break;
		}
	}

	@Override
	protected void onNewIntent(Intent intent) {
		super.onNewIntent(intent);

		boolean isUploadingOk = intent.getBooleanExtra("is ok", false);
		completedOkLabel.setVisibility(isUploadingOk ? View.VISIBLE : View.INVISIBLE);
	}

	@OnClick(R.id.completed_setting_button)
	public void onCompletedSettingButtonClicked() {
		Intent intent = new Intent(this, SettingActivity.class);
		startActivity(intent);
	}

	@OnClick(R.id.next_shot_button)
	public void onNextShotButtonClicked() {
		Intent intent = new Intent(this, SpectaculumActivity.class);
		startActivity(intent);
	}

	@OnCheckedChanged(R.id.complete_male_radio_button)
	public void onMaleSelected(CompoundButton button, boolean checked) {
		if (!checked) return;
		applicationProcess.setGender(Gender.Man);
	}

	@OnCheckedChanged(R.id.complete_female_radio_button)
	public void onFemaleSelected(CompoundButton button, boolean checked) {
		if (!checked) return;
		applicationProcess.setGender(Gender.Woman);
	}

	@OnCheckedChanged(R.id.complete_adult_radio_button)
	public void onAdultSelected(CompoundButton button, boolean checked) {
		if (!checked) return;
		applicationProcess.setGeneration(Generation.Adult);
	}

	@OnCheckedChanged(R.id.complete_child_radio_button)
	public void onChildSelected(CompoundButton button, boolean checked) {
		if (!checked) return;
		applicationProcess.setGeneration(Generation.Child);
	}

	@OnCheckedChanged(R.id.complete_group1_radio_button)
	public void onGroup1Selected(CompoundButton button, boolean checked) {
		if (!checked) return;
		applicationProcess.setGroup(Group.Group1);
	}

	@OnCheckedChanged(R.id.complete_group2_radio_button)
	public void onGroup2Selected(CompoundButton button, boolean checked) {
		if (!checked) return;
		applicationProcess.setGroup(Group.Group2);
	}
}
