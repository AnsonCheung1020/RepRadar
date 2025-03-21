import com.example.repradar.model.GymRecord
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val recordsCollection = firestore.collection("gym_records")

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
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .await()
                .documents

            documents.map { doc ->
                GymRecord.fromDocument(doc.id, doc.data!!)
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
}

sealed class Resource<T>(val data: T? = null, val message: String? = null) {
    class Success<T>(data: T) : Resource<T>(data)
    class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
    class Loading<T> : Resource<T>()
}