/*
 * Created by Yumenosuke Koukata on 6/9/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera;

import android.opengl.GLES20;

import net.protyposis.android.spectaculum.gles.GLUtils;
import net.protyposis.android.spectaculum.gles.TextureShaderProgram;

/**
 * @author yumenosuke-k
 * @since 2017/06/09
 */

class CustomFilterShaderProgram extends TextureShaderProgram {

	protected int mColorHandle;

	public CustomFilterShaderProgram() {
		super("fs_custom.glsl");

		mColorHandle = GLES20.glGetUniformLocation(mProgramHandle, "color");
		GLUtils.checkError("glGetUniformLocation color");
	}

	public void setColor(float r, float g, float b, float a) {
		use();
		GLES20.glUniform4f(mColorHandle, r, g, b, a);
	}
}
