package com.example.a27112025_dev_2

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.a27112025_dev_2.fragment.LoginFragment

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportFragmentManager.beginTransaction().replace(
            R.id.main, LoginFragment()
        ).commit()
    }
}