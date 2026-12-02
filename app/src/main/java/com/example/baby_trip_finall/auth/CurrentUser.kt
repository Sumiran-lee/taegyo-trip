package com.example.baby_trip_finall.auth

import android.content.Context
import com.google.firebase.auth.FirebaseAuth

object CurrentUser {
    fun uid(context: Context): String? = FirebaseAuth.getInstance().currentUser?.uid
}
