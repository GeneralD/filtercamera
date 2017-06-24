/*
 * Created by Yumenosuke Koukata on 6/23/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.application;

/**
 * @author yumenosuke-k
 * @since 2017/06/20
 */

public enum Generation implements ServerPostParameter<Integer> {
	None,
	Adult,
	Child;

	@Override
	public Integer postValue() {
		switch (this) {
			case None:
				return 0;
			case Adult:
				return 1;
			case Child:
				return 2;
		}
		return -1;
	}

	@Override
	public String postKey() {
		return "face";
	}
}
