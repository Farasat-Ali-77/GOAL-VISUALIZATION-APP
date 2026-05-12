package com.example.labprojectmad.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.labprojectmad.data.GoalDatabase
import com.example.labprojectmad.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao = GoalDatabase.getDatabase(application).userDao()

    private val _loginError = MutableLiveData<String?>(null)
    val loginError: LiveData<String?> = _loginError

    private val _signupError = MutableLiveData<String?>(null)
    val signupError: LiveData<String?> = _signupError

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    fun login(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val user = userDao.getUserByUsername(username)
            if (user != null && user.password == password) {
                _loginError.value = null
                _currentUser.value = user
                onSuccess()
            } else {
                _loginError.value = "Invalid username or password"
            }
        }
    }

    fun loginWithBiometrics(onSuccess: () -> Unit) {
        viewModelScope.launch {
            // In a real app, we'd check if a user was previously logged in
            // and their biometric token is valid. 
            // For this demo, we'll log in the first user found or a default one.
            val users = userDao.getAllUsers() // Assuming this exists or we can get one
            if (users.isNotEmpty()) {
                _currentUser.value = users.first()
                _loginError.value = null
                onSuccess()
            } else {
                _loginError.value = "No registered user found for biometric login"
            }
        }
    }

    fun signup(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                if (username.isBlank() || password.isBlank()) {
                    _signupError.value = "Fields cannot be empty"
                    return@launch
                }
                val existing = userDao.getUserByUsername(username)
                if (existing != null) {
                    _signupError.value = "Username already exists"
                } else {
                    val newUser = User(username, password)
                    userDao.registerUser(newUser)
                    _signupError.value = null
                    _currentUser.value = newUser
                    onSuccess()
                }
            } catch (e: Exception) {
                _signupError.value = "Signup failed: ${e.message}"
            }
        }
    }
    
    fun logout() {
        _currentUser.value = null
    }
}
