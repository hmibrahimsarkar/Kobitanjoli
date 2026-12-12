package com.example.data.database

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class PoemRepository(context: Context) {
    private val db = KobitanjoliDatabase.getDatabase(context)
    private val dao = db.kobitanjoliDao()

    // Default Seed Poems for offline / initial state
    private val defaultPoems = mutableListOf(
        Poem(
            id = "seed_1",
            title = "বিদ্রোহী",
            author = "কাজী নজরুল ইসলাম",
            date = "১৯২১",
            poem = """বল বীর —
বল উন্নত মম শির!
শির নেহারি’ আমারি নতশির ঐ শিখর হিমাদ্রির!
বল বীর —
বল মহাবিশ্বের মহাকাশ ফাড়ি’
চন্দ্র সূর্য গ্রহ তারা চারি’
ভূলোক দ্যুলোক গোলক ভেদিয়া
খোদার আসন ‘আরশ’ ছেদিয়া,
উঠিয়াছি মহাবিশ্বের বিস্ময় আমি চরম পুরুষ!

আমি চির-দুর্দম, দুর্বিনীত, নৃশংস,
মহা- প্রলয়ের আমি নটরাজ, আমি সাইক্লোন, আমি ধ্বংস!
আমি মহা-ভয়, আমি অভিশাপ প্রথ্বীর,
আমি দুর্বার,
আমি ভেঙে করি সব ছারখার!
আমি অনিয়ম ও উশৃঙ্খল,
আমি দলে যাই যত বন্ধন, যত নিয়ম কানুন শৃঙ্খল!""",
            fontStyle = "Serif"
        ),
        Poem(
            id = "seed_2",
            title = "সোনার তরী",
            author = "রবীন্দ্রনাথ ঠাকুর",
            date = "১৮৯২",
            poem = """গগন মেঘে গরজে, ঘন বরষা।
কূলে একা বসে আছি, নাহি ভরসা।
রাশি রাশি ভারা ভারা
ধান কাটা হলো সারা,
ভরা নদী ক্ষুরধারা
খরপরশা।
কাটিতে কাটিতে ধান এলো বরষা।

একখানি ছোটো ক্ষেত, আমি একা—
 চারি দিকে বাঁকা জল করিছে খেলা।
পরপারে দেখা যায়
তরুছায়ামসী-মাখা
গ্রামখানি মেঘে ঢাকা
প্রভাতবেলা—
এ পাড়েতে ছোটো ক্ষেত, আমি একা।""",
            fontStyle = "Serif"
        ),
        Poem(
            id = "seed_3",
            title = "বনলতা সেন",
            author = "জীবনানন্দ দাশ",
            date = "১৯৪২",
            poem = """হাজার বছর ধরে আমি পথ হাঁটিতেছি পৃথিবীর পথে,
সিংহল সমুদ্র থেকে নিশীথের অন্ধকারে মালয় সাগরে
অনেক ঘুরেছি আমি; বিম্বিসার অশোকের ধূসর জগতে
সেখানে ছিলাম আমি; আরও দূর অন্ধকারে বিদর্ভ নগরে;
আমি ক্লান্ত প্রাণ এক, চারিদিকে জীবনের সমুদ্র ফেণিল,
আমারে দু-দণ্ড শান্তি দিয়েছিল নাটোরের বনলতা সেন।

চুল তার কবেকার অন্ধকার বিদিশার নিশা,
মুখ তার শ্রাবস্তীর কারুকার্য; অতিদূর সমুদ্রের 'পর
হাল ভেঙে যে-নাবিক হারিয়েছে দিশা
সবুজ ঘাসের দেশ যখন সে দেখে চোখে দারুচিনি দ্বীপের ভিতর,
তেমনি দেখেছি তাকে অন্ধকারে; বলেছে সে, 'এতোদিন কোথায় ছিলেন?'
পাখির নীড়ের মতো চোখ তুলে নাটোরের বনলতা সেন।""",
            fontStyle = "Serif"
        ),
        Poem(
            id = "seed_4",
            title = "আঠারো বছর বয়স",
            author = "সুকান্ত ভট্টাচার্য",
            date = "১৯৪৮",
            poem = """আঠারো বছর বয়স কী দারুণ স্পর্ধা
স্পর্ধায় তোলে মাথা
আঠারো বছর বয়সে নেই কোনো ভয়
পদাঘাতে চায় ভাঙতে পাথর বাধা।

এ বয়সে কেউ মাথা নোয়াবার নয়—
আঠারো বছর বয়স জানে না কাঁদা,
এ বয়স জানে রক্তদানের পুণ্য,
এ বয়স শোনে প্রকম্পিত বার্তা।""",
            fontStyle = "Serif"
        ),
        Poem(
            id = "seed_5",
            title = "তুমি আসবে বলেই",
            author = "শামসুর রাহমান",
            date = "১৯৭১",
            poem = """তুমি আসবে বলেই হে স্বাধীনতা,
সখিনা বিবির কপাল ভাঙল,
সিঁথির সিঁদুর মুছে গেল হরিদাসীর।
তুমি আসবে বলেই হে স্বাধীনতা,
শহরের বুকে জলপাই রঙের ট্যাংক এলো
দানবের মতো চিৎকার করতে করতে।""",
            fontStyle = "Serif"
        )
    )

    // Flow of all downloaded poems from Room
    val downloadedPoems: Flow<List<Poem>> = dao.getAllDownloadedPoems().map { list ->
        list.map { it.toPoem() }
    }

    // Flow of downloaded poem IDs to show checkmark status
    val downloadedPoemIds: Flow<List<String>> = dao.getAllDownloadedIds()

    // Flow of Cloud/Firestore poems with fallback
    fun getCloudPoems(): Flow<List<Poem>> = callbackFlow {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val listener = firestore.collection("poems")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) {
                        trySend(defaultPoems)
                        return@addSnapshotListener
                    }
                    val poems = snapshot.documents.mapNotNull { doc ->
                        Poem(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            poem = doc.getString("poem") ?: "",
                            author = doc.getString("author") ?: "অজ্ঞাত",
                            date = doc.getString("date") ?: "",
                            fontStyle = doc.getString("fontStyle") ?: "Serif",
                            userId = doc.getString("userId") ?: "admin",
                            createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                        )
                    }
                    if (poems.isEmpty()) {
                        trySend(defaultPoems)
                    } else {
                        trySend(poems)
                    }
                }
            awaitClose { listener.remove() }
        } catch (e: Exception) {
            // Firebase not initialized or offline fallback
            trySend(defaultPoems)
            awaitClose { }
        }
    }

    // Get poem detail - checks Room first for instant offline access!
    suspend fun getPoemById(id: String): Poem? {
        val downloaded = dao.getDownloadedPoemDirect(id)
        if (downloaded != null) {
            return downloaded.toPoem()
        }
        // Check default list
        val localMatch = defaultPoems.find { it.id == id }
        if (localMatch != null) return localMatch

        // Try Firestore
        return try {
            val doc = FirebaseFirestore.getInstance().collection("poems").document(id).get().await()
            if (doc.exists()) {
                Poem(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    poem = doc.getString("poem") ?: "",
                    author = doc.getString("author") ?: "অজ্ঞাত",
                    date = doc.getString("date") ?: "",
                    fontStyle = doc.getString("fontStyle") ?: "Serif",
                    userId = doc.getString("userId") ?: "admin",
                    createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    // Save poem to local Room (Download for offline reading)
    suspend fun downloadPoem(poem: Poem) {
        dao.insertDownloadedPoem(poem.toDownloadedPoem())
    }

    // Remove poem from local Room downloads
    suspend fun removeDownloadedPoem(poemId: String) {
        dao.deleteDownloadedPoemById(poemId)
    }

    // Check if poem is downloaded
    fun isDownloaded(poemId: String): Flow<Boolean> = dao.isPoemDownloaded(poemId)

    // Admin Add / Edit poem in Firestore & Local list
    suspend fun addOrUpdatePoem(poem: Poem): Boolean {
        val targetId = if (poem.id.isBlank()) UUID.randomUUID().toString() else poem.id
        val newPoem = poem.copy(id = targetId)

        // Always update local seed/cache
        val existingIndex = defaultPoems.indexOfFirst { it.id == targetId }
        if (existingIndex >= 0) {
            defaultPoems[existingIndex] = newPoem
        } else {
            defaultPoems.add(0, newPoem)
        }

        return try {
            val data = mapOf(
                "title" to newPoem.title,
                "poem" to newPoem.poem,
                "author" to newPoem.author,
                "date" to newPoem.date,
                "fontStyle" to newPoem.fontStyle,
                "userId" to newPoem.userId,
                "createdAt" to newPoem.createdAt
            )
            FirebaseFirestore.getInstance().collection("poems").document(targetId).set(data).await()
            true
        } catch (e: Exception) {
            // Offline add still works in local list
            true
        }
    }

    // Admin Delete poem from Firestore
    suspend fun deletePoem(poemId: String): Boolean {
        defaultPoems.removeAll { it.id == poemId }
        dao.deleteDownloadedPoemById(poemId)
        return try {
            FirebaseFirestore.getInstance().collection("poems").document(poemId).delete().await()
            true
        } catch (e: Exception) {
            true
        }
    }
}
