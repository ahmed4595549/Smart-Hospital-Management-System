package com.hospital.persistence.serializer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class PipeCodecTest {
    @Test
    void roundTrip() {
        List<String> fields = List.of("Ali|Ahmed", "C:\\data", "line\nnext", "", "");
        assertEquals(fields, PipeCodec.split(PipeCodec.join(fields)));
    }

    @Test
    void invalidEscape() {
        assertThrows(IllegalArgumentException.class, () -> PipeCodec.unescape("\\q"));
        assertThrows(IllegalArgumentException.class, () -> PipeCodec.split("abc\\"));
    }
}
