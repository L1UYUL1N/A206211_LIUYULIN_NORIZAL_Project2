package com.huaweihealth.app.data

import android.content.Context
import android.provider.Settings
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/** A community wellness pledge shared through Firebase Firestore. */
data class CommunityPost(
    val id: String = "",
    val author: String = "LIUYULIN",
    val title: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/** Sample community posts used when Firestore is not configured yet. */
fun demoCommunityPosts(): List<CommunityPost> = listOf(
    CommunityPost(
        id = "demo-1",
        author = "Nur Aina",
        title = "10-minute walk after class",
        note = "A short walk between lectures helped me reset and reach my daily movement goal.",
        createdAt = System.currentTimeMillis() - 3_600_000L
    ),
    CommunityPost(
        id = "demo-2",
        author = "Wei Jie",
        title = "Sleep before midnight",
        note = "Putting my phone away at 11 pm improved my sleep score this week.",
        createdAt = System.currentTimeMillis() - 7_200_000L
    ),
    CommunityPost(
        id = "demo-3",
        author = "Priya",
        title = "Add vegetables to one meal",
        note = "One small swap at lunch made my plate more balanced without a strict diet.",
        createdAt = System.currentTimeMillis() - 10_800_000L
    )
)

/** Cloud boundary used by HealthViewModel; the emulator/device never talks to Firestore directly. */
interface CloudRepository {
    val isConfigured: Boolean

    suspend fun fetchCommunityPosts(): List<CommunityPost>

    suspend fun addCommunityPost(post: CommunityPost): CommunityPost

    /** Backup all local check-ins and the profile under users/{deviceId}. Returns count. */
    suspend fun backup(entries: List<HealthEntry>, profile: UserProfile): Int
}

/**
 * Project 2 — Firebase Firestore implementation.
 *
 * Live cloud sync needs a Firebase project: add google-services.json to app/ and
 * apply the Google Services Gradle plugin. Until then [isConfigured] is false and
 * the Community screen uses a clearly-labelled local demo fallback, so the whole
 * app still runs offline for Room/API/sensor marking.
 */
class FirestoreCloudRepository(
    private val context: Context
) : CloudRepository {

    private val firestore: FirebaseFirestore? = runCatching {
        val app = FirebaseApp.getApps(context).firstOrNull() ?: runCatching {
            FirebaseApp.initializeApp(context)
        }.getOrNull()
        app?.let { FirebaseFirestore.getInstance(it) }
    }.getOrNull()

    override val isConfigured: Boolean
        get() = firestore != null

    override suspend fun fetchCommunityPosts(): List<CommunityPost> {
        val db = firestore ?: error("Firestore is not configured")
        val snapshot = db.collection(COLLECTION)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .get()
            .await()
        return snapshot.documents.map { doc ->
            CommunityPost(
                id = doc.id,
                author = doc.getString("author") ?: "Anonymous",
                title = doc.getString("title") ?: "",
                note = doc.getString("note") ?: "",
                createdAt = doc.getLong("createdAt") ?: 0L
            )
        }
    }

    override suspend fun addCommunityPost(post: CommunityPost): CommunityPost {
        val db = firestore ?: error("Firestore is not configured")
        val ref = db.collection(COLLECTION).document()
        val createdAt = System.currentTimeMillis()
        val data = mapOf(
            "author" to post.author,
            "title" to post.title,
            "note" to post.note,
            "createdAt" to createdAt
        )
        ref.set(data).await()
        return post.copy(id = ref.id, createdAt = createdAt)
    }

    override suspend fun backup(entries: List<HealthEntry>, profile: UserProfile): Int {
        val db = firestore ?: error("Firestore is not configured")
        val deviceId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown-device"
        val userRef = db.collection("users").document(deviceId)
        val batch = db.batch()

        batch.set(
            userRef,
            mapOf(
                "userName" to profile.userName,
                "activityGoalMinutes" to profile.activityGoalMinutes,
                "sleepGoalHours" to profile.sleepGoalHours,
                "calorieGoal" to profile.calorieGoal,
                "updatedAt" to System.currentTimeMillis()
            )
        )
        entries.forEach { entry ->
            val doc = userRef.collection("entries").document(entry.id.toString())
            batch.set(
                doc,
                mapOf(
                    "id" to entry.id,
                    "type" to entry.type.name,
                    "title" to entry.title,
                    "amount" to entry.amount,
                    "note" to entry.note,
                    "date" to entry.date.toString(),
                    "time" to entry.time.toString(),
                    "intensity" to entry.intensity.name,
                    "createdAt" to entry.createdAt
                )
            )
        }
        batch.commit().await()
        return entries.size
    }

    private companion object {
        const val COLLECTION = "community_posts"
    }
}
