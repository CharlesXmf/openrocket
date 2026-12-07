package info.openrocket.core.rocketcomponent;

import info.openrocket.core.util.BaseTestCase;
import info.openrocket.core.util.MathUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

public class MassObjectTest extends BaseTestCase {
        @Test
        public void testAutoRadius() {
                MassObject sc = new ShockCord();
                MassObject mc = new MassComponent();
                MassObject pc = new Parachute();
                MassObject st = new Streamer();
                MassObject[] massObjects = { sc, mc, pc, st };

                for (MassObject mo : massObjects) {
                        // Test no auto
                        mo.setRadiusAutomatic(false);
                        mo.setRadius(0.1);
                        mo.setLength(0.1);
                        Assertions.assertEquals(0.1, mo.getRadius(), MathUtil.EPSILON,
                                String.format(" No auto %s incorrect radius", mo.getClass().getName()));
                        Assertions.assertEquals(0.1, mo.getLength(), MathUtil.EPSILON,
                                String.format(" No auto %s incorrect length", mo.getClass().getName()));
                        Assertions.assertEquals(0.05, mo.getComponentCG().getX(), MathUtil.EPSILON,
                                String.format(" No auto %s incorrect CG", mo.getClass().getName()));

                        mo.setLength(0.1);
                        Assertions.assertEquals(0.1, mo.getLength(), MathUtil.EPSILON,
                                String.format(" No auto 2 %s incorrect length", mo.getClass().getName()));
                        Assertions.assertEquals(0.05, mo.getComponentCG().getX(), MathUtil.EPSILON,
                                String.format(" No auto %s incorrect CG", mo.getClass().getName()));

                        // Test auto
                        BodyTube parent = new BodyTube();
                        parent.setOuterRadius(0.05);
                        parent.setInnerRadius(0.05);
                        parent.addChild(mo);
                        mo.setRadiusAutomatic(true);
                        Assertions.assertEquals(0.05, mo.getRadius(), MathUtil.EPSILON,
                                String.format(" Auto 1 %s incorrect radius", mo.getClass().getName()));
                        Assertions.assertEquals(0.4, mo.getLength(), MathUtil.EPSILON,
                                String.format(" Auto 1 %s incorrect length", mo.getClass().getName()));
                        Assertions.assertEquals(0.2, mo.getComponentCG().getX(), MathUtil.EPSILON,
                                String.format(" Auto 1 %s incorrect CG", mo.getClass().getName()));

                        parent.setOuterRadius(0.1);
                        parent.setInnerRadius(0.1);
                        Assertions.assertEquals(0.1, mo.getRadius(), MathUtil.EPSILON,
                                String.format(" Auto 2 %s incorrect radius", mo.getClass().getName()));
                        Assertions.assertEquals(0.1, mo.getLength(), MathUtil.EPSILON,
                                String.format(" Auto 2 %s incorrect length", mo.getClass().getName()));
                        Assertions.assertEquals(0.05, mo.getComponentCG().getX(), MathUtil.EPSILON,
                                String.format(" Auto 2 %s incorrect CG", mo.getClass().getName()));

                        parent.setOuterRadius(0.075);
                        parent.setInnerRadius(0.075);
                        mo.setLength(0.075);
                        Assertions.assertEquals(0.075, mo.getRadius(), MathUtil.EPSILON,
                                String.format(" Auto 3 %s incorrect radius", mo.getClass().getName()));
                        Assertions.assertEquals(0.075, mo.getLength(), MathUtil.EPSILON,
                                String.format(" Auto 3 %s incorrect length", mo.getClass().getName()));
                        Assertions.assertEquals(0.0375, mo.getComponentCG().getX(), MathUtil.EPSILON,
                                String.format(" Auto 3 %s incorrect CG", mo.getClass().getName()));

                        mo.setLength(0.05);
                        Assertions.assertEquals(0.075, mo.getRadius(), MathUtil.EPSILON,
                                String.format(" Auto 4 %s incorrect radius", mo.getClass().getName()));
                        Assertions.assertEquals(0.05, mo.getLength(), 0.001,
                                String.format(" Auto 4 %s incorrect length", mo.getClass().getName()));
                        Assertions.assertEquals(0.025, mo.getComponentCG().getX(), MathUtil.EPSILON,
                                String.format(" Auto 4 %s incorrect CG", mo.getClass().getName()));
                }
        }

        // Issue #3399: getLength() with automatic radius must not depend on getRadius() first.
        @Test
        public void testAutoPackedLengthIndependentOfGetterOrder() {
                MassObject[] massObjects = { new ShockCord(), new MassComponent(), new Parachute(), new Streamer() };

                for (MassObject mo : massObjects) {
                        attachToBodyTube(mo);
                        mo.setLength(0.06);
                        mo.setRadiusAutomatic(true);

                        double lengthBeforeRadius = mo.getLength();
                        double radius = mo.getRadius();
                        double lengthAfterRadius = mo.getLength();

                        Assertions.assertEquals(0.048, radius, MathUtil.EPSILON,
                                String.format(" Auto radius %s incorrect", mo.getClass().getName()));
                        Assertions.assertEquals(lengthAfterRadius, lengthBeforeRadius, MathUtil.EPSILON,
                                String.format(" Auto packed length %s depended on getter order",
                                        mo.getClass().getName()));
                        Assertions.assertEquals(0.004069010416666667, lengthBeforeRadius, MathUtil.EPSILON,
                                String.format(" Auto packed length %s incorrect before getRadius()",
                                        mo.getClass().getName()));
                }
        }

        private static void attachToBodyTube(MassObject mo) {
                BodyTube parent = new BodyTube(0.4, 0.05, 0.002);
                parent.addChild(mo);
        }
}
