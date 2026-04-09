package com.example.map.UserRepository

import com.example.map.AppUsers
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserRepository {

    private val database = FirebaseFirestore.getInstance()
    private val auth= FirebaseAuth.getInstance()
    fun registerUser(email: String,password: String,onComplete: (Boolean,String) -> Unit){
        auth.createUserWithEmailAndPassword(email,password).addOnSuccessListener {
            val userId =it.user?.uid?:return@addOnSuccessListener
            val userName = email.substringBefore("@")
            val user = AppUsers(userId, userName, email)
            database.collection("users").document(userId).set(user).addOnSuccessListener {
                onComplete(true,"User registered successfully")
            }.addOnFailureListener {
                onComplete(false,"Failed to register user")
            }
        }.addOnFailureListener {
            onComplete(false,"Failed to register user")
        }

    }

    fun loginUser(email: String,password: String,onComplete: (Boolean,String) -> Unit){
    auth.signInWithEmailAndPassword(email,password).addOnSuccessListener {
        onComplete(true,"User logged in successfully")
    }.addOnFailureListener {
        onComplete(false,"Failed to login user")
    }
    }
    fun currentUserId(): String=
        auth.currentUser?.uid?:""

}
