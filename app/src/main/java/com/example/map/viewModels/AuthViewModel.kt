package com.example.map.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.map.UserRepository.UserRepository

class AuthViewModel(private val userRepository: UserRepository) : ViewModel() {

    val loginState = MutableLiveData<Pair<Boolean, String?>>()
    val registerState = MutableLiveData<Pair<Boolean, String?>>()

    fun login(email: String, password: String) {
        userRepository.loginUser(email, password) { success, message ->
            loginState.postValue(success to message)
        }
    }

    fun register(email: String, password: String) {
        userRepository.registerUser(email, password) { success, message ->
            registerState.postValue(success to message)
        }
    }
}