package com.app.swnl

import kotlin.test.*

class SportsRepositoryTest {
    private class Storage : SportsStorage {
        var values = emptyList<String>()
        var failRead = false
        var failWrite = false
        override fun load(): List<String> {
            check(!failRead)
            return values.toList()
        }
        override fun save(sports: List<String>) {
            check(!failWrite)
            values = sports.toList()
        }
    }

    @Test
    fun `normalizes names and keeps creation order across repository instances`() {
        val storage = Storage()
        val repository = SportsRepository(storage)
        assertEquals(emptyList(), repository.load())
        repository.add("  Tenis   de mesa  ")
        repository.add("Escalada en bloque")
        assertEquals(listOf("Tenis de mesa", "Escalada en bloque"), SportsRepository(storage).load())
    }

    @Test
    fun `rejects blank and duplicate names without changing saved sports`() {
        val storage = Storage()
        val repository = SportsRepository(storage)
        repository.add("Natación")
        for (name in listOf("", " \t\n ", "  NATACIÓN  ")) {
            assertFailsWith<IllegalArgumentException> { repository.add(name) }
        }
        assertEquals(listOf("Natación"), repository.load())
    }

    @Test
    fun `accents remain significant`() {
        val repository = SportsRepository(Storage())
        repository.add("Natación")
        assertEquals(listOf("Natación", "Natacion"), repository.add("Natacion"))
    }

    @Test
    fun `failed save can be retried without duplicating sports`() {
        val storage = Storage()
        val repository = SportsRepository(storage)
        repository.add("Natación")
        storage.failWrite = true
        assertFailsWith<IllegalStateException> { repository.add("Ciclismo") }
        assertEquals(listOf("Natación"), repository.load())
        storage.failWrite = false
        assertEquals(listOf("Natación", "Ciclismo"), repository.add("Ciclismo"))
    }

    @Test
    fun `read failure does not overwrite saved sports`() {
        val storage = Storage()
        val repository = SportsRepository(storage)
        repository.add("Natación")
        storage.failRead = true
        assertFailsWith<IllegalStateException> { repository.add("Ciclismo") }
        storage.failRead = false
        assertEquals(listOf("Natación"), repository.load())
    }
}
