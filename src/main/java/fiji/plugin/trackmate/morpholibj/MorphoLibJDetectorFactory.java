/*-
 * #%L
 * TrackMate: your buddy for everyday tracking.
 * %%
 * Copyright (C) 2021 - 2023 TrackMate developers.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/gpl-3.0.html>.
 * #L%
 */
package fiji.plugin.trackmate.morpholibj;

import java.util.Map;

import org.scijava.plugin.Plugin;
import org.scijava.ui.config.visitors.Maps;

import fiji.plugin.trackmate.detection.SpotDetector;
import fiji.plugin.trackmate.detection.SpotDetectorConfigFactory;
import fiji.plugin.trackmate.detection.SpotDetectorFactory;
import fiji.plugin.trackmate.util.TMUtils;
import ij.ImagePlus;
import net.imagej.ImgPlus;
import net.imglib2.Interval;
import net.imglib2.type.NativeType;
import net.imglib2.type.numeric.RealType;

@Plugin( type = SpotDetectorFactory.class )
public class MorphoLibJDetectorFactory< T extends RealType< T > & NativeType< T > > implements SpotDetectorConfigFactory< T, MorphoLibJConfig >, SpotDetectorFactory< T >
{

	/*
	 * CONSTANTS
	 */

	/**
	 * The key to the parameter that stores the tolerance value to use in
	 * morphological segmentation. Accepted values are doubles.
	 */
	public static final String KEY_TOLERANCE = "TOLERANCE";

	public static final Double DEFAULT_TOLERANCE = Double.valueOf( 30. );

	/**
	 * The key to the parameter that stores the connectivity to use in
	 * morphological segmentation. Accepted values are integers, 6 (for straight
	 * connectivity) or 26 (for diagonal connectivity).
	 */
	public static final String KEY_CONNECTIVITY = "CONNECTIVITY";

	public static final Connectivity DEFAULT_CONNECTIVITY = Connectivity.DIAGONAL;

	/**
	 * The key to the parameter that determines whether the largest object found
	 * by the morphological segmentation will be removed. This is particularly
	 * useful when the input image contains a large background which
	 * segmentation is not useful.
	 */
	public static final String KEY_REMOVE_LARGEST_OBJECT = "REMOVE_LARGEST_OBJECT";

	public static final Boolean DEFAULT_REMOVE_LARGEST_OBJECT = Boolean.FALSE;

	/** A string key identifying this factory. */
	public static final String DETECTOR_KEY = "MORPHOLIBJ_DETECTOR";

	/** The pretty name of the target detector. */
	public static final String NAME = "MorphoLibJ detector";

	/** An html information text. */
	public static final String INFO_TEXT = "<html>"
			+ "This detector relies on the 'Morphological segmentation' plugin in the MorphoLibJ library "
			+ "to detect objects. For it to work, you must have the 'IJPB-plugins' update site activated "
			+ "in Fiji. "
			+ "<p>"
			+ "It segment objects that are delineated by their contour, such as cells stained "
			+ "for their membrane. "
			+ "It works for 2D and 3D images."
			+ "<p>"
			+ "If you use this detector for your work, please "
			+ "also cite the MorphoLibJ paper: <a href=\"https://doi.org/10.1093/bioinformatics/btw413\">Legland, D.; Arganda-Carreras, I. & Andrey, P. (2016), "
			+ "'MorphoLibJ: integrated library and plugins for mathematical morphology with ImageJ', "
			+ "Bioinformatics (Oxford Univ Press) 32(22): 3532-3534.</a> "
			+ "<p>"
			+ "Documentation for this module "
			+ "<a href=\"https://imagej.net/plugins/trackmate/trackmate-morpholibj\">on the ImageJ Wiki</a>."
			+ "<p>"
			+ "</html>";

	/*
	 * METHODS
	 */

	@Override
	public MorphoLibJConfig createConfig( final ImagePlus imp )
	{
		if ( imp == null )
			return new MorphoLibJConfig( 3, "pixel" );

		final int nChannels = imp.getNChannels();
		final String units = imp.getCalibration().getUnit();
		return new MorphoLibJConfig( nChannels, units );
	}

	@Override
	public SpotDetector< T > getDetector( final ImgPlus< T > img, final Map< String, Object > settings, final Interval interval, final int frame )
	{
		final MorphoLibJConfig config = createConfig( img );
		Maps.fromMap( settings, config );

		final int channel = config.targetChannel().getValue() - 1;
		final ImgPlus< T > input = TMUtils.hyperSlice( img, channel, frame );

		return new MorphoLibJDetector<>( input, interval, config );
	}

	@Override
	public String getKey()
	{
		return DETECTOR_KEY;
	}

	@Override
	public boolean has2Dsegmentation()
	{
		return true;
	}

	@Override
	public boolean has3Dsegmentation()
	{
		return true;
	}
}
