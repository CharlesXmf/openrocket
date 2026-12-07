package info.openrocket.core.file.openrocket.savers;

import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import info.openrocket.core.rocketcomponent.BodyTube;
import info.openrocket.core.rocketcomponent.MassComponent;
import info.openrocket.core.rocketcomponent.MassObject;
import info.openrocket.core.rocketcomponent.Parachute;
import info.openrocket.core.rocketcomponent.ShockCord;
import info.openrocket.core.rocketcomponent.Streamer;
import info.openrocket.core.util.BaseTestCase;

/**
 * MassObjectSaver writes packed length before packed radius. Saving the same
 * automatic-radius mass object must not depend on whether getRadius() was
 * called first. See issue #3399.
 */
public class MassObjectSaverTest extends BaseTestCase {

	@Test
	public void packedLengthIsStableRegardlessOfGetterOrder() {
		assertPackedLengthStable(new MassComponent(), new MassComponent(), MassComponentSaver::getElements);
		assertPackedLengthStable(new ShockCord(), new ShockCord(), ShockCordSaver::getElements);
		assertPackedLengthStable(new Parachute(), new Parachute(), ParachuteSaver::getElements);
		assertPackedLengthStable(new Streamer(), new Streamer(), StreamerSaver::getElements);
	}

	private static void assertPackedLengthStable(MassObject withoutPriorRadius, MassObject afterRadius,
			Function<MassObject, List<String>> saver) {
		prepareAutomaticRadius(withoutPriorRadius);
		prepareAutomaticRadius(afterRadius);

		String packedLengthWithoutPriorRadius = packedLength(saver.apply(withoutPriorRadius));

		afterRadius.getRadius();
		String packedLengthAfterRadius = packedLength(saver.apply(afterRadius));

		Assertions.assertEquals(packedLengthAfterRadius, packedLengthWithoutPriorRadius,
				withoutPriorRadius.getClass().getSimpleName() + " packedlength depended on getter order");
		Assertions.assertEquals("<packedlength>0.004069010416666667</packedlength>",
				packedLengthWithoutPriorRadius,
				withoutPriorRadius.getClass().getSimpleName() + " packedlength was not the auto packed length");
	}

	private static void prepareAutomaticRadius(MassObject massObject) {
		BodyTube parent = new BodyTube(0.4, 0.05, 0.002);
		parent.addChild(massObject);
		massObject.setLength(0.06);
		massObject.setRadiusAutomatic(true);
	}

	private static String packedLength(List<String> elements) {
		for (String element : elements) {
			if (element.startsWith("<packedlength>")) {
				return element;
			}
		}
		throw new AssertionError("Saver output did not contain packedlength: " + elements);
	}
}
