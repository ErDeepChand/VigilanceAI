package com.example.vigilanceai.viewmodel

import androidx.lifecycle.ViewModel
import com.example.vigilanceai.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser get() = authRepository.currentUser
}