package com.app.swnl

interface SportsStorage {
    fun load(): List<String>
    fun save(sports: List<String>)
}

class SportsRepository(private val storage: SportsStorage) {
    fun load(): List<String> = storage.load()

    fun add(name: String): List<String> {
        val normalized = name.trim().replace(Regex("\\s+"), " ")
        require(normalized.isNotEmpty()) { "Escribe el nombre del deporte." }
        val sports = storage.load()
        require(sports.none { it.equals(normalized, ignoreCase = true) }) {
            "Ya tienes un deporte con ese nombre."
        }
        val updated = sports + normalized
        storage.save(updated)
        return updated
    }
}
