package com.but.ethiojobsconnect.user;

import jakarta.persistence.Column;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserTest {

    @Test
    void approvedFieldUsesLegacyApprovedColumn() throws NoSuchFieldException {
        Field field = User.class.getDeclaredField("approved");
        Column column = field.getAnnotation(Column.class);

        assertEquals("approved", column.name());
    }
}
