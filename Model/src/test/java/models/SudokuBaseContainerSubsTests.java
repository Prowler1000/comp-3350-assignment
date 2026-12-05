package models;

import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import sudoku.model.interfaces.SudokuBaseContainer;
import sudoku.model.models.SudokuBox;
import sudoku.model.models.SudokuColumn;
import sudoku.model.models.SudokuRow;

import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class SudokuBaseContainerSubsTests {

    /**
     * Test {@link sudoku.model.models.SudokuRow}, {@link sudoku.model.models.SudokuColumn},
     * and {@link sudoku.model.models.SudokuBox} to ensure that, for all pairs of their fields,
     * setting that pair to the same value will invalidate them when they were previously valid.
     * <p>
     * Did I go over the top with this test? Maybe. But lots of green makes me happy
     * and this produces lots of green
     *
     * @param kind The specific super-class of {@link SudokuBaseContainer} we're testing
     * @param factory The factory for out specific {@link SudokuBaseContainer}
     * @param field1 The first field we're testing
     * @param field2 The second field we're testing
     * @param value The value we're setting the fields to
     */
    @ParameterizedTest(name = "{0}: fields {2} and {3} both set to {4}")
    @MethodSource("duplicatePairs")
    @Execution(ExecutionMode.CONCURRENT)
    void testDuplicateValueInvalidates(String kind, Supplier<SudokuBaseContainer> factory, int field1, int field2, int value) {
        SudokuBaseContainer container = factory.get();

        var fields = container.getFields();
        assertEquals(9, fields.length);
        for (int i = 0; i < 9; i++) {
            fields[i].setValue(i+1);
        }
        assertTrue(container.verify()); // Make sure it's valid before we flip

        fields[field1].setValue(value);
        fields[field2].setValue(value);
        assertFalse(container.verify());
    }

    static Stream<Arguments> duplicatePairs() {
        Stream.Builder<Arguments> args = Stream.builder();
        record KindFactory(String name, Supplier<SudokuBaseContainer> factory) {}
        var kindPairs = new KindFactory[] {
                new KindFactory("Row", SudokuRow::new),
                new KindFactory("Column", SudokuColumn::new),
                new KindFactory("Box", SudokuBox::new),
        };
        for (var kind : kindPairs) {
            for (int i = 0; i < 9; i++) {
                for (int j = i + 1; j < 9; j++) {
                    for (int value = 1; value <= 9; value++) {
                        args.add(Arguments.of(kind.name, kind.factory, i, j, value));
                    }
                }
            }
        }
        return args.build();
    }
}
