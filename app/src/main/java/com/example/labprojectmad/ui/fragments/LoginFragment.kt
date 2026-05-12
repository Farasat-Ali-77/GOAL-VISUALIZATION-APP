package com.example.labprojectmad.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.labprojectmad.R
import com.example.labprojectmad.ui.AuthViewModel
import com.example.labprojectmad.ui.screens.LoginScreen
import com.example.labprojectmad.ui.theme.LabProjectMADTheme

class LoginFragment : Fragment() {
    private val viewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                LabProjectMADTheme {
                    LoginScreen(
                        onLoginSuccess = {
                            findNavController().navigate(R.id.action_loginFragment_to_mainContainerFragment)
                        },
                        onNavigateToSignup = {
                            findNavController().navigate(R.id.action_loginFragment_to_signupFragment)
                        },
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
