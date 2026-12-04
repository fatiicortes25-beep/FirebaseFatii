package com.franlop.android_firebase.utils

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class CloudStorageManager(context: Context? = null) {
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()

    val userId: String
        get() = auth.currentUser?.uid ?: ""

    suspend fun uploadFile(fileName: String, fileUri: Uri) {
        val currentUid = userId
        if (currentUid.isNotEmpty()) {
            val fileRef = storage.reference.child("photos").child(currentUid).child(fileName)
            fileRef.putFile(fileUri).await()
        } else {
            throw IllegalStateException("Usuario no autenticado.")
        }
    }

    suspend fun getUserImages(): List<String> {
        val imageUrls = mutableListOf<String>()
        val currentUid = userId
        if (currentUid.isNotEmpty()) {
            val listResult = storage.reference.child("photos").child(currentUid).listAll().await()
            for (item in listResult.items) {
                val downloadUrl = item.downloadUrl.await().toString()
                imageUrls.add(downloadUrl)
            }
        }
        return imageUrls
    }
}