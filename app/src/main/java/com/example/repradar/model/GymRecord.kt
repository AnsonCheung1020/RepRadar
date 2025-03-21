package com.example.repradar.model
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId


data class GymRecord (
    @DocumentId val id: String = "",
    val userId: String = "",
    val trainingType: String="",
    val date: Timestamp = Timestamp.now(),
    val duration: Long = 0,
    val exercises: List<Exercise> = emptyList()
)
{  // firestore conversion
    fun toDocument() = hashMapOf(
        "userId" to userId,
        "trainingType" to trainingType,
        "date" to date,
        "duration" to duration,
        "exercises" to exercises.map {it.toMap()}
    )

        // companion obj : class level functions
    companion object{
        fun fromDocument(id: String, document: Map<String, Any>): GymRecord{
            return GymRecord(
                id =id,
                userId = document["userId"] as String,
                trainingType = document["trainingType"] as String,
                date = document["date"] as Timestamp,
                duration =document["duration"] as Long,
                exercises = (document["exercises"] as List<HashMap<String, Any>>).map{Exercise.fromMap(it)}

            )
        }
    }
}
data class Exercise(
    val id: String = "",
    val name: String = "",
    val type: ExerciseType = ExerciseType.WORKING_SET,
    val sets: List<ExerciseSet> = emptyList()
) {
    fun toMap() = hashMapOf(
        "id" to id,
        "name" to name,
        "type" to type.name,
        "sets" to sets.map { it.toMap() }
    )

    companion object {
        fun fromMap(map: Map<String, Any>): Exercise {
            return Exercise(
                id = map["id"] as String,
                name = map["name"] as String,
                type = ExerciseType.valueOf(map["type"] as String),
                sets = (map["sets"] as List<HashMap<String, Any>>).map {
                    ExerciseSet.fromMap(it)
                }
            )
        }
    }
}



data class ExerciseSet(
    val setType: SetType = SetType.WARM_UP,
    val reps: Int = 0,
    val weight: Double = 0.0
){
    fun toMap()= hashMapOf(
        "setType" to setType.name,
        "reps" to reps,
        "weight" to weight
    )
    companion object{
        fun fromMap(map: Map<String, Any>): ExerciseSet{
            return ExerciseSet(
                setType = SetType.valueOf(map["setType"]as String),
                reps = map["reps"] as Int,
                weight = map["weight"] as Double
            )
        }
    }
}

enum class ExerciseType{
    WARMUP_SET, WORKING_SET
}
enum class SetType{
    WARM_UP, DROP_SET, FAILURE_SET, REGULAR_SET
}
