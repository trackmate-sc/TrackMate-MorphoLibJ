package fiji.plugin.trackmate.morpholibj;

import javax.swing.ImageIcon;

import org.scijava.ui.config.Parameters.BooleanParam;
import org.scijava.ui.config.Parameters.DoubleParam;
import org.scijava.ui.config.Parameters.EnumParam;
import org.scijava.ui.config.Parameters.IntParam;

import fiji.plugin.trackmate.util.config.TrackMateConfigurator;

public class MorphoLibJConfig extends TrackMateConfigurator
{

	private final DoubleParam tolerance;

	private final IntParam targetChannel;

	private final EnumParam< Connectivity > connectivity;

	private final BooleanParam removeLargeObject;

	private final BooleanParam simplifyContour;

	private final DoubleParam smoothingScale;

	protected MorphoLibJConfig( final int nChannels, final String units )
	{
		super( MorphoLibJDetectorFactory.NAME, MorphoLibJDetectorFactory.INFO_TEXT );

		this.targetChannel = addTargetChannel( nChannels );

		this.tolerance = addDoubleParameter()
				.key( MorphoLibJDetectorFactory.KEY_TOLERANCE )
				.name( "Tolerance" )
				.help( "This is the dynamic of intensity for the search of regional minima "
						+ "(in the extended-minima transform, which is the regional minima of "
						+ "the H-minima transform, value of h). Increasing the tolerance value "
						+ "reduces the number of segments in the final result, while decreasing "
						+ "its value produces more object splits. Note: since the tolerance is "
						+ "an intensity parameter, it is sensitive to the input image type. A "
						+ "tolerance value of 10 is a good starting point for 8-bit images "
						+ "(with 0-255 intensity range) but it should be drastically increased "
						+ "when using image types with larger intensity ranges. For example to "
						+ "~2000 when working on a 16-bit image (intensity values between 0 "
						+ "and 65535)." )
				.min( 0. )
				.defaultValue( MorphoLibJDetectorFactory.DEFAULT_TOLERANCE )
				.get();

		this.connectivity = addEnumParameter( Connectivity.class )
				.key( MorphoLibJDetectorFactory.KEY_CONNECTIVITY )
				.name( "Connectivity" )
				.help( "Specifies the desired pixel connectivity. Diagonal specifies the 8-connectivity "
						+ "(in 2D) and Straight specifies the 4-connectivity. This parameter has a "
						+ "limited impact for large objects. Selecting non-diagonal connectivity "
						+ "(4 or 6) usually provides more rounded objects." )
				.defaultValue( MorphoLibJDetectorFactory.DEFAULT_CONNECTIVITY )
				.get();

		this.removeLargeObject = addBooleanParameter()
				.key( MorphoLibJDetectorFactory.KEY_REMOVE_LARGEST_OBJECT )
				.name( "Remove largest object" )
				.help( "If true, the largest object found by the morphological segmentation will be removed. "
						+ "This is particularly useful when the input image contains a large background." )
				.defaultValue( MorphoLibJDetectorFactory.DEFAULT_REMOVE_LARGEST_OBJECT )
				.get();

		this.simplifyContour = addSimplifyContour();
		this.smoothingScale = addSmoothContour( units );

		addIcon( new ImageIcon( MorphoLibJConfig.class.getResource( "/images/TrackMateMorphoLibJ-logo-64px.png" ) ).getImage() );
		addIcon( new ImageIcon( MorphoLibJConfig.class.getResource( "/images/TrackMateMorphoLibJ-logo-100px.png" ) ).getImage() );
		addIcon( new ImageIcon( MorphoLibJConfig.class.getResource( "/images/TrackMateMorphoLibJ-logo.png" ) ).getImage() );
	}

	public EnumParam< Connectivity > connectivity()
	{
		return connectivity;
	}

	public DoubleParam tolerance()
	{
		return tolerance;
	}

	public IntParam targetChannel()
	{
		return targetChannel;
	}

	public BooleanParam removeLargeObject()
	{
		return removeLargeObject;
	}

	public BooleanParam simplifyContour()
	{
		return simplifyContour;
	}

	public DoubleParam smoothingScale()
	{
		return smoothingScale;
	}
}
