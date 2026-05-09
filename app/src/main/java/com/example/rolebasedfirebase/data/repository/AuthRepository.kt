package com.example.rolebasedfirebase.data.repository

import com.example.rolebasedfirebase.data.model.AppUser
import com.example.rolebasedfirebase.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository (
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore : FirebaseFirestore = FirebaseFirestore.getInstance()
){

    suspend fun register(
        email: String,
        password: String,
        role: UserRole = UserRole.NORMAL
    ): Pair<AppUser, String> {
        val result = auth.createUserWithEmailAndPassword(email, password).await()

        val firebaseUser = result.user
            ?: throw IllegalStateException("Register başarılı ama kullanıcı oluşturulamadı.")

        val appUser = AppUser(
            uid = firebaseUser.uid,
            email = firebaseUser.email.orEmpty(),
            role = role
        )

        createUserProfile(appUser)

        val token = getFreshToken()

        return appUser to token
    }

    suspend fun getCurrentUserWithToken(): Pair<AppUser, String>? {
        val firebaseUser = auth.currentUser ?: return null

        val appUser = getUserProfile(firebaseUser.uid)
        val token = getFreshToken()

        return appUser to token
    }
    suspend fun login(
        email: String,
        password: String
    ): Pair<AppUser, String> {
        auth.signInWithEmailAndPassword(email, password).await()

        val firebaseUser = auth.currentUser
            ?: throw IllegalStateException("Login başarılı ama kullanıcı bulunamadı.")

        val appUser = getUserProfile(firebaseUser.uid)
        val token = getFreshToken()

        return appUser to token
    }


    suspend fun createUserProfile(user: AppUser){
        val userMap = hashMapOf(
            "uid" to user.uid,
            "email" to user.email,
            "role" to user.role,
            "createdAt" to System.currentTimeMillis()
        )
        firestore
            .collection("users")
            .document(user.uid)
            .set(userMap)
            .await()
    }



    suspend fun getFreshToken(): String {
        val firebaseUser = auth.currentUser
            ?:throw IllegalStateException("\"The token could not be retrieved because the user is not logged in")
        val tokenResult = firebaseUser.getIdToken(true).await()
        return tokenResult.token
            ?: throw IllegalStateException("Firebase token return null")
    }



    private suspend fun getUserProfile(uid: String): AppUser {
        val document = firestore
            .collection("users")
            .document(uid)
            .get()
            .await()
        if(!document.exists()){
            throw IllegalStateException("User could not be found in firestore ")
        }
        val email = document.getString("email").orEmpty()
        val roleString = document.getString("role")
        return AppUser(
            uid = uid,
            email = email,
            role = UserRole.fromString(roleString)
        )

    }
    suspend fun signOut(){
        auth.signOut()
    }

}