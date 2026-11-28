package mn.edu.must.sqat;

// B2 (эцсийн): B1 + зааг утгын тестүүд.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ================= letterGrade =================

    @Test
    void letterGrade_exactValuesForAllRanges() {
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    @Test
    void letterGrade_boundary_A() {
        assertEquals("A", calc.letterGrade(100));
        assertEquals("A", calc.letterGrade(90));
        assertEquals("B", calc.letterGrade(89.99));
    }

    @Test
    void letterGrade_boundary_B() {
        assertEquals("B", calc.letterGrade(80));
        assertEquals("C", calc.letterGrade(79.99));
    }

    @Test
    void letterGrade_boundary_C() {
        assertEquals("C", calc.letterGrade(70));
        assertEquals("D", calc.letterGrade(69.99));
    }

    @Test
    void letterGrade_boundary_D() {
        assertEquals("D", calc.letterGrade(60));
        assertEquals("F", calc.letterGrade(59.99));
    }

    @Test
    void letterGrade_boundary_zero() {
        assertEquals("F", calc.letterGrade(0));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-0.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(100.01));
    }

    // ================= gpa =================

    @Test
    void gpa_eachLetterGrade() {
        assertEquals(4.0, calc.gpa(new double[]{95}), 1e-9);
        assertEquals(3.0, calc.gpa(new double[]{85}), 1e-9);
        assertEquals(2.0, calc.gpa(new double[]{75}), 1e-9);
        assertEquals(1.0, calc.gpa(new double[]{65}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{30}), 1e-9);
    }

    @Test
    void gpa_exactValues() {
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), 1e-9);
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{40}), 1e-9);
    }

    @Test
    void gpa_averageDividesByCount() {
        assertEquals(3.0, calc.gpa(new double[]{95, 85, 75}), 1e-9);
        assertEquals(2.0, calc.gpa(new double[]{100, 89.99, 79.99, 69.99, 59.99}), 1e-9);
    }

    @Test
    void gpa_boundaryScoresMapToCorrectPoints() {
        assertEquals(4.0, calc.gpa(new double[]{90}), 1e-9);
        assertEquals(3.0, calc.gpa(new double[]{80}), 1e-9);
        assertEquals(2.0, calc.gpa(new double[]{70}), 1e-9);
        assertEquals(1.0, calc.gpa(new double[]{60}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{0}), 1e-9);
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{90, 101}));
    }

    // ================= scholarship =================

    @Test
    void scholarship_exactValues() {
        assertEquals(100, calc.scholarship(3.9, 16, false));
        assertEquals(70, calc.scholarship(3.5, 13, false));
        assertEquals(50, calc.scholarship(3.1, 5, false));
        assertEquals(0, calc.scholarship(2.0, 1, false));
        assertEquals(0, calc.scholarship(4.0, 20, true));
    }

    @Test
    void scholarship_boundary_100() {
        assertEquals(100, calc.scholarship(3.8, 15, false));
        assertEquals(70, calc.scholarship(3.79, 15, false));
        assertEquals(70, calc.scholarship(3.8, 14, false));
    }

    @Test
    void scholarship_boundary_70() {
        assertEquals(70, calc.scholarship(3.4, 12, false));
        assertEquals(50, calc.scholarship(3.39, 12, false));
        assertEquals(50, calc.scholarship(3.4, 11, false));
    }

    @Test
    void scholarship_boundary_50() {
        assertEquals(50, calc.scholarship(3.0, 0, false));
        assertEquals(0, calc.scholarship(2.99, 20, false));
    }

    @Test
    void scholarship_violationAlwaysZero() {
        assertEquals(0, calc.scholarship(3.8, 15, true));
        assertEquals(0, calc.scholarship(3.4, 12, true));
        assertEquals(0, calc.scholarship(3.0, 5, true));
    }

    @Test
    void scholarship_inputLimits_valid() {
        assertEquals(0, calc.scholarship(0, 0, false));
        assertEquals(50, calc.scholarship(4.0, 0, false));
        assertEquals(100, calc.scholarship(4.0, 15, false));
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.01, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(-0.01, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, true));
    }
}
