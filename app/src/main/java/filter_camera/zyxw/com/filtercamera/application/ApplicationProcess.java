/*
 * Created by Yumenosuke Koukata on 6/23/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.application;

import android.graphics.Bitmap;

/**
 * The type Application process.
 *
 * @author yumenosuke -k
 * @since 2017 /06/22
 */
public class ApplicationProcess {
	private static ApplicationProcess INSTANCE;

	/**
	 * Shared process application process.
	 *
	 * @return the application process
	 */
	public static ApplicationProcess sharedProcess() {
		if (INSTANCE == null) INSTANCE = new ApplicationProcess();
		return INSTANCE;
	}

	private ApplicationProcess() {
	}

	private Gender gender = Gender.None;

	private Generation generation = Generation.None;

	private Group group = Group.None;

	private Bitmap photo;

	/**
	 * Gets gender.
	 *
	 * @return the gender
	 */
	public Gender getGender() {
		return gender;
	}

	/**
	 * Sets gender.
	 *
	 * @param gender the gender
	 */
	public void setGender(Gender gender) {
		this.gender = gender;
	}

	/**
	 * Gets generation.
	 *
	 * @return the generation
	 */
	public Generation getGeneration() {
		return generation;
	}

	/**
	 * Sets generation.
	 *
	 * @param generation the generation
	 */
	public void setGeneration(Generation generation) {
		this.generation = generation;
	}

	/**
	 * Gets group.
	 *
	 * @return the group
	 */
	public Group getGroup() {
		return group;
	}

	/**
	 * Sets group.
	 *
	 * @param group the group
	 */
	public void setGroup(Group group) {
		this.group = group;
	}

	/**
	 * Gets photo.
	 *
	 * @return the photo
	 */
	public Bitmap getPhoto() {
		return photo;
	}

	/**
	 * Sets photo.
	 *
	 * @param photo the photo
	 */
	public void setPhoto(Bitmap photo) {
		if (this.photo != photo) releasePhoto();
		this.photo = photo;
	}

	/**
	 * Release photo.
	 */
	public void releasePhoto() {
		if (photo != null && !photo.isRecycled()) photo.recycle();
	}
}
