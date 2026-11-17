package org.howard.edu.lsp.assignment6;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Assignment 6: JUnit 5 tests for IntegerSet.
 *
 * Complete every TODO. Do not remove, rename, or disable test methods.
 * Each test must contain meaningful assertions and run independently.
 */
public class IntegerSetTest {

    // ===== clear() =====

    /**
     * Create a populated set; call clear(); assert that it is empty and its length is zero.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testClearClearsPopulatedSet() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.length(), "precondition: set starts with three elements");

        // Act
        set.clear();

        // Assert
        assertTrue(set.isEmpty());
        assertEquals(0, set.length());
        assertEquals("[]", set.toString());
        assertFalse(set.contains(1));
        assertFalse(set.contains(2));
        assertFalse(set.contains(3));
    }

    /**
     * Clear an already empty set; verify it remains empty.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testClearClearsEmptySet() {
        // Arrange
        IntegerSet set = new IntegerSet();

        // Act
        set.clear();

        // Assert
        assertTrue(set.isEmpty());
        assertEquals(0, set.length());
        assertEquals("[]", set.toString());
    }

    // ===== length() =====

    /**
     * Add repeated and unique integers; assert the number of distinct elements.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testLengthCountsUniqueElements() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(5);
        set.add(-2);
        set.add(5);
        set.add(0);
        set.add(-2);
        set.add(7);
        set.add(5);

        // Act
        int length = set.length();

        // Assert: 7 adds, but only 5, -2, 0, 7 are distinct
        assertEquals(4, length);
    }

    /**
     * Verify a new empty set has length zero.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testLengthEmptySetLength() {
        // Arrange
        IntegerSet set = new IntegerSet();

        // Act
        int length = set.length();

        // Assert
        assertEquals(0, length);
    }

    // ===== equals() =====

    /**
     * Construct sets with identical elements in different insertion orders; assert equality.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testEqualsIgnoresInsertionOrder() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        a.add(3);
        IntegerSet b = new IntegerSet();
        b.add(3);
        b.add(1);
        b.add(2);
        assertNotSame(a, b, "precondition: two distinct objects");

        // Act
        boolean aEqualsB = a.equals(b);
        boolean bEqualsA = b.equals(a);

        // Assert
        assertTrue(aEqualsB);
        assertTrue(bEqualsA);
    }

    /**
     * Construct sets of equal length with different elements; assert inequality.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testEqualsDetectsDifferentContents() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        IntegerSet b = new IntegerSet();
        b.add(1);
        b.add(3);
        assertEquals(a.length(), b.length(), "precondition: same length");

        // Act
        boolean aEqualsB = a.equals(b);
        boolean bEqualsA = b.equals(a);

        // Assert
        assertFalse(aEqualsB);
        assertFalse(bEqualsA);
    }

    /**
     * Verify two separately constructed empty sets compare equal.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testEqualsEmptySetsEqual() {
        // Arrange
        IntegerSet a = new IntegerSet();
        IntegerSet b = new IntegerSet();
        assertNotSame(a, b, "precondition: two distinct objects");

        // Act
        boolean aEqualsB = a.equals(b);
        boolean bEqualsA = b.equals(a);

        // Assert
        assertTrue(aEqualsB);
        assertTrue(bEqualsA);
    }

    /**
     * Verify a set equals itself and differs from a set of another size.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testEqualsSameObjectAndDifferentSizes() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(-1);
        set.add(0);
        IntegerSet smaller = new IntegerSet();
        smaller.add(-1);

        // Act
        boolean equalsSelf = set.equals(set);
        boolean equalsSmaller = set.equals(smaller);
        boolean smallerEqualsSet = smaller.equals(set);

        // Assert
        assertTrue(equalsSelf);
        assertFalse(equalsSmaller);
        assertFalse(smallerEqualsSet);
    }

    // ===== contains() =====

    /**
     * Verify contains() is true for a present element and false for an absent one.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testContainsPresentAndAbsent() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(-3);
        set.add(0);
        set.add(9);

        // Act and Assert
        assertTrue(set.contains(-3));
        assertTrue(set.contains(0));
        assertTrue(set.contains(9));
        assertFalse(set.contains(8));
        assertFalse(set.contains(3));
    }

    /**
     * Verify an empty set does not contain an arbitrary integer.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testContainsEmptySetContainsNothing() {
        // Arrange
        IntegerSet set = new IntegerSet();

        // Act and Assert
        assertFalse(set.contains(0));
        assertFalse(set.contains(1));
        assertFalse(set.contains(-1));
        assertFalse(set.contains(Integer.MIN_VALUE));
        assertFalse(set.contains(Integer.MAX_VALUE));
    }

    // ===== largest() =====

    /**
     * Verify largest() returns the maximum across negative, zero, and positive values.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testLargestNegativeAndPositiveValues() {
        // Arrange: the maximum is added neither first nor last
        IntegerSet set = new IntegerSet();
        set.add(-20);
        set.add(13);
        set.add(0);
        set.add(-5);
        // An all-negative set catches a running maximum that starts at 0
        IntegerSet allNegative = new IntegerSet();
        allNegative.add(-20);
        allNegative.add(-5);
        allNegative.add(-11);

        // Act
        int largest = set.largest();
        int largestNegative = allNegative.largest();

        // Assert
        assertEquals(13, largest);
        assertEquals(-5, largestNegative);
    }

    /**
     * Use assertThrows() to verify IllegalStateException for an empty set.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testLargestEmptySetThrowsException() {
        // Arrange
        IntegerSet set = new IntegerSet();

        // Act and Assert
        assertThrows(IllegalStateException.class, () -> set.largest());
    }

    // ===== smallest() =====

    /**
     * Verify smallest() returns the minimum across negative, zero, and positive values.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSmallestNegativeAndPositiveValues() {
        // Arrange: the minimum is added neither first nor last
        IntegerSet set = new IntegerSet();
        set.add(20);
        set.add(-5);
        set.add(0);
        set.add(13);
        // An all-positive set catches a running minimum that starts at 0
        IntegerSet allPositive = new IntegerSet();
        allPositive.add(20);
        allPositive.add(5);
        allPositive.add(13);

        // Act
        int smallest = set.smallest();
        int smallestPositive = allPositive.smallest();

        // Assert
        assertEquals(-5, smallest);
        assertEquals(5, smallestPositive);
    }

    /**
     * Use assertThrows() to verify IllegalStateException for an empty set.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSmallestEmptySetThrowsException() {
        // Arrange
        IntegerSet set = new IntegerSet();

        // Act and Assert
        assertThrows(IllegalStateException.class, () -> set.smallest());
    }

    // ===== add() =====

    /**
     * Add the same integer repeatedly; verify only one copy exists.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testAddIgnoresDuplicates() {
        // Arrange
        IntegerSet set = new IntegerSet();

        // Act
        set.add(4);
        set.add(4);
        set.add(4);

        // Assert
        assertEquals(1, set.length());
        assertTrue(set.contains(4));
        assertEquals("[4]", set.toString());
    }

    /**
     * Add Integer.MIN_VALUE, Integer.MAX_VALUE, and zero; verify all are represented.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testAddHandlesIntegerBoundaries() {
        // Arrange
        IntegerSet set = new IntegerSet();

        // Act
        set.add(Integer.MAX_VALUE);
        set.add(Integer.MIN_VALUE);
        set.add(0);

        // Assert
        assertEquals(3, set.length());
        assertTrue(set.contains(Integer.MIN_VALUE));
        assertTrue(set.contains(0));
        assertTrue(set.contains(Integer.MAX_VALUE));
        assertEquals("[-2147483648, 0, 2147483647]", set.toString());
    }

    // ===== remove() =====

    /**
     * Remove a present element; verify it is absent and others remain.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testRemoveRemovesExistingElement() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(1);
        set.add(2);
        set.add(3);

        // Act
        set.remove(2);

        // Assert
        assertFalse(set.contains(2));
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));
        assertEquals(2, set.length());
        assertEquals("[1, 3]", set.toString());
    }

    /**
     * Remove an absent element; verify the set is unchanged.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testRemoveIgnoresAbsentElement() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(1);
        set.add(5);

        // Act
        set.remove(9);

        // Assert
        assertEquals(2, set.length());
        assertTrue(set.contains(1));
        assertTrue(set.contains(5));
        assertFalse(set.contains(9));
        assertEquals("[1, 5]", set.toString());
    }

    // ===== union() =====

    /**
     * Verify union() contains all distinct elements from two overlapping sets.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testUnionOverlappingSets() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(-3);
        a.add(0);
        a.add(8);
        IntegerSet b = new IntegerSet();
        b.add(8);
        b.add(11);

        // Act
        IntegerSet result = a.union(b);

        // Assert: 8 is shared and appears once
        assertEquals("[-3, 0, 8, 11]", result.toString());
        assertEquals(4, result.length());
    }

    /**
     * Verify union with an empty set and with the same object.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testUnionEmptyAndSameOperand() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(1);
        set.add(2);
        IntegerSet empty = new IntegerSet();

        // Act
        IntegerSet withEmpty = set.union(empty);
        IntegerSet emptyWithSet = empty.union(set);
        IntegerSet withSelf = set.union(set);

        // Assert
        assertEquals("[1, 2]", withEmpty.toString());
        assertEquals("[1, 2]", emptyWithSet.toString());
        assertEquals("[1, 2]", withSelf.toString());
        assertEquals("[1, 2]", set.toString());
        assertEquals("[]", empty.toString());

        // Act: modify each result
        withEmpty.add(97);
        emptyWithSet.add(98);
        withSelf.add(99);

        // Assert: no result shares storage with an input
        assertEquals("[1, 2]", set.toString());
        assertEquals("[]", empty.toString());
    }

    /**
     * Verify both inputs remain unchanged; modify the result and verify the inputs are still unchanged.
     * Assignment 5 equivalent: 3 point(s).
     */
    @Test
    public void testUnionDoesNotMutateInputs() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        IntegerSet b = new IntegerSet();
        b.add(2);
        b.add(3);

        // Act
        IntegerSet result = a.union(b);

        // Assert: correct result, inputs untouched by the operation
        assertEquals("[1, 2, 3]", result.toString());
        assertEquals("[1, 2]", a.toString());
        assertEquals("[2, 3]", b.toString());
        assertNotSame(a, result);
        assertNotSame(b, result);

        // Act: modify the result
        result.add(99);
        result.remove(2);

        // Assert: inputs still untouched
        assertEquals("[1, 2]", a.toString());
        assertEquals("[2, 3]", b.toString());
    }

    // ===== intersect() =====

    /**
     * Verify intersection contains exactly the shared elements.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIntersectOverlappingSets() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(-3);
        a.add(0);
        a.add(8);
        IntegerSet b = new IntegerSet();
        b.add(8);
        b.add(-3);
        b.add(11);

        // Act
        IntegerSet result = a.intersect(b);

        // Assert
        assertEquals("[-3, 8]", result.toString());
        assertEquals(2, result.length());
    }

    /**
     * Verify disjoint intersection is empty and self-intersection is unchanged.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIntersectDisjointAndSameOperand() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        IntegerSet b = new IntegerSet();
        b.add(2);
        IntegerSet set = new IntegerSet();
        set.add(1);
        set.add(2);

        // Act
        IntegerSet disjoint = a.intersect(b);
        IntegerSet withSelf = set.intersect(set);

        // Assert
        assertTrue(disjoint.isEmpty());
        assertEquals("[]", disjoint.toString());
        assertEquals("[1, 2]", withSelf.toString());
        assertEquals("[1, 2]", set.toString());

        // Act: modify each result
        disjoint.add(98);
        withSelf.add(99);

        // Assert: no result shares storage with an input
        assertEquals("[1]", a.toString());
        assertEquals("[2]", b.toString());
        assertEquals("[1, 2]", set.toString());
    }

    /**
     * Modify the intersection result and verify both input sets remain unchanged.
     * Assignment 5 equivalent: 3 point(s).
     */
    @Test
    public void testIntersectIndependentResult() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        a.add(3);
        IntegerSet b = new IntegerSet();
        b.add(2);
        b.add(3);
        b.add(4);

        // Act
        IntegerSet result = a.intersect(b);
        assertEquals("[2, 3]", result.toString());
        assertNotSame(a, result);
        assertNotSame(b, result);
        result.remove(2);
        result.add(99);

        // Assert
        assertEquals("[3, 99]", result.toString());
        assertEquals("[1, 2, 3]", a.toString());
        assertEquals("[2, 3, 4]", b.toString());
    }

    // ===== diff() =====

    /**
     * Verify A.diff(B) returns elements in A but not B, and distinguish direction.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testDiffDirectionMatters() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        a.add(3);
        IntegerSet b = new IntegerSet();
        b.add(2);
        b.add(3);
        b.add(4);

        // Act
        IntegerSet aMinusB = a.diff(b);
        IntegerSet bMinusA = b.diff(a);

        // Assert
        assertEquals("[1]", aMinusB.toString());
        assertEquals("[4]", bMinusA.toString());
        assertEquals("[1, 2, 3]", a.toString());
        assertEquals("[2, 3, 4]", b.toString());
    }

    /**
     * Verify difference with an empty set and difference with itself.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testDiffEmptyAndSameOperand() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(1);
        set.add(2);
        IntegerSet empty = new IntegerSet();

        // Act
        IntegerSet minusEmpty = set.diff(empty);
        IntegerSet emptyMinusSet = empty.diff(set);
        IntegerSet minusSelf = set.diff(set);

        // Assert
        assertEquals("[1, 2]", minusEmpty.toString());
        assertEquals("[]", emptyMinusSet.toString());
        assertEquals("[]", minusSelf.toString());
        assertEquals("[1, 2]", set.toString());

        // Act: modify each result
        minusEmpty.add(97);
        emptyMinusSet.add(98);
        minusSelf.add(99);

        // Assert: no result shares storage with an input
        assertEquals("[1, 2]", set.toString());
        assertEquals("[]", empty.toString());
    }

    /**
     * Modify the difference result and verify neither input changes.
     * Assignment 5 equivalent: 3 point(s).
     */
    @Test
    public void testDiffIndependentResult() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        a.add(3);
        IntegerSet b = new IntegerSet();
        b.add(2);

        // Act
        IntegerSet result = a.diff(b);
        assertEquals("[1, 3]", result.toString());
        assertNotSame(a, result);
        assertNotSame(b, result);
        result.add(99);
        result.remove(1);

        // Assert
        assertEquals("[3, 99]", result.toString());
        assertEquals("[1, 2, 3]", a.toString());
        assertEquals("[2]", b.toString());
    }

    // ===== complement() =====

    /**
     * Verify A.complement(B) returns elements in B but not A.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testComplementReverseDifference() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        a.add(3);
        IntegerSet b = new IntegerSet();
        b.add(2);
        b.add(3);
        b.add(4);

        // Act
        IntegerSet aComplementB = a.complement(b);
        IntegerSet bComplementA = b.complement(a);

        // Assert: in B but not A is [4]; A minus B would wrongly give [1]
        assertEquals("[4]", aComplementB.toString());
        assertEquals("[1]", bComplementA.toString());
        assertEquals("[1, 2, 3]", a.toString());
        assertEquals("[2, 3, 4]", b.toString());
    }

    /**
     * Verify complement with an empty receiver and with an empty argument.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testComplementEmptyOperands() {
        // Arrange
        IntegerSet empty = new IntegerSet();
        IntegerSet five = new IntegerSet();
        five.add(5);

        // Act
        IntegerSet emptyReceiver = empty.complement(five);
        IntegerSet emptyArgument = five.complement(empty);

        // Assert
        assertEquals("[5]", emptyReceiver.toString());
        assertEquals("[]", emptyArgument.toString());

        // Act: modify each result
        emptyReceiver.add(98);
        emptyArgument.add(99);

        // Assert: no result shares storage with an input
        assertEquals("[]", empty.toString());
        assertEquals("[5]", five.toString());
    }

    /**
     * Modify the complement result and verify neither input changes.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testComplementIndependentResult() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        IntegerSet b = new IntegerSet();
        b.add(2);
        b.add(3);
        b.add(4);

        // Act
        IntegerSet result = a.complement(b);
        assertEquals("[3, 4]", result.toString());
        assertNotSame(a, result);
        assertNotSame(b, result);
        result.add(99);
        result.remove(3);

        // Assert
        assertEquals("[4, 99]", result.toString());
        assertEquals("[1, 2]", a.toString());
        assertEquals("[2, 3, 4]", b.toString());
    }

    // ===== isSubsetOf() =====

    /**
     * Verify a proper subset is recognized.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsSubsetOfProperSubset() {
        // Arrange
        IntegerSet small = new IntegerSet();
        small.add(1);
        small.add(2);
        IntegerSet big = new IntegerSet();
        big.add(1);
        big.add(2);
        big.add(3);

        // Act
        boolean result = small.isSubsetOf(big);

        // Assert
        assertTrue(result);
    }

    /**
     * Verify a set with an element missing from the other set is not a subset.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsSubsetOfNotSubset() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(4);
        IntegerSet b = new IntegerSet();
        b.add(1);
        b.add(2);
        b.add(3);

        // Act
        boolean aInB = a.isSubsetOf(b);
        boolean bInA = b.isSubsetOf(a);

        // Assert: 4 is missing from b; 2 and 3 are missing from a
        assertFalse(aInB);
        assertFalse(bInA);
    }

    /**
     * Verify equal sets are subsets of each other.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testIsSubsetOfEqualSets() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(2);
        a.add(1);
        IntegerSet b = new IntegerSet();
        b.add(1);
        b.add(2);

        // Act
        boolean aInB = a.isSubsetOf(b);
        boolean bInA = b.isSubsetOf(a);

        // Assert
        assertTrue(aInB);
        assertTrue(bInA);
    }

    /**
     * Verify the empty set is a subset of a nonempty set, but not vice versa.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsSubsetOfEmptyCases() {
        // Arrange
        IntegerSet empty = new IntegerSet();
        IntegerSet one = new IntegerSet();
        one.add(1);

        // Act
        boolean emptyInOne = empty.isSubsetOf(one);
        boolean oneInEmpty = one.isSubsetOf(empty);

        // Assert
        assertTrue(emptyInOne);
        assertFalse(oneInEmpty);
    }

    // ===== isDisjoint() =====

    /**
     * Verify disjoint sets return true.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsDisjointNoOverlap() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        IntegerSet b = new IntegerSet();
        b.add(3);
        b.add(4);

        // Act
        boolean aB = a.isDisjoint(b);
        boolean bA = b.isDisjoint(a);

        // Assert
        assertTrue(aB);
        assertTrue(bA);
    }

    /**
     * Verify overlapping sets return false.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsDisjointOverlap() {
        // Arrange: only 2 is shared
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        IntegerSet b = new IntegerSet();
        b.add(2);
        b.add(4);

        // Act
        boolean aB = a.isDisjoint(b);
        boolean bA = b.isDisjoint(a);

        // Assert
        assertFalse(aB);
        assertFalse(bA);
    }

    /**
     * Verify disjointness with an empty set and with the same nonempty object.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testIsDisjointEmptyAndSameOperand() {
        // Arrange
        IntegerSet empty = new IntegerSet();
        IntegerSet set = new IntegerSet();
        set.add(1);

        // Act
        boolean emptyWithSet = empty.isDisjoint(set);
        boolean setWithEmpty = set.isDisjoint(empty);
        boolean setWithSelf = set.isDisjoint(set);

        // Assert
        assertTrue(emptyWithSet);
        assertTrue(setWithEmpty);
        assertFalse(setWithSelf);
    }

    // ===== symmetricDiff() =====

    /**
     * Verify symmetric difference contains elements appearing in exactly one set.
     * Assignment 5 equivalent: 3 point(s).
     */
    @Test
    public void testSymmetricDiffPartiallyOverlappingSets() {
        // Arrange: -3 and 8 are shared
        IntegerSet a = new IntegerSet();
        a.add(-3);
        a.add(0);
        a.add(8);
        a.add(15);
        IntegerSet b = new IntegerSet();
        b.add(-3);
        b.add(8);
        b.add(11);
        b.add(22);

        // Act
        IntegerSet aB = a.symmetricDiff(b);
        IntegerSet bA = b.symmetricDiff(a);

        // Assert
        assertEquals("[0, 11, 15, 22]", aB.toString());
        assertEquals("[0, 11, 15, 22]", bA.toString());
        assertEquals("[-3, 0, 8, 15]", a.toString());
        assertEquals("[-3, 8, 11, 22]", b.toString());
    }

    /**
     * Verify symmetric difference of identical sets is empty.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSymmetricDiffIdenticalSets() {
        // Arrange: one object, plus two separate objects with the same elements
        IntegerSet set = new IntegerSet();
        set.add(1);
        set.add(2);
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        IntegerSet b = new IntegerSet();
        b.add(2);
        b.add(1);

        // Act
        IntegerSet withSelf = set.symmetricDiff(set);
        IntegerSet withCopy = a.symmetricDiff(b);

        // Assert
        assertEquals("[]", withSelf.toString());
        assertEquals("[]", withCopy.toString());
        assertEquals("[1, 2]", set.toString());
    }

    /**
     * Verify behavior with an empty set and with disjoint sets.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSymmetricDiffEmptyAndDisjointSets() {
        // Arrange
        IntegerSet empty = new IntegerSet();
        IntegerSet twoThree = new IntegerSet();
        twoThree.add(2);
        twoThree.add(3);
        IntegerSet one = new IntegerSet();
        one.add(1);
        IntegerSet two = new IntegerSet();
        two.add(2);

        // Act
        IntegerSet emptyWithSet = empty.symmetricDiff(twoThree);
        IntegerSet setWithEmpty = twoThree.symmetricDiff(empty);
        IntegerSet disjoint = one.symmetricDiff(two);

        // Assert
        assertEquals("[2, 3]", emptyWithSet.toString());
        assertEquals("[2, 3]", setWithEmpty.toString());
        assertEquals("[1, 2]", disjoint.toString());

        // Act: modify each result
        emptyWithSet.add(97);
        setWithEmpty.add(98);
        disjoint.add(99);

        // Assert: no result shares storage with an input
        assertEquals("[]", empty.toString());
        assertEquals("[2, 3]", twoThree.toString());
        assertEquals("[1]", one.toString());
        assertEquals("[2]", two.toString());
    }

    /**
     * Modify the result and verify both input sets remain unchanged.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testSymmetricDiffIndependentResult() {
        // Arrange
        IntegerSet a = new IntegerSet();
        a.add(1);
        a.add(2);
        IntegerSet b = new IntegerSet();
        b.add(2);
        b.add(3);

        // Act
        IntegerSet result = a.symmetricDiff(b);
        assertEquals("[1, 3]", result.toString());
        assertNotSame(a, result);
        assertNotSame(b, result);
        result.remove(1);
        result.add(99);

        // Assert
        assertEquals("[3, 99]", result.toString());
        assertEquals("[1, 2]", a.toString());
        assertEquals("[2, 3]", b.toString());
    }

    // ===== isEmpty() =====

    /**
     * Verify a newly constructed set is empty.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testIsEmptyNewSet() {
        // Arrange
        IntegerSet set = new IntegerSet();

        // Act
        boolean empty = set.isEmpty();

        // Assert
        assertTrue(empty);
    }

    /**
     * Verify a set with an element is not empty.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testIsEmptyPopulatedSet() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(0);

        // Act
        boolean empty = set.isEmpty();

        // Assert
        assertFalse(empty);
    }

    /**
     * Clear a populated set and verify it is empty.
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testIsEmptyAfterClear() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(1);
        set.add(2);
        assertFalse(set.isEmpty(), "precondition: set starts populated");

        // Act
        set.clear();

        // Assert
        assertTrue(set.isEmpty());
    }

    // ===== toString() =====

    /**
     * Verify elements appear in ascending numeric order regardless of insertion order.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testToStringAscendingOrder() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(8);
        set.add(-3);
        set.add(15);
        set.add(0);

        // Act
        String text = set.toString();

        // Assert
        assertEquals("[-3, 0, 8, 15]", text);
    }

    /**
     * Verify an empty set formats as [].
     * Assignment 5 equivalent: 1 point(s).
     */
    @Test
    public void testToStringEmptyFormatting() {
        // Arrange
        IntegerSet set = new IntegerSet();

        // Act
        String text = set.toString();

        // Assert
        assertEquals("[]", text);
    }

    /**
     * Verify comma-space formatting, brackets, and duplicate suppression.
     * Assignment 5 equivalent: 2 point(s).
     */
    @Test
    public void testToStringExactSpacingAndDuplicates() {
        // Arrange
        IntegerSet set = new IntegerSet();
        set.add(2);
        set.add(1);
        set.add(2);
        set.add(3);
        IntegerSet single = new IntegerSet();
        single.add(7);

        // Act
        String text = set.toString();
        String singleText = single.toString();

        // Assert
        assertEquals("[1, 2, 3]", text);
        assertEquals("[7]", singleText);
    }

}
