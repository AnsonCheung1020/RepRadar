package com.example.repradar.repository

import com.example.repradar.model.Exercise
import com.example.repradar.model.ExerciseSet
import com.example.repradar.model.GymRecord
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import com.example.repradar.ui.ProgressEntry
import javax.inject.Inject //  inject dependencies (e.g., FirebaseFirestore) into a class
import android.content.Context
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage




class FirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val recordsCollection = firestore.collection("gym_records")

    private val storage = FirebaseStorage.getInstance()

    // suspend fun can be paused and resumed -> use as coroutines for perform asynchronous or long-running tasks without blocking the thread.
    suspend fun addGymRecord(record: GymRecord): Resource<String> {
        return try {
            val document = recordsCollection.add(record.toDocument()).await()
            Resource.Success(document.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error occurred")
        }
    }

    suspend fun getUserRecords(userId: String): List<GymRecord> {
        return try {
            val documents = recordsCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()
                .documents
// mapNotNull doesn’t mean “map values that aren’t null and discard the nulls.” It means, “apply the transformation and map the transformations that are not nulls.
            documents.mapNotNull { doc ->
                try {
                    GymRecord.fromDocument(doc.id, doc.data!!)
                } catch (e: Exception) {
                    println("Error parsing doc ${doc.id}: ${e.message}")
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun deleteRecord(recordId: String): Resource<Unit> {
        return try {
            recordsCollection.document(recordId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete record")
        }
    }

    suspend fun getGymRecord(recordId: String): GymRecord? {
        return try {
            val document = recordsCollection.document(recordId).get().await()
            document.toObject(GymRecord::class.java)?.copy(id = document.id)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun addExercise(workoutLogId: String, exercise: Exercise) {
        try {
            val document = recordsCollection.document(workoutLogId)
            val snapshot = document.get().await()
            val exercises = snapshot.get("exercises") as? List<Map<String, Any>> ?: emptyList()

            val newExercise = exercise.copy(
                id = firestore.collection("temp").document().id // Generate a unique ID for the new exercise
            )

            val updatedExercises = exercises + newExercise.toMap()

            document.update("exercises", updatedExercises)
        } catch (e: Exception) {
            println("Error adding exercise: ${e.message}")


        }
    }





    suspend fun addSet(workoutLogId: String, exerciseId: String, set: ExerciseSet) {
        try {
            firestore.runTransaction { transaction ->
                val docRef = recordsCollection.document(workoutLogId)
                val snapshot = transaction.get(docRef)
                val exercises = snapshot.get("exercises") as? List<Map<String, Any>> ?: emptyList()

                val updatedExercises = exercises.map { exMap ->
                    val currentEx = Exercise.fromMap(exMap)
                    if (currentEx.id == exerciseId) {
                        currentEx.copy(
                            sets = currentEx.sets + set
                        ).toMap()
                    } else {
                        exMap
                    }
                }

                transaction.update(docRef, "exercises", updatedExercises)
            }.await()
        } catch (e: Exception) {
            println("Error adding set: ${e.message}")
        }
    }
    suspend fun deleteExercise(workoutLogId: String, exerciseId: String) {
        try {
            firestore.runTransaction { transaction ->
                val docRef = recordsCollection.document(workoutLogId)
                val snapshot = transaction.get(docRef)
                val exercises = snapshot.get("exercises") as? List<Map<String, Any>> ?: emptyList()

                val updatedExercises = exercises.filterNot { exMap ->
                    val currentEx = Exercise.fromMap(exMap)
                    currentEx.id == exerciseId
                }

                transaction.update(docRef, "exercises", updatedExercises)
            }.await()
        } catch (e: Exception) {
            println("Error deleting exercise: ${e.message}")
        }
    }
    // if delete use Id to delete rather than the whole object

    suspend fun deleteSet(workoutLogId: String, exerciseId: String, setId: String) {
        try {
            firestore.runTransaction { transaction ->
                val docRef = recordsCollection.document(workoutLogId)
                val snapshot = transaction.get(docRef)
                val exercises = snapshot.get("exercises") as? List<Map<String, Any>> ?: emptyList()

                val updatedExercises = exercises.map { exMap ->
                    val currentEx = Exercise.fromMap(exMap)
                    if (currentEx.id == exerciseId) {
                        currentEx.copy(
                            sets = currentEx.sets.filterNot { it.id == setId }
                        ).toMap()
                    } else {
                        exMap
                    }
                }

                transaction.update(docRef, "exercises", updatedExercises)
            }.await()
        } catch (e: Exception) {
            println("Error deleting set: ${e.message}")
        }
    }
    // groupBy() takes a lambda function and returns a Map
    suspend fun getGroupedRecordByTrainingType(userId: String): Map<String, List<GymRecord>> {
        val records = getUserRecords(userId)
        return records.groupBy { it.trainingType }
    }

    suspend fun addProgressEntry(userId:String, progressEntry: ProgressEntry): Boolean{
        return try{
            firestore.collection("users")
                .document(userId)
                .collection("progress")
                .add(progressEntry)
                .await()
            true
        } catch(e:Exception){
            e.printStackTrace()
            false
        }

    }

    suspend fun getProgressEntry(userId: String): List<ProgressEntry>{
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("progress")
                .get()
                .await()

            //snapshot.toObjects(ProgressEntry::class.java) this is wrong as it does not match the unique identifer for each progress
            snapshot.documents.map{ doc ->
                doc.toObject(ProgressEntry::class.java)?.copy(id = doc.id) ?: ProgressEntry()

            }

        } catch(e:Exception){
            e.printStackTrace()
            emptyList()
        }

    }
    // delete the ProgressEntry based on the progressEntryID
    suspend fun deleteProgressEntry(userId: String, progressEntryId: String): Boolean{
        return try{
            firestore.collection("users")
                .document(userId)
                .collection("progress")
                .document(progressEntryId)
                .delete()
                .await()
            true // due to returning boolean
        } catch(e:Exception){
            e.printStackTrace()
            false
        }
    }

    suspend fun uploadProgressPhoto(userId: String, photoUri: Uri, context: Context): String?{
        return try{
            val photoRef = storage.reference
                .child("progress_photos")
                .child(userId)
                .child("${System.currentTimeMillis()}.jpg")

            val uploadTask = photoRef.putFile(photoUri)
            val result = uploadTask.await()

            // get download URL
            photoRef.downloadUrl.await().toString()
        }catch(e:Exception){
            e.printStackTrace()
            null
        }


    }




    // for adding new set to existing exercise usage.
    fun generateUniqueId(): String {
        return firestore.collection("_").document().id
    }

    sealed class Resource<T>(val data: T? = null, val message: String? = null) {
        class Success<T>(data: T) : Resource<T>(data)
        class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
        class Loading<T> : Resource<T>()
    }
}