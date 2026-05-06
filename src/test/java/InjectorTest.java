import org.example.*;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class InjectorTest {

    @Test
    void injectDoesNotThrow() {
        assertDoesNotThrow(() -> new Injector().inject(new SomeBean()));
    }

    @Test
    void injectsSomeImplIntoField1() throws Exception {
        SomeBean sb = new Injector().inject(new SomeBean());
        Field field1 = SomeBean.class.getDeclaredField("field1");
        field1.setAccessible(true);
        assertInstanceOf(SomeImpl.class, field1.get(sb));
    }

    @Test
    void injectsSODoerIntoField2() throws Exception {
        SomeBean sb = new Injector().inject(new SomeBean());
        Field field2 = SomeBean.class.getDeclaredField("field2");
        field2.setAccessible(true);
        assertInstanceOf(SODoer.class, field2.get(sb));
    }

    @Test
    void fooOutputsAC() {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            new Injector().inject(new SomeBean()).foo();
        } finally {
            System.setOut(original);
        }
        assertEquals("A" + System.lineSeparator() + "C" + System.lineSeparator(), out.toString());
    }
}
