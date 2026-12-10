package com.app.swnl.domain.model

/** Snapshot: later edits or deletion of the reusable routine never change this workout. */
data class RoutineExecution(val name: String, val exercises: List<ExecutionExercise>) {
    init {
        require(name.isNotBlank() && name.length <= 100)
        require(exercises.size in 1..50)
    }
    val totalSets get() = exercises.sumOf { it.series.size }
    val completedSets get() = exercises.sumOf { exercise -> exercise.series.count { it.completed } }
    fun results(): List<GymExercise> = exercises.flatMap { exercise ->
        exercise.series.filter { it.completed }.map { GymExercise(exercise.name, 1, it.reps, it.weightKg) }
    }
}

data class ExecutionExercise(val name: String, val series: List<ExecutionSet>) {
    init {
        require(name.isNotBlank() && name.length <= 100)
        require(series.size in 1..30)
    }
}

data class ExecutionSet(val reps: Int, val weightKg: Double, val completed: Boolean = false) {
    init {
        require(reps in 1..200) { "Introduce entre 1 y 200 repeticiones." }
        require(weightKg.isFinite() && weightKg in 0.0..1000.0) { "Introduce un peso entre 0 y 1000 kg." }
    }
}

fun GymRoutine.executionSnapshot() = RoutineExecution(name, exercises.map { exercise ->
    ExecutionExercise(exercise.name, List(exercise.sets) { ExecutionSet(exercise.reps, exercise.weightKg) })
})
