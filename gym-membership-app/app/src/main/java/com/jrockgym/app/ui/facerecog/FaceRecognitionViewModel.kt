package com.jrockgym.app.ui.facerecog

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceContour
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.data.database.entity.CheckIn
import com.jrockgym.app.data.database.entity.Member
import com.jrockgym.app.data.repository.CheckInRepository
import com.jrockgym.app.data.repository.MemberRepository
import com.google.gson.Gson
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.sqrt

class FaceRecognitionViewModel(application: Application) : AndroidViewModel(application) {
    private val db = GymDatabase.getDatabase(application)
    private val memberRepo = MemberRepository(db.memberDao())
    private val checkInRepo = CheckInRepository(db.checkInDao())

    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()
    )

    private val _recognitionResult = MutableLiveData<RecognitionResult?>()
    val recognitionResult: LiveData<RecognitionResult?> = _recognitionResult

    private val _mode = MutableLiveData<String>("CHECKIN") // CHECKIN or REGISTER
    val mode: LiveData<String> = _mode

    private var registerForMemberId: Long = -1L

    fun setMode(mode: String, memberId: Long = -1L) {
        _mode.value = mode
        registerForMemberId = memberId
    }

    fun processFaceFrame(bitmap: Bitmap) = viewModelScope.launch {
        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val faces = detector.process(image).await()

            if (faces.isEmpty()) {
                _recognitionResult.postValue(RecognitionResult(false, "Wajah tidak terdeteksi", null))
                return@launch
            }

            val face = faces.first()
            val embedding = extractFaceEmbedding(bitmap, face.boundingBox)

            when (_mode.value) {
                "REGISTER" -> {
                    if (registerForMemberId > 0) {
                        val embeddingJson = Gson().toJson(embedding)
                        memberRepo.updateFaceEmbedding(registerForMemberId, embeddingJson)
                        _recognitionResult.postValue(RecognitionResult(true, "Data wajah berhasil disimpan", null))
                    }
                }
                "CHECKIN" -> {
                    val member = findMatchingMember(embedding)
                    if (member != null) {
                        val existing = checkInRepo.getActiveCheckIn(member.id)
                        if (existing != null) {
                            _recognitionResult.postValue(RecognitionResult(false, "${member.fullName} sudah check-in", member))
                        } else {
                            checkInRepo.insertCheckIn(CheckIn(
                                memberId = member.id,
                                memberCode = member.memberCode,
                                memberName = member.fullName,
                                checkInTime = System.currentTimeMillis(),
                                method = "FACE"
                            ))
                            _recognitionResult.postValue(RecognitionResult(true, "✓ ${member.fullName} check-in via wajah", member))
                        }
                    } else {
                        _recognitionResult.postValue(RecognitionResult(false, "Wajah tidak dikenali", null))
                    }
                }
            }
        } catch (e: Exception) {
            _recognitionResult.postValue(RecognitionResult(false, "Gagal memproses: ${e.message}", null))
        }
    }

    private fun extractFaceEmbedding(bitmap: Bitmap, bounds: android.graphics.Rect): FloatArray {
        // Extract face crop and compute simple feature vector from pixel intensities
        val safe = android.graphics.Rect(
            maxOf(0, bounds.left), maxOf(0, bounds.top),
            minOf(bitmap.width, bounds.right), minOf(bitmap.height, bounds.bottom)
        )
        if (safe.width() <= 0 || safe.height() <= 0) return FloatArray(128)
        val face = Bitmap.createBitmap(bitmap, safe.left, safe.top, safe.width(), safe.height())
        val resized = Bitmap.createScaledBitmap(face, 16, 16, true)
        val pixels = IntArray(256)
        resized.getPixels(pixels, 0, 16, 0, 0, 16, 16)
        val embedding = FloatArray(128)
        for (i in pixels.indices step 2) {
            val r = (pixels[i] shr 16 and 0xFF) / 255f
            val g = (pixels[i] shr 8 and 0xFF) / 255f
            val b = (pixels[i] and 0xFF) / 255f
            embedding[i / 2] = (r * 0.299f + g * 0.587f + b * 0.114f)
        }
        return embedding
    }

    private suspend fun findMatchingMember(embedding: FloatArray): Member? {
        val members = memberRepo.getMembersWithFaceData()
        var bestMatch: Member? = null
        var bestSimilarity = 0.0

        for (member in members) {
            val stored = try {
                Gson().fromJson(member.faceEmbedding, Array<Float>::class.java)
                    .map { it }.toFloatArray()
            } catch (e: Exception) { continue }

            val similarity = cosineSimilarity(embedding, stored)
            if (similarity > 0.85 && similarity > bestSimilarity) {
                bestSimilarity = similarity
                bestMatch = member
            }
        }
        return bestMatch
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Double {
        if (a.size != b.size) return 0.0
        var dot = 0.0; var magA = 0.0; var magB = 0.0
        for (i in a.indices) {
            dot += a[i] * b[i]; magA += a[i] * a[i]; magB += b[i] * b[i]
        }
        val denom = sqrt(magA) * sqrt(magB)
        return if (denom == 0.0) 0.0 else dot / denom
    }

    fun clearResult() { _recognitionResult.value = null }

    override fun onCleared() { super.onCleared(); detector.close() }

    data class RecognitionResult(val success: Boolean, val message: String, val member: Member?)
}
