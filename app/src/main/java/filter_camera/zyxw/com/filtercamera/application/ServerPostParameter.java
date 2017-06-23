/*
 * Created by Yumenosuke Koukata on 6/23/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.application;

/**
 * @author yumenosuke-k
 * @since 2017/06/20
 */

public interface ServerPostParameter<ValueType> {

	ValueType postValue();

	String postKey();
}

