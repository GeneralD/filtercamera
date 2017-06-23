/*
 * Created by Yumenosuke Koukata on 6/23/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.application;

import android.content.res.Resources;
import android.support.annotation.StringRes;

import filter_camera.zyxw.com.filtercamera.R;

public enum Gender implements ServerPostParameter<Integer> {
	None,
	Man,
	Woman;

	@Override
	public Integer postValue() {
		switch (this) {
			case None:
				return 0;
			case Man:
				return 1;
			case Woman:
				return 2;
		}
		return -1;
	}

	@Override
	public String postKey() {
		return getString(R.string.key_string_gender);
	}

	private String getString(@StringRes int res) {
		return Resources.getSystem().getString(res);
	}
}
