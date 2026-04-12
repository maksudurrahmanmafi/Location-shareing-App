package com.example.map.viewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.map.AppUsers
import com.example.map.UserRepository.UserRepository

class FriendListViewModel(private val userRepository: UserRepository) : ViewModel() {
    private val _friends = MutableLiveData<List<AppUsers>>()
    val friends: LiveData<List<AppUsers>> = _friends

    fun getFriends() {
        userRepository.getFriends { friends ->
            _friends.postValue(friends)
        }
    }
}