/*-
 * #%L
 * TrackMate: your buddy for everyday tracking.
 * %%
 * Copyright (C) 2021 - 2025 TrackMate developers.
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

import java.util.ArrayList;
import java.util.List;

import fiji.plugin.trackmate.Spot;
import fiji.plugin.trackmate.detection.DetectionUtils;
import fiji.plugin.trackmate.detection.LabelImageDetector;
import fiji.plugin.trackmate.detection.SpotDetector;
import fiji.plugin.trackmate.util.TMUtils;
import ij.ImagePlus;
import ij.ImageStack;
import ij.plugin.Duplicator;
import inra.ijpb.binary.BinaryImages;
import inra.ijpb.label.LabelImages;
import inra.ijpb.morphology.MinimaAndMaxima3D;
import inra.ijpb.watershed.Watershed;
import net.imagej.ImgPlus;
import net.imglib2.Interval;
import net.imglib2.img.Img;
import net.imglib2.img.display.imagej.ImageJFunctions;
import net.imglib2.type.NativeType;
import net.imglib2.type.numeric.RealType;

public class MorphoLibJDetector< T extends RealType< T > & NativeType< T > > implements SpotDetector< T >
{
	private final static String BASE_ERROR_MESSAGE = "MorphoLibJDetector: ";

	private final ImgPlus< T > img;

	protected final Interval interval;

	private final MorphoLibJConfig config;

	protected List< Spot > spots = new ArrayList<>();

	protected String errorMessage;

	protected long processingTime;

	public MorphoLibJDetector(
			final ImgPlus< T > img,
			final Interval interval,
			final MorphoLibJConfig config )
	{
		this.img = img;
		this.config = config;
		this.interval = DetectionUtils.squeeze( interval );
	}

	@Override
	public boolean checkInput()
	{
		if ( null == img )
		{
			errorMessage = BASE_ERROR_MESSAGE + "Image is null.";
			return false;
		}
		return true;
	}

	@Override
	public boolean process()
	{
		final boolean dams = false; // Do we care about dams?
		final long start = System.currentTimeMillis();

		/*
		 * We have to duplicate the image because MorphoLibJ does not like
		 * virtual stacks.
		 */
		final ImagePlus tmp = ImageJFunctions.wrap( img, "tmpwrapped" );
		final ImagePlus tp = new Duplicator().run( tmp );

		final int conn = config.connectivity().getValue().getConnectivity();
		final double tolerance = config.tolerance().getValue();

		final ImageStack regionalMinima = MinimaAndMaxima3D.extendedMinima( tp.getImageStack(), tolerance, conn );
		final ImageStack imposedMinima = MinimaAndMaxima3D.imposeMinima( tp.getImageStack(), regionalMinima, conn );
		final ImageStack labeledMinima = BinaryImages.componentsLabeling( regionalMinima, conn, 32 );
		final ImageStack resultStack = Watershed.computeWatershed( imposedMinima, labeledMinima, conn, dams );

		if ( config.removeLargeObject().getValue() )
			LabelImages.removeLargestLabel( resultStack );

		final ImagePlus resultImage = new ImagePlus( "watershed", resultStack );
		final Img< T > labelImage = ImageJFunctions.wrap( resultImage );
		final double[] calibration = TMUtils.getSpatialCalibration( img );

		final boolean simplify = config.simplifyContour().getValue();
		final double smoothingScale = config.smoothingScale().getValue();
		final LabelImageDetector< T > lbldetector = new LabelImageDetector<>(
				labelImage,
				interval,
				calibration,
				simplify,
				smoothingScale );
		if ( !lbldetector.checkInput() || !lbldetector.process() )
		{
			errorMessage = BASE_ERROR_MESSAGE + lbldetector.getErrorMessage();
			return false;
		}
		spots = lbldetector.getResult();

		final long end = System.currentTimeMillis();
		this.processingTime = end - start;
		return true;
	}

	@Override
	public List< Spot > getResult()
	{
		return spots;
	}

	@Override
	public String getErrorMessage()
	{
		return errorMessage;
	}

	@Override
	public long getProcessingTime()
	{
		return processingTime;
	}
}
