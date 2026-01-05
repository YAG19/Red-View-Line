package com.productreview.common.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BaseEntityTest {

    // Test entity for testing BaseEntity
    private static class TestEntity extends BaseEntity {
        // Empty implementation for testing
    }

    @Test
    void testBaseEntityCreation() {
        TestEntity entity = new TestEntity();
        
        assertNull(entity.getId());
        assertNull(entity.getCreatedAt());
        assertNull(entity.getUpdatedAt());
        assertNull(entity.getVersion());
    }

    @Test
    void testBaseEntitySetters() {
        TestEntity entity = new TestEntity();
        String testId = "test-id";
        LocalDateTime now = LocalDateTime.now();
        Long version = 1L;
        
        entity.setId(testId);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setVersion(version);
        
        assertEquals(testId, entity.getId());
        assertEquals(now, entity.getCreatedAt());
        assertEquals(now, entity.getUpdatedAt());
        assertEquals(version, entity.getVersion());
    }

    @Test
    void testEqualsAndHashCode() {
        TestEntity entity1 = new TestEntity();
        TestEntity entity2 = new TestEntity();
        
        // Entities without IDs should not be equal
        assertNotEquals(entity1, entity2);
        
        // Set same ID
        String testId = "test-id";
        entity1.setId(testId);
        entity2.setId(testId);
        
        assertEquals(entity1, entity2);
        assertEquals(entity1.hashCode(), entity2.hashCode());
    }

    @Test
    void testToString() {
        TestEntity entity = new TestEntity();
        entity.setId("test-id");
        
        String toString = entity.toString();
        assertTrue(toString.contains("TestEntity"));
        assertTrue(toString.contains("test-id"));
    }
}