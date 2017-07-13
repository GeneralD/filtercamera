/*
 * Created by Yumenosuke Koukata on 6/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.settings;

import android.content.Context;
import android.support.annotation.IntRange;

/**
 * @author yumenosuke-k
 * @since 2017/06/13
 */
public class Settings extends FileSerializableBase {
	private static Settings INSTANCE;

	public String ip = "192.268.10.1";
	//	public int focus;
//	public boolean autoFocus = false;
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
	@IntRange(from = 100, to = 1000)
	public int imageWidth = 900;
	@IntRange(from = 1, to = 9)
	public int cameraGroup = 1;

	// camera zoom state
	public float zoomLevel = 1;
	public boolean autoRestoreZoom = false;

	public static Settings sharedSettings(Context context) {
		if (INSTANCE == null) INSTANCE = (Settings) newInstance(context, Settings.class, "settings.dat");
		return INSTANCE;
	}

	@Override
	void loadAfter() {
	}
}
