package com.example.a27112025_dev_2.fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.a27112025_dev_2.databinding.FragmentLoginBinding
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class LoginFragment : Fragment() {

    lateinit var binding: FragmentLoginBinding
    private var storedVerificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) = with(binding) {
        super.onViewCreated(view, savedInstanceState)

        val firebaseAuth = FirebaseAuth.getInstance()
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d("BTU", "onVerificationCompleted:$credential")
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w("BTU", "onVerificationFailed", e)
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken,
            ) {
                Log.d("BTU", "onCodeSent:$verificationId")

                phoneNumberEditText.visibility = View.GONE
                otpEditText.visibility = View.VISIBLE
                submitButton.text = "Register"

                storedVerificationId = verificationId
                resendToken = token
            }
        }


        submitButton.setOnClickListener {
            val input = "+995" + phoneNumberEditText.text.toString()

            val options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(input)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(requireActivity())
                .setCallbacks(callbacks)
                .build()
            PhoneAuthProvider.verifyPhoneNumber(options)
        }
        submitButton.setOnLongClickListener {
            verifyCode()
            return@setOnLongClickListener true
        }
    }

    private fun verifyCode() {
        val code = binding.otpEditText.text.toString()

        val credential = PhoneAuthProvider.getCredential(
            storedVerificationId!!,
            code
        )

        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        FirebaseAuth.getInstance().signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    Log.d("BTU", "${user?.phoneNumber}")
                    Toast.makeText(requireContext(), "Success!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Incorrect code", Toast.LENGTH_SHORT).show()
                }
            }
    }

}