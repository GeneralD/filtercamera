/*
 * Created by Yumenosuke Koukata on 6/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.settings;

import android.content.Context;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public abstract class FileSerializableBase implements Serializable {
	private static final long serialVersionUID = 1L;

	public int savedCount = 0;
	transient String fileName;

	public static final FileSerializableBase newInstance(Context context, Class clazz, String filename) {
		FileSerializableBase instance = null;

		FileInputStream fis = null;
		ObjectInputStream ois = null;
		try {
			fis = context.openFileInput(filename);
			ois = new ObjectInputStream(fis);
			instance = (FileSerializableBase) ois.readObject();
		} catch (Exception ex) {
		} finally {
			try {
				if (ois != null) ois.close();
				if (fis != null) fis.close();
			} catch (IOException ex) {
				ex.printStackTrace();
			}
		}

		if (instance == null) {
			try {
				instance = (FileSerializableBase) clazz.newInstance();
			} catch (InstantiationException e) {
				e.printStackTrace();
				return null;
			} catch (IllegalAccessException e) {
				e.printStackTrace();
				return null;
			}
		}
		instance.fileName = filename;

		instance.loadAfter();

		return instance;
	}

	public final boolean save(Context context) {
		savedCount++;
		FileOutputStream fos = null;
		ObjectOutputStream oos = null;
		try {
			fos = context.openFileOutput(fileName, Context.MODE_PRIVATE);
			oos = new ObjectOutputStream(fos);
			oos.writeObject(this);
		} catch (Exception ex) {
			ex.printStackTrace();
			return false;
		} finally {
			try {
				if (oos != null) oos.close();
				if (fos != null) fos.close();
			} catch (IOException ex) {
				ex.printStackTrace();
				return false;
			}
		}
		return true;
	}

	public final void delete(Context context) {
		context.deleteFile(fileName);
	}

	abstract void loadAfter();
}
