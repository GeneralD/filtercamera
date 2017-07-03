/*
 * Created by Yumenosuke Koukata on 7/3/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.application;

/**
 * @author yumenosuke-k
 * @since 2017/07/03
 */

public enum Group implements ServerPostParameter<Integer> {
	None, Group1, Group2;

	@Override
	public Integer postValue() {
		switch (this) {
			case None:
				return 0;
			case Group1:
				return 1;
			case Group2:
				return 2;
		}
		return -1;
	}

	@Override
	public String postKey() {
		return "cameraGroup";
	}
}
