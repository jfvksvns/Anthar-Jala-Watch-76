package com.antharjala.watch.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.antharjala.watch.data.model.User
import com.antharjala.watch.data.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        _user.value = preferencesManager.getUser()
    }

    fun login(name: String, mobile: String) {
        _isLoading.value = true
        try {
            val user = User(name = name.trim(), mobile = mobile)
            preferencesManager.saveUser(user)
            _user.value = user
        } finally {
            _isLoading.value = false
        }
    }

    fun logout() {
        preferencesManager.clearUser()
        _user.value = null
    }

    fun isLoggedIn(): Boolean = preferencesManager.isUserLoggedIn()
}
